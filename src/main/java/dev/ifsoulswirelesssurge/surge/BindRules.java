package dev.ifsoulswirelesssurge.surge;

import net.minecraft.core.BlockPos;

/** The order in which a bind/unbind click is decided. Pure, so it is unit-tested on its own. */
public final class BindRules {
    private BindRules() {
    }

    public enum Result {
        /** Bound and running (or waiting for souls). */
        BOUND,
        /** Bound, but a physical Soul Surge on the same face takes priority for now. */
        BOUND_BLOCKED,
        /** The face was bound to this surge; clicking it again unbinds it. */
        UNBOUND,
        /** The block is tagged as not accelerable (a Soul Surge, a wireless surge, ...). */
        CANT_ACCELERATE,
        /** Farther than the configured range. */
        TOO_FAR,
        /** Another wireless surge already binds this face. */
        OCCUPIED,
        /** Every installed Soul Surge is already used by a binding. */
        NO_CAPACITY;

        public boolean bound() {
            return this == BOUND || this == BOUND_BLOCKED;
        }
    }

    /** Blocks apart on the axis where the two are farthest apart, so everything in range forms a cube. */
    public static int distance(BlockPos a, BlockPos b) {
        return Math.max(Math.abs(a.getX() - b.getX()),
                Math.max(Math.abs(a.getY() - b.getY()), Math.abs(a.getZ() - b.getZ())));
    }

    /**
     * @param boundHere     the face is already bound to this surge
     * @param cantAccelerate the target block carries a cant-accelerate tag
     * @param distance      {@link #distance} between the surge and the target
     * @param range         configured range in blocks
     * @param occupied      another wireless surge holds this face
     * @param used          bindings this surge already has
     * @param capacity      Soul Surges installed in this surge
     * @param physicalSurge a physical Soul Surge is on this face right now
     */
    public static Result decide(boolean boundHere, boolean cantAccelerate, int distance, int range,
                                boolean occupied, int used, int capacity, boolean physicalSurge) {
        if (boundHere) {
            return Result.UNBOUND;
        }
        if (cantAccelerate) {
            return Result.CANT_ACCELERATE;
        }
        if (distance > range) {
            return Result.TOO_FAR;
        }
        if (occupied) {
            return Result.OCCUPIED;
        }
        if (used >= capacity) {
            return Result.NO_CAPACITY;
        }
        return physicalSurge ? Result.BOUND_BLOCKED : Result.BOUND;
    }
}
