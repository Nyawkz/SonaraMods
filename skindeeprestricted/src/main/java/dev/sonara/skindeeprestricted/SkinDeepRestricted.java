package dev.sonara.skindeeprestricted;
import net.neoforged.fml.common.Mod;
@Mod(SkinDeepRestricted.MOD_ID)
public final class SkinDeepRestricted {
    public static final String MOD_ID = "skindeeprestricted";
    public SkinDeepRestricted() { RestrictedPlayers.load(); }
}
