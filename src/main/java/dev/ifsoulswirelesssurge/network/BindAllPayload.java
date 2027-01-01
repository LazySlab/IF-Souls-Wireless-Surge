package dev.ifsoulswirelesssurge.network;

import dev.ifsoulswirelesssurge.IFSoulsWirelessSurge;
import dev.ifsoulswirelesssurge.linker.SoulLinkerItem;
import dev.ifsoulswirelesssurge.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Ctrl-right-click with a soul linker: bind every face of the clicked block. The client cancels the
 * normal use and sends this instead (ctrl is only known client-side).
 */
public record BindAllPayload(BlockPos pos, Direction face, boolean mainHand) implements CustomPacketPayload {
    public static final Type<BindAllPayload> TYPE = new Type<>(IFSoulsWirelessSurge.id("bind_all"));
    public static final StreamCodec<FriendlyByteBuf, BindAllPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BindAllPayload::pos,
            Direction.STREAM_CODEC, BindAllPayload::face,
            ByteBufCodecs.BOOL, BindAllPayload::mainHand,
            BindAllPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Runs on the server thread. */
    public static void handle(BindAllPayload payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            payload.use(player);
        }
    }

    /** Binds if a normal right-click with the linker on this block would have been let through. */
    public void use(ServerPlayer player) {
        InteractionHand hand = mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator()
                || !stack.is(ModItems.SOUL_LINKER.get())
                || !player.serverLevel().isLoaded(pos)
                || !player.canInteractWithBlock(pos, 1.0)
                || !player.serverLevel().mayInteract(player, pos)
                || !player.mayBuild()) {
            return;
        }
        // The client cancelled the normal use, so land protection has not seen this click yet.
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false);
        PlayerInteractEvent.RightClickBlock event = CommonHooks.onRightClickBlock(player, hand, pos, hit);
        if (event.isCanceled() || event.getUseItem().isFalse()) {
            return;
        }
        SoulLinkerItem.bindAll(player, stack, pos, face);
    }
}
