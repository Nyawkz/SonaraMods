package dev.sonara.arcanecombat.state;
import dev.sonara.arcanecombat.network.AbilityStatePayload;
public final class ArcaneState {
 private static volatile boolean beltEquipped,spellMode;
 private static volatile String[] runes={"","",""};
 public static void apply(AbilityStatePayload p){beltEquipped=p.beltEquipped();spellMode=p.spellMode();runes=new String[]{p.rune0(),p.rune1(),p.rune2()};}
 public static void setSpellModeLocal(boolean enabled){spellMode=enabled;}
 public static boolean beltEquipped(){return beltEquipped;}
 public static boolean spellMode(){return spellMode;}
 public static String rune(int slot){return slot>=0&&slot<3?runes[slot]:"";}
 public static String runeName(String id){return switch(id){case "ember"->"Руна пламени";case "frost"->"Руна льда";case "gale"->"Руна ветра";default->"Пусто";};}
 private ArcaneState(){}
}