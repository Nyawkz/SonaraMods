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
    public RuneBeltScreen(){super(Component.translatable("screen.arcanecombat.title"));}
    @Override protected void init(){
        int left=width/2-150;String[] ids={"ember","frost","gale"};
        for(int slot=0;slot<3;slot++){
            final int socket=slot;int x=left+slot*101;
            for(int r=0;r<ids.length;r++){
                String rune=ids[r];int y=116+r*27;
                Button button=Button.builder(Component.translatable("screen.arcanecombat.select_"+rune),
                    b->PacketDistributor.sendToServer(new EquipRunePayload(socket,rune))).bounds(x,y,94,22).build();
                button.active=ArcaneState.beltEquipped();addRenderableWidget(button);
            }
        }
        Button unequip=Button.builder(Component.translatable("screen.arcanecombat.unequip"),
            b->PacketDistributor.sendToServer(new ToggleBeltPayload())).bounds(width/2-75,height-34,150,20).build();
        unequip.active=ArcaneState.beltEquipped();addRenderableWidget(unequip);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(width/2-75,height-58,150,20).build());
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        g.fill(0,0,width,height,0xE90B1018);g.fill(width/2-158,28,width/2+158,height-20,0xF01B2733);
        g.fill(width/2-154,32,width/2+154,75,0xFF27394A);
        g.drawCenteredString(font,title,width/2,14,0xFFF3E4C5);
        g.drawCenteredString(font,Component.translatable(ArcaneState.beltEquipped()?"screen.arcanecombat.belt_equipped":"screen.arcanecombat.belt_missing"),width/2,43,ArcaneState.beltEquipped()?0xFF8FE0B2:0xFFFF9A83);
        int beltSlotX=width/2-10;
        g.fill(beltSlotX-2,52,beltSlotX+20,74,0xFF101923);
        g.fill(beltSlotX-1,53,beltSlotX+19,73,0xFF53677A);
        if(ArcaneState.beltEquipped()){
            var beltTexture=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(dev.sonara.arcanecombat.ArcaneCombat.MOD_ID,"textures/item/rune_belt.png");
            g.blit(beltTexture,beltSlotX+1,55,0,0,16,16,32,32);
        }else{
            g.drawCenteredString(font,Component.literal("—"),width/2+5,58,0xFF9AA9B7);
        }
        g.drawString(font,Component.translatable("screen.arcanecombat.belt_slot"),width/2+17,59,0xFFD8E5EF,false);
        for(int slot=0;slot<3;slot++){
            int x=width/2-150+slot*101;g.fill(x-2,82,x+96,106,0xFF31475A);
            g.drawCenteredString(font,Component.translatable("screen.arcanecombat.slot",slot+1),x+47,90,0xFFFFFFFF);
            g.drawCenteredString(font,Component.literal(ArcaneState.runeName(ArcaneState.rune(slot))),x+47,103,0xFFD8E5EF);
        }
        g.drawCenteredString(font,Component.translatable("screen.arcanecombat.instructions"),width/2,height-78,0xFFB7C6D4);
        super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.setScreen(null);}
}
