// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import java.util.SplittableRandom;

/** A tilted, folded ore bed, evaluated one column at a time inside a single chunk. */
record DistrictBody(int x, int z, Size size, long seed, boolean eastWest) {
    static final int CELL = 768;

    enum Size {
        LARGE(48, 36, 6), GIANT(100, 76, 11), SUPERGIANT(188, 144, 19);

        final int major, minor, thickness;

        Size(int major, int minor, int thickness) {
            this.major = major;
            this.minor = minor;
            this.thickness = thickness;
        }
    }

    @FunctionalInterface
    interface Visitor {
        void visit(int x, int dy, int z, int ticket);
    }

    /** The whole footprint fits within one grid cell. No neighbour search or retained global map. */
    static DistrictBody at(long world, int cellX, int cellZ) {
        long key = world ^ (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ 0x578bc1dc27b70f97L;
        var random = new SplittableRandom(key);
        int roll = random.nextInt(100);
        if (roll >= 68) return null;
        var size = roll < 2 ? Size.SUPERGIANT : roll < 16 ? Size.GIANT : Size.LARGE;
        int margin = size.major + 1;
        return new DistrictBody(cellX * CELL + random.nextInt(margin, CELL - margin),
                cellZ * CELL + random.nextInt(margin, CELL - margin), size, random.nextLong(), random.nextBoolean());
    }

    int reachX() { return eastWest ? size.major : size.minor; }
    int reachZ() { return eastWest ? size.minor : size.major; }

    boolean intersects(int minX, int minZ) {
        return x - reachX() <= minX + 15 && x + reachX() >= minX &&
                z - reachZ() <= minZ + 15 && z + reachZ() >= minZ;
    }

    void visit(int minX, int minZ, float density, int weight, Visitor visitor) {
        int rx = reachX(), rz = reachZ();
        double grade = Math.clamp(0.34 + 0.7 * density, 0.4, 0.68);
        double phase = (seed & 255) * (Math.PI / 128);
        for (int bx = Math.max(x - rx, minX); bx <= Math.min(x + rx, minX + 15); bx++) {
            for (int bz = Math.max(z - rz, minZ); bz <= Math.min(z + rz, minZ + 15); bz++) {
                double dx = (double) (bx - x) / rx, dz = (double) (bz - z) / rz;
                double distance = dx * dx + dz * dz;
                if (distance >= 1) continue;
                double strike = eastWest ? dx : dz;
                double dip = eastWest ? dz : dx;
                double fold = Math.sin(phase + 7 * strike + 2 * dip);
                double half = size.thickness * Math.sqrt(1 - distance) * (0.92 + 0.08 * fold);
                double shift = size.thickness * (0.55 * dip + 0.19 * fold);
                var random = new SplittableRandom(seed ^ (bx * 341873128712L) ^ (bz * 132897987541L));
                for (int dy = (int) Math.ceil(shift - half); dy <= shift + half; dy++) {
                    if (random.nextDouble() < grade) visitor.visit(bx, dy, bz, random.nextInt(weight));
                }
            }
        }
    }
}
