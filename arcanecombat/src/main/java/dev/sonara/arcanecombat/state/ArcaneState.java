package dev.sonara.arcanecombat.state;
import dev.sonara.arcanecombat.network.AbilityStatePayload;
public final class ArcaneState {
    private static volatile boolean beltEquipped;
    private static volatile String[] runes={"","",""};
    public static void apply(AbilityStatePayload payload){
        beltEquipped=payload.beltEquipped();
        runes=new String[]{payload.rune0(),payload.rune1(),payload.rune2()};
    }
    public static boolean beltEquipped(){return beltEquipped;}
    public static String rune(int slot){return slot>=0&&slot<3?runes[slot]:"";}
    public static String runeName(String id){
        return switch(id){case "ember"->"Руна пламени";case "frost"->"Руна льда";case "gale"->"Руна ветра";default->"Пусто";};
    }
    private ArcaneState(){}
}
