package dev.ifsoulswirelesssurge.surge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

class RangeDisplayTest {
    /** The drawn box and the binding rule must agree on every block around the boundary. */
    @Test
    void boxContainsExactlyTheBlocksInRange() {
        BlockPos surge = new BlockPos(-7, 64, 120);
        for (int range : new int[]{1, 32, 256}) {
            AABB box = RangeDisplay.box(surge, range);
            for (int d = -range - 2; d <= range + 2; d++) {
                for (BlockPos pos : new BlockPos[]{surge.offset(d, 0, 0), surge.offset(0, d, 0), surge.offset(range, -range, d)}) {
                    assertEquals(BindRules.distance(surge, pos) <= range, box.contains(pos.getCenter()),
                            pos + " at range " + range);
                }
            }
        }
    }
}
