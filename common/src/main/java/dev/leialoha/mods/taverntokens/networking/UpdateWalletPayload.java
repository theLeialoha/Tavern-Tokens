package dev.leialoha.mods.taverntokens.networking;

//? if >=1.21 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UpdateWalletPayload(int slot, CompoundTag item) implements CustomPacketPayload {

    public static final Type<UpdateWalletPayload> TYPE = new Type<>(PacketConstants.UPDATE_WALLET_ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateWalletPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.INT, UpdateWalletPayload::slot,
        ByteBufCodecs.TRUSTED_COMPOUND_TAG, UpdateWalletPayload::item,
        UpdateWalletPayload::new);

    @Override
    public Type<UpdateWalletPayload> type() {
        return TYPE;
    }
}
*///?}
