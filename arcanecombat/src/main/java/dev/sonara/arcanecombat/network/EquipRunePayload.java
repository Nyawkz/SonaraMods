package dev.sonara.arcanecombat.network;
import dev.sonara.arcanecombat.ArcaneCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record EquipRunePayload(int slot,String runeId) implements CustomPacketPayload {
    public static final Type<EquipRunePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneCombat.MOD_ID,"equip_rune"));
    public static final StreamCodec<RegistryFriendlyByteBuf,EquipRunePayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,EquipRunePayload::slot,ByteBufCodecs.STRING_UTF8,EquipRunePayload::runeId,EquipRunePayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
