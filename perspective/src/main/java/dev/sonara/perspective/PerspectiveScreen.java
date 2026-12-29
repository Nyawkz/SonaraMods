package dev.sonara.perspective;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import java.util.List;

@EventBusSubscriber(modid=PerspectiveMod.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
final class PerspectiveMenuEvents {
    private PerspectiveMenuEvents(){}
    @SubscribeEvent static void addButton(ScreenEvent.Init.Post event){
        if(!(event.getScreen() instanceof VideoSettingsScreen screen))return;
        event.addListener(Button.builder(Component.literal("Perspective"),b->Minecraft.getInstance().setScreen(new PerspectiveScreen(screen)))
            .bounds(screen.width/2+2,screen.height-52,98,20).build());
    }
}

final class PerspectiveScreen extends Screen {
    private final Screen parent;
    private PerspectiveController.Preset selected;
    private EditBox customName;
    PerspectiveScreen(Screen parent){super(Component.literal("Perspective"));this.parent=parent;}
    @Override protected void init(){
        PerspectiveController.load();int left=18,right=Math.max(190,width/2-8);
        List<PerspectiveController.Preset> presets=PerspectiveController.all();int y=38;
        for(PerspectiveController.Preset preset:presets){
            addRenderableWidget(Button.builder(Component.literal((preset.id.equals(PerspectiveController.current().id)?"» ":"")+preset.name),
                b->{PerspectiveController.select(preset.id);minecraft.setScreen(new PerspectiveScreen(parent));}).bounds(left,y,150,20).build());
            addRenderableWidget(Button.builder(Component.literal(preset.enabled?"В цикле: ВКЛ":"В цикле: ВЫКЛ"),
                b->{PerspectiveController.setEnabled(preset.id,!preset.enabled);minecraft.setScreen(new PerspectiveScreen(parent));})
                .bounds(left,y+20,150,18).build());
            y+=43;
        }
        selected=PerspectiveController.current();
        addRenderableWidget(slider(right,44,220,"X", -20,20,(int)Math.round(selected.x),v->selected.x=v));
        addRenderableWidget(slider(right,84,220,"Y", -20,30,(int)Math.round(selected.y),v->selected.y=v));
        addRenderableWidget(slider(right,124,220,"Z", -20,20,(int)Math.round(selected.z),v->selected.z=v));
        addRenderableWidget(slider(right,164,220,"Yaw", -180,180,Math.round(selected.yaw),v->selected.yaw=v));
        addRenderableWidget(slider(right,204,220,"Pitch", -90,90,Math.round(selected.pitch),v->selected.pitch=v));
        addRenderableWidget(slider(right,244,220,"FOV", 40,110,Math.round(selected.fov),v->{selected.fov=v;selected.customFov=true;}));
        addRenderableWidget(toggle(right,284,220,"Смотреть на игрока",selected.lookAtPlayer,v->selected.lookAtPlayer=v));
        addRenderableWidget(toggle(right,308,220,"От первого лица",selected.firstPerson,v->{selected.firstPerson=v;selected.customCamera=!v;PerspectiveController.refresh();}));
        customName=new EditBox(font,right,334,220,20,Component.literal("Имя нового пресета"));
        customName.setMaxLength(32);customName.setHint(Component.literal("Название нового ракурса"));addRenderableWidget(customName);
        addRenderableWidget(Button.builder(Component.literal("Сохранить как новый"),b->{PerspectiveController.saveAs(customName.getValue());minecraft.setScreen(new PerspectiveScreen(parent));})
            .bounds(right,358,220,20).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"),b->{PerspectiveController.save();onClose();}).bounds(width/2-50,height-28,100,20).build());
    }
    private AbstractSliderButton slider(int x,int y,int w,String label,int min,int max,int initial,java.util.function.IntConsumer change){
        return new AbstractSliderButton(x,y,w,20,Component.empty(),(double)(initial-min)/(max-min)){
            private int displayValue=initial;
            @Override protected void updateMessage(){displayValue=min+(int)Math.round(this.value*(max-min));setMessage(Component.literal(label+": "+displayValue));}
            @Override protected void applyValue(){displayValue=min+(int)Math.round(this.value*(max-min));change.accept(displayValue);}
        };
    }
    private Button toggle(int x,int y,int w,String label,boolean initial,java.util.function.Consumer<Boolean> change){
        return Button.builder(Component.literal(label+": "+(initial?"ВКЛ":"ВЫКЛ")),b->{boolean next=!b.getMessage().getString().endsWith("ВКЛ");change.accept(next);b.setMessage(Component.literal(label+": "+(next?"ВКЛ":"ВЫКЛ")));})
            .bounds(x,y,w,20).build();
    }
    @Override public void render(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float partial){
        renderBackground(g,mx,my,partial);g.drawCenteredString(font,"Perspective — настройка цикла F5",width/2,12,0xFFFFFF);
        g.drawString(font,"ПЕРСПЕКТИВЫ",18,24,0xA0A0A0);g.drawString(font,"ПОЛОЖЕНИЕ И КАМЕРА",Math.max(190,width/2-8),24,0xA0A0A0);
        g.drawString(font,"F5 переключает только включённые ракурсы.",18,height-42,0xA0A0A0);
        super.render(g,mx,my,partial);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
