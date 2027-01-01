package dev.ifsoulswirelesssurge.network;

import dev.ifsoulswirelesssurge.linker.SoulLinkerItem;
import dev.ifsoulswirelesssurge.registry.ModItems;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.network.NetworkEvent;

/**
 * Ctrl-right-click with a soul linker: bind every face of the clicked block. The client cancels the
 * normal use and sends this instead (ctrl is only known client-side).
 */
public record BindAllPacket(BlockPos pos, Direction face, boolean mainHand) {
    public static void encode(BindAllPacket packet, FriendlyByteBuf buf) {
        buf.writeBlockPos(packet.pos);
        buf.writeEnum(packet.face);
        buf.writeBoolean(packet.mainHand);
    }

    public static BindAllPacket decode(FriendlyByteBuf buf) {
        return new BindAllPacket(buf.readBlockPos(), buf.readEnum(Direction.class), buf.readBoolean());
    }

    public static void handle(BindAllPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null) {
                packet.use(player);
            }
        });
        context.get().setPacketHandled(true);
    }

    /** Binds if a normal right-click with the linker on this block would have been let through. */
    public void use(ServerPlayer player) {
        InteractionHand hand = mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator()
                || !stack.is(ModItems.SOUL_LINKER.get())
                || !player.serverLevel().isLoaded(pos)
                || !player.canReach(pos, 1.0)
                || !player.serverLevel().mayInteract(player, pos)
                || !player.mayBuild()) {
            return;
        }
        // The client cancelled the normal use, so land protection has not seen this click yet.
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false);
        PlayerInteractEvent.RightClickBlock event = ForgeHooks.onRightClickBlock(player, hand, pos, hit);
        if (event.isCanceled() || event.getUseItem() == Event.Result.DENY) {
            return;
        }
        SoulLinkerItem.bindAll(player, stack, pos, face);
    }
}
