package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.GameHooks;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.netty.channel.ChannelHandlerContext;

/**
 * Packet tap: fires SEND before a packet leaves and RECEIVE before an
 * incoming packet is handled. Cancelling drops the packet.
 */
@Mixin(ClientConnection.class)
abstract class PacketHookMixin {

    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void apple$onSend(Packet<?> packet, CallbackInfo ci) {
        if (GameHooks.firePacketSend(packet)) {
            ci.cancel();
        }
    }

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V",
            at = @At("HEAD"), cancellable = true)
    private void apple$onReceive(ChannelHandlerContext context, Packet<?> packet, CallbackInfo ci) {
        if (GameHooks.firePacketReceive(packet)) {
            ci.cancel();
        }
    }
}
