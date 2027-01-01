package dev.ifsoulswirelesssurge.surge;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Wireless surges whose range the local player has switched on. Client-side view state: only the
 * client thread touches it, nothing is saved or sent, and leaving the world clears it.
 */
public final class RangeDisplay {
    private static final Set<BlockPos> SHOWN = new HashSet<>();
    private static ResourceKey<Level> dimension;

    private RangeDisplay() {
    }

    public static boolean isShown(Level level, BlockPos pos) {
        enter(level);
        return SHOWN.contains(pos);
    }

    /** Switches the display for one surge; returns whether it is now shown. */
    public static boolean toggle(Level level, BlockPos pos) {
        enter(level);
        if (SHOWN.remove(pos)) {
            return false;
        }
        return SHOWN.add(pos.immutable());
    }

    /** Drops entries for which {@code gone} holds, then returns the remaining surges of {@code level}. */
    public static Set<BlockPos> shown(Level level, Predicate<BlockPos> gone) {
        enter(level);
        SHOWN.removeIf(gone);
        return SHOWN;
    }

    public static void clear() {
        SHOWN.clear();
        dimension = null;
    }

    /** The outer surface of every block within {@code range} by {@link BindRules#distance}. */
    public static AABB box(BlockPos surge, int range) {
        return new AABB(surge).inflate(range);
    }

    /** Changing dimension switches everything off, so positions never leak into another level. */
    private static void enter(Level level) {
        if (level.dimension() != dimension) {
            SHOWN.clear();
            dimension = level.dimension();
        }
    }
}
