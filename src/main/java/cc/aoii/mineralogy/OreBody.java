// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import java.util.Arrays;
import java.util.SplittableRandom;

/**
 * Shape a deposit in local coordinates, without accessing chunks. Each column visits just the
 * thickness of the rock body. The high bits of a sample order it from the primary zone towards
 * the rim, hinge or crystal tips. A single primitive sort gives each mineral a contiguous band.
 */
final class OreBody {
    enum Shape { BED, BAR, PAN, FOLD, LENS, FORK, PODS, VUG, PIPE, ARC }

    @FunctionalInterface
    interface Visitor {
        void visit(int x, int y, int z, int ticket);
    }

    private final SplittableRandom random;
    private final int span;
    private final double radius;
    private final double fill;
    private final double phase;
    private final int orientation;
    private int[] samples;
    private int count;

    OreBody(int span, double fill, long seed) {
        if (span < 16 || span > 64) throw new IllegalArgumentException("Deposit span out of range: " + span);
        this.span = span;
        this.radius = span * 0.5;
        this.fill = fill;
        this.random = new SplittableRandom(seed);
        this.phase = random.nextDouble(2 * Math.PI);
        this.orientation = random.nextInt(8);
        this.samples = new int[span * span];
    }

    int cavityRadius() {
        return Math.clamp(span / 15, 1, 3);
    }

    void generate(Shape shape, int tickets, Visitor visitor) {
        count = 0;
        switch (shape) {
            case BED, FOLD, LENS, VUG -> sheets(shape);
            case FORK, BAR -> channels(shape);
            case PAN, ARC -> rings(shape);
            case PODS -> pods();
            case PIPE -> pipe();
        }
        if (count == 0) return;
        Arrays.sort(samples, 0, count);
        // Stochastic rounding allows a trace to disappear in very small bodies without biasing it away.
        int offset = random.nextInt(tickets);
        for (int i = 0; i < count; i++) {
            int bits = samples[i];
            int u = ((bits >>> 14) & 127) - 64;
            int v = ((bits >>> 7) & 127) - 64;
            int y = (bits & 127) - 64;
            if ((orientation & 1) != 0) u = -u;
            if ((orientation & 2) != 0) v = -v;
            int ticket = (int) (((long) i * tickets + offset) / count);
            if ((orientation & 4) == 0) visitor.visit(u, y, v, ticket);
            else visitor.visit(v, y, u, ticket);
        }
    }

    private void sample(int u, int y, int v, double zone) {
        if (random.nextDouble() >= fill) return;
        if (count == samples.length) samples = Arrays.copyOf(samples, samples.length * 2);
        // 10 bits of ordering, three signed local coordinates, and a clear sign bit.
        int order = Math.clamp((int) (zone * 960) + random.nextInt(64), 0, 1023);
        samples[count++] = (order << 21) | ((u + 64) << 14) | ((v + 64) << 7) | (y + 64);
    }

    private static double sq(double x) {
        return x * x;
    }

    private double axis(int u) {
        return (u + (span % 2 == 0 ? 0.5 : 0)) / radius;
    }

    private void sheets(Shape shape) {
        double width = radius * random.nextDouble(0.51, 0.73);
        int crests = random.nextInt(1, 3);
        int core = cavityRadius();
        for (int u = -span / 2; u < (span + 1) / 2; u++) {
            double a = axis(u);
            double hinge = Math.sin(phase + a * Math.PI * crests);
            double slope = 0.17 * u;
            double middle = switch (shape) {
                case FOLD -> hinge * radius * 0.29 + slope * 0.5;
                case BED -> slope + hinge * 0.7;
                default -> slope * 0.4;
            };
            double thick = switch (shape) {
                case BED -> (1.7 + radius * 0.14) * (1 - 0.35 * a);
                case FOLD -> (1.3 + radius * 0.09) * (0.85 + 0.45 * hinge * hinge);
                case LENS -> 1.0 + radius * 0.29;
                case VUG -> 1.0 + radius * 0.39;
                default -> throw new AssertionError(shape);
            };
            int limit = (int) Math.ceil(width * Math.sqrt(1 - a * a));
            for (int v = -limit; v <= limit; v++) {
                double d = a * a + sq(v / width);
                if (d >= 1) continue;
                double half = thick * Math.sqrt(1 - d);
                double center = middle + v * 0.10;
                for (int y = (int) Math.ceil(center - half); y <= center + half; y++) {
                    double side = (y - center) / thick;
                    double distance = d + side * side;
                    if (shape == Shape.VUG && u * u + y * y + v * v <= core * core) continue;
                    double zone = switch (shape) {
                        case BED -> 0.5 - 0.42 * side + 0.08 * a;
                        case FOLD -> 0.45 + 0.32 * hinge + 0.20 * side;
                        case LENS -> distance;
                        case VUG -> 1 - distance;
                        default -> throw new AssertionError(shape);
                    };
                    sample(u, y, v, zone);
                }
            }
        }
    }

    private void channels(Shape shape) {
        boolean fork = shape == Shape.FORK;
        int branches = random.nextInt(2, fork ? 5 : 4);
        double[] split = new double[branches];
        for (int i = 0; i < branches; i++) split[i] = random.nextDouble(-0.68, 0.08);
        double reach = radius * 0.68;
        for (int u = -span / 2; u < (span + 1) / 2; u++) {
            double a = axis(u);
            double bend = Math.sin(phase + a * 2.7) * radius * (fork ? 0.11 : 0.24);
            double y0 = u * (fork ? 0.22 : 0.04);
            double width = (fork ? 1.1 + radius * 0.075 : 1.5 + radius * 0.135);
            for (int v = (int) -reach; v <= reach; v++) {
                double distance = fork ? Math.abs(v - bend) / width : Double.POSITIVE_INFINITY;
                double t = 0;
                for (int i = 0; i < branches; i++) {
                    double along = (a - split[i]) / (1 - split[i]);
                    if (fork && along < 0) continue;
                    double offset = (i / (branches - 1.0) - 0.5);
                    double path = bend + offset * radius * (fork ? 1.12 * along : 0.55);
                    double taper = fork ? 0.86 - 0.38 * along : Math.sqrt(Math.max(0, 1 - sq(a - offset * 0.36)));
                    if (taper <= 0) continue;
                    double delta = Math.abs(v - path) / (width * taper);
                    if (delta < distance) {
                        distance = delta;
                        t = fork ? along : (offset + 0.5);
                    }
                }
                if (distance >= 1) continue;
                double half = (fork ? 1.6 + radius * 0.17 : 0.9 + radius * 0.085) * Math.sqrt(1 - sq(distance));
                for (int y = (int) Math.ceil(y0 - half); y <= y0 + half; y++) {
                    double zone = fork ? 0.40 * (a + 1) + 0.20 * t :
                            0.37 + 0.32 * t + 0.19 * (v - bend) / reach - 0.12 * (y - y0) / half;
                    sample(u, y, v, zone);
                }
            }
        }
    }

    private void rings(Shape shape) {
        boolean arc = shape == Shape.ARC;
        int sectors = random.nextInt(2, 4);
        for (int u = -span / 2; u < (span + 1) / 2; u++) {
            double a = axis(u);
            for (int v = -span / 2; v < (span + 1) / 2; v++) {
                double b = axis(v) * (arc ? 1 : 1.29);
                double d = Math.sqrt(a * a + b * b);
                if (d >= 1 || (arc && d < 0.56)) continue;
                double sector = Math.cos(sectors * Math.atan2(b, a) + phase);
                if (arc && sector < -0.67) continue;
                double center = (d * d - 0.5) * radius * (arc ? 0.36 : 0.18);
                double half = arc ? (1.5 + radius * 0.16) * Math.sqrt(1 - sq((d - 0.78) / 0.22)) :
                        1.0 + radius * 0.055 + (d > 0.55 && sector > -0.25 ? 1.0 + Math.cos(d * 31) : 0);
                for (int y = (int) Math.ceil(center - half); y <= center + half; y++) {
                    double zone = arc ? (d - 0.56) / 0.44 : 1 - d;
                    sample(u, y, v, zone);
                }
            }
        }
    }

    private void pods() {
        int number = Math.clamp(span / 8, 3, 6);
        int gap = random.nextInt(2, Math.min(5, span / number - 3) + 1);
        int available = span - gap * (number - 1);
        for (int pod = 0; pod < number; pod++) {
            int start = pod * available / number + pod * gap - span / 2;
            int length = (pod + 1) * available / number - pod * available / number;
            double center = start + (length - 1) * 0.5;
            double width = random.nextDouble(0.19, 0.32) * radius + 1;
            int z0 = (int) Math.round(Math.sin(phase + pod * 1.65) * radius * 0.13);
            int y0 = (int) Math.round(center * 0.15 + 1.2 * Math.cos(phase + pod));
            for (int u = start; u < start + length; u++) {
                double a = (u - center) * 2 / length;
                for (int v = (int) -width; v <= width; v++) {
                    double d = a * a + sq(v / width);
                    if (d >= 1) continue;
                    int half = (int) ((1 + width * 0.68) * Math.sqrt(1 - d));
                    for (int y = -half; y <= half; y++) {
                        sample(u, y + y0, v + z0, (pod + (a + 1) * 0.5) / number);
                    }
                }
            }
        }
    }

    private void pipe() {
        for (int y = -span / 2; y < (span + 1) / 2; y++) {
            double t = (axis(y) + 1) / 2;
            double width = radius * (0.20 + 0.48 * t * t * t) + 0.7;
            double x0 = Math.sin(phase + t * 3) * radius * 0.12;
            for (int u = (int) Math.ceil(x0 - width); u <= x0 + width; u++) {
                double a = (u - x0) / width;
                int half = (int) (width * 0.86 * Math.sqrt(1 - a * a));
                for (int v = -half; v <= half; v++) {
                    double d = a * a + sq(v / (width * 0.86));
                    sample(u, y, v, 0.62 * t + 0.38 * d);
                }
            }
        }
    }
}
