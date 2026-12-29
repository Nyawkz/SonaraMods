package dev.sonara.arcanecombat.client;

import dev.sonara.arcanecombat.network.EquipRunePayload;
import dev.sonara.arcanecombat.network.ToggleBeltPayload;
import dev.sonara.arcanecombat.state.ArcaneState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public final class RuneBeltScreen extends Screen {
    private static final String[] RUNES = {"ember", "frost", "gale"};
    public RuneBeltScreen() { super(Component.translatable("screen.arcanecombat.title")); }

    @Override protected void init() {
        int cardWidth=112, gap=10, left=(width-(cardWidth*3+gap*2))/2;
        for(int slot=0;slot<3;slot++) {
            final int socket=slot;
            String current=ArcaneState.rune(slot);
            int next=0;
            for(int i=0;i<RUNES.length;i++) if(RUNES[i].equals(current)) next=(i+1)%RUNES.length;
            final String nextRune=RUNES[next];
            Button choose=Button.builder(Component.translatable("screen.arcanecombat.choose",
                Component.translatable("screen.arcanecombat.select_"+nextRune)),
                b->PacketDistributor.sendToServer(new EquipRunePayload(socket,nextRune)))
                .bounds(left+slot*(cardWidth+gap)+6,148,cardWidth-12,22).build();
            choose.active=ArcaneState.beltEquipped();
            addRenderableWidget(choose);
        }
        Button unequip=Button.builder(Component.translatable("screen.arcanecombat.unequip"),
            b->PacketDistributor.sendToServer(new ToggleBeltPayload()))
            .bounds(width/2-105,height-38,100,20).build();
        unequip.active=ArcaneState.beltEquipped();
        addRenderableWidget(unequip);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose())
            .bounds(width/2+5,height-38,100,20).build());
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        g.fill(0,0,width,height,0xFF080D13);
        int l=width/2-202,r=width/2+202;
        g.fill(l,22,r,height-20,0xFF17212B);
        g.fill(l+1,23,r-1,25,0xFFE2C58B);
        g.drawCenteredString(font,title,width/2,34,0xFFF4E7CE);
        boolean equipped=ArcaneState.beltEquipped();
        g.drawCenteredString(font,Component.translatable(equipped?"screen.arcanecombat.belt_equipped":"screen.arcanecombat.belt_missing"),
            width/2,55,equipped?0xFF8FD4A8:0xFFE58D7C);
        int cardWidth=112,gap=10,left=(width-(cardWidth*3+gap*2))/2;
        for(int slot=0;slot<3;slot++) {
            int x=left+slot*(cardWidth+gap),y=88;
            g.fill(x,y,x+cardWidth,y+96,0xFF101820);
            g.fill(x+1,y+1,x+cardWidth-1,y+22,0xFF263746);
            g.drawCenteredString(font,Component.translatable("screen.arcanecombat.slot",slot+1),x+cardWidth/2,y+7,0xFFE2C58B);
            String rune=ArcaneState.rune(slot);
            int ix=x+(cardWidth-32)/2,iy=y+31;
            g.fill(ix-3,iy-3,ix+35,iy+35,0xFF080D13);
            if(!rune.isBlank()) {
                var texture=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    dev.sonara.arcanecombat.ArcaneCombat.MOD_ID,"textures/item/"+rune+"_rune.png");
                g.blit(texture,ix,iy,0,0,32,32,32,32);
            } else g.drawCenteredString(font,"—",x+cardWidth/2,iy+10,0xFF81909D);
            g.drawCenteredString(font,Component.literal(ArcaneState.runeName(rune)),x+cardWidth/2,y+73,
                rune.isBlank()?0xFF8997A4:0xFFE2EAF0);
        }
        g.drawCenteredString(font,Component.translatable("screen.arcanecombat.instructions"),width/2,height-67,0xFF9EADBA);
        super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.setScreen(null);}
}
