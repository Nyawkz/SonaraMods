package dev.sonara.arcanecombat.network;
import dev.sonara.arcanecombat.ArcaneCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record ToggleSpellModePayload(boolean enabled) implements CustomPacketPayload {
 public static final Type<ToggleSpellModePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneCombat.MOD_ID,"toggle_spell_mode"));
 public static final StreamCodec<RegistryFriendlyByteBuf,ToggleSpellModePayload> STREAM_CODEC=StreamCodec.of((buf,p)->buf.writeBoolean(p.enabled()),buf->new ToggleSpellModePayload(buf.readBoolean()));
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}