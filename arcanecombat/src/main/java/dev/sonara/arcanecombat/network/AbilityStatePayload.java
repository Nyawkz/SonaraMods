package dev.sonara.arcanecombat.network;
import dev.sonara.arcanecombat.ArcaneCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record AbilityStatePayload(boolean beltEquipped,String rune0,String rune1,String rune2,boolean spellMode) implements CustomPacketPayload {
 public static final Type<AbilityStatePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneCombat.MOD_ID,"ability_state"));
 public static final StreamCodec<RegistryFriendlyByteBuf,AbilityStatePayload> STREAM_CODEC=StreamCodec.of(
  (buf,v)->{buf.writeBoolean(v.beltEquipped());buf.writeUtf(v.rune0(),16);buf.writeUtf(v.rune1(),16);buf.writeUtf(v.rune2(),16);buf.writeBoolean(v.spellMode());},
  buf->new AbilityStatePayload(buf.readBoolean(),buf.readUtf(16),buf.readUtf(16),buf.readUtf(16),buf.readBoolean()));
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}