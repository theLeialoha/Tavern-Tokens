package dev.leialoha.mods.taverntokens.networking;

//? if >=1.21 {
/*import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;
import dev.leialoha.mods.taverntokens.wallet.WalletScreenMenuProvider;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class PacketHandler {

    private PacketHandler() {}

    public static void requestWallet() {
        PlatformHook.get().sendToServer(OpenWalletPayload.INSTANCE);
    }

    public static void updateWalletSlot(ServerPlayer player, int slot, CompoundTag item) {
        PlatformHook.get().sendToPlayer(player, new UpdateWalletPayload(slot, item));
    }

    public static void openWallet(Player player) {
        player.openMenu(new WalletScreenMenuProvider());
    }

    public static void receiveWalletSlot(Player player, UpdateWalletPayload payload) {
        ((PlayerWithBagInventory) player).getWalletInventory()
            .updateSlot(payload.slot(), WalletItemStack.fromTag(payload.item(), player.level().registryAccess()));
    }
}
*///?} else {
import dev.leialoha.mods.taverntokens.TavernTokens;
import dev.leialoha.mods.taverntokens.interfaces.PlayerWithBagInventory;
import dev.leialoha.mods.taverntokens.wallet.WalletInventory;
import dev.leialoha.mods.taverntokens.wallet.WalletItemStack;
import dev.leialoha.mods.taverntokens.wallet.WalletScreenMenuProvider;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.SimpleChannelInboundHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public abstract class PacketHandler {

    public final static void requestWallet() {
        Packet<?> packet = createPlayC2SPacket(PacketConstants.OPEN_WALLET_ID, createByteBuf());
        sendPacketToServer(packet);
    }

    public static void updateWalletSlot(ServerPlayer serverPlayer, int slot, CompoundTag itemCompound) {
        FriendlyByteBuf buf = createByteBuf();
        buf.writeInt(slot);
        buf.writeNbt(itemCompound);

        Packet<?> packet = createPlayS2CPacket(PacketConstants.UPDATE_WALLET_ID, buf);
        sendPacketToClient(serverPlayer, packet);
    }

    protected static final FriendlyByteBuf createByteBuf() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }

    public static final ServerboundCustomPayloadPacket createPlayC2SPacket(ResourceLocation channelName,
            FriendlyByteBuf buf) {
        return new ServerboundCustomPayloadPacket(channelName, buf);
    }

    public static final ClientboundCustomPayloadPacket createPlayS2CPacket(ResourceLocation channelName,
            FriendlyByteBuf buf) {
        return new ClientboundCustomPayloadPacket(channelName, buf);
    }

    public static final void sendPacketToServer(Packet<?> packet) {
        if (Minecraft.getInstance().getConnection() != null) {
            Minecraft.getInstance().getConnection().send(packet);
        }
    }

    public static final void sendPacketToClient(ServerPlayer serverPlayer, Packet<?> packet) {
        serverPlayer.connection.send(packet);
    }

    public static final void injectServer(ServerPlayer serverPlayer, Connection connection) {
        ChannelPipeline pipeline = connection.channel.pipeline();

        pipeline.addBefore("packet_handler", TavernTokens.MOD_ID, new SimpleChannelInboundHandler<Packet<?>>() {
            protected void channelRead0(ChannelHandlerContext ctx, Packet<?> packet) throws Exception {
                ServerPlayer player = serverPlayer.getServer().getPlayerList().getPlayer(serverPlayer.getUUID());

                if (packet instanceof ServerboundCustomPayloadPacket customPayloadPacket) {
                    if (customPayloadPacket.getIdentifier().equals(PacketConstants.OPEN_WALLET_ID)) {
                        player.openMenu(new WalletScreenMenuProvider());
                        return;
                    }
                }
                ctx.fireChannelRead(packet);
            };
        });
    }

    public static final void uninjectServer(Connection connection) {
        ChannelPipeline pipeline = connection.channel.pipeline();
        if (pipeline.get(TavernTokens.MOD_ID) != null)
            pipeline.remove(TavernTokens.MOD_ID);
    }

    public static final void injectClient(LocalPlayer player, Connection connection) {
        connection.channel.pipeline().addBefore("packet_handler", TavernTokens.MOD_ID,
                new SimpleChannelInboundHandler<Packet<?>>() {
                    protected void channelRead0(ChannelHandlerContext ctx, Packet<?> packet) throws Exception {
                        if (packet instanceof ClientboundCustomPayloadPacket customPayloadPacket) {
                            FriendlyByteBuf buf = customPayloadPacket.getData();

                            if (customPayloadPacket.getIdentifier().equals(PacketConstants.UPDATE_WALLET_ID)) {
                                WalletInventory walletInventory = ((PlayerWithBagInventory) player)
                                        .getWalletInventory();

                                int slot = buf.readInt();
                                WalletItemStack itemStack = WalletItemStack.fromTag(buf.readNbt(), player.level().registryAccess());
                                walletInventory.updateSlot(slot, itemStack);

                                return;
                            }
                        }
                        ctx.fireChannelRead(packet);
                    };
                });
    }

    public static final void uninjectClient(Connection connection) {
        if (connection.channel.pipeline().get(TavernTokens.MOD_ID) != null)
            connection.channel.pipeline().remove(TavernTokens.MOD_ID);
    }

}
//?}
