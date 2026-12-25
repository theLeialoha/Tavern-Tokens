package dev.leialoha.mods.taverntokens.networking;

//? if >=1.21 {
/*import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class OpenWalletPayload implements CustomPacketPayload {

    public static final OpenWalletPayload INSTANCE = new OpenWalletPayload();
    public static final Type<OpenWalletPayload> TYPE = new Type<>(PacketConstants.OPEN_WALLET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenWalletPayload> CODEC = StreamCodec.unit(INSTANCE);

    private OpenWalletPayload() {}

    @Override
    public Type<OpenWalletPayload> type() {
        return TYPE;
    }
}
*///?}
