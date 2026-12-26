// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

final class DistrictBodyTest {
    @Test
    void cellAndChunkBoundaries() {
        var seen = EnumSet.noneOf(DistrictBody.Size.class);
        int empty = 0;
        for (int u = -30; u <= 30; u++) {
            for (int v = -30; v <= 30; v++) {
                var body = DistrictBody.at(719L, u, v);
                if (body == null) {
                    empty++;
                    continue;
                }
                assertEquals(body, DistrictBody.at(719L, u, v));
                assertEquals(u, Math.floorDiv(body.x() - body.reachX(), DistrictBody.CELL));
                assertEquals(u, Math.floorDiv(body.x() + body.reachX(), DistrictBody.CELL));
                assertEquals(v, Math.floorDiv(body.z() - body.reachZ(), DistrictBody.CELL));
                assertEquals(v, Math.floorDiv(body.z() + body.reachZ(), DistrictBody.CELL));
                seen.add(body.size());
            }
        }
        assertEquals(EnumSet.allOf(DistrictBody.Size.class), seen);
        assertTrue(empty > 900 && empty < 1500);
    }

    @Test
    void tonnageAndIndependentChunks() {
        for (var size : DistrictBody.Size.values()) {
            var body = new DistrictBody(-13, 11, size, 124511L, false);
            var forward = sample(body, false);
            var reverse = sample(body, true);
            assertArrayEquals(forward, reverse, "Chunk order changed the deposit");
            long count = forward[0];
            System.out.println(size + " " + count + " eligible placements in uniform host rock");
            assertTrue(switch (size) {
                case LARGE -> count >= 10_000 && count < 50_000;
                case GIANT -> count >= 50_000 && count < 250_000;
                case SUPERGIANT -> count >= 250_000 && count < 1_500_000;
            });
        }
    }

    private static long[] sample(DistrictBody body, boolean reverse) {
        long[] result = new long[2];
        for (int i = -16; i <= 16; i++) {
            for (int j = -16; j <= 16; j++) {
                int x = (reverse ? -i : i) * 16, z = (reverse ? -j : j) * 16;
                if (!body.intersects(x, z)) continue;
                body.visit(x, z, 0.3f, 100, (bx, y, bz, ticket) -> {
                    if (bx < x || bx > x + 15 || bz < z || bz > z + 15 || ticket < 0 || ticket >= 100) {
                        fail("Unclipped district placement");
                    }
                    result[0]++;
                    result[1] += (bx * 1241L + y * 631L + bz * 79L) * (ticket + 1);
                });
            }
        }
        return result;
    }
}
