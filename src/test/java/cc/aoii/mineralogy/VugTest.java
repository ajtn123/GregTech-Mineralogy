// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class VugTest {
    @Test
    void oreNeverCompetesWithTheBuddingBlockOrItsGrowthSpace() {
        // Full density catches any candidate that could overwrite a wall crystal after carving.
        for (int span = 16; span <= 64; span++) {
            var body = new OreBody(span, 1.0, 113L * span);
            int radius = body.cavityRadius();
            assertTrue(radius >= 1 && radius <= 3);
            int[] shell = {0};
            body.generate(OreBody.Shape.VUG, 100, (x, y, z, ticket) -> {
                int distance = x * x + y * y + z * z;
                assertTrue(distance > radius * radius);
                if (distance <= (radius + 1) * (radius + 1)) shell[0]++;
            });
            assertTrue(shell[0] > 0, "Empty wall at span " + span);
        }
    }
}
