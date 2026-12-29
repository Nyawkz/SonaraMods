package dev.sonara.arcanecombat.network;
import dev.sonara.arcanecombat.ArcaneCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record CastAbilityPayload(int abilityIndex) implements CustomPacketPayload {
    public static final Type<CastAbilityPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneCombat.MOD_ID,"cast_ability"));
    public static final StreamCodec<RegistryFriendlyByteBuf,CastAbilityPayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,CastAbilityPayload::abilityIndex,CastAbilityPayload::new);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
