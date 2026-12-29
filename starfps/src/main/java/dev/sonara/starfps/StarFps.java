package dev.sonara.starfps;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.IntConsumer;

@Mod(StarFps.MOD_ID)
public final class StarFps {
    public static final String MOD_ID = "starfps";
    public StarFps() {}
}

@EventBusSubscriber(modid=StarFps.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
final class StarFpsClientEvents {
    private StarFpsClientEvents() {}
    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        StarFpsOptimizer.tick();
        Minecraft mc = Minecraft.getInstance();
        while (StarFpsKeybinds.OPEN_SETTINGS.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                StarFpsProfiles.load();
                mc.setScreen(new StarFpsScreen(null));
            }
        }
    }
}

@EventBusSubscriber(modid=StarFps.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
final class StarFpsKeybinds {
    static final KeyMapping OPEN_SETTINGS = new KeyMapping("key.starfps.open_settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, "key.categories.starfps");
    private StarFpsKeybinds() {}
    @SubscribeEvent static void register(RegisterKeyMappingsEvent event) { event.register(OPEN_SETTINGS); }
}

@EventBusSubscriber(modid=StarFps.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
final class StarFpsMenuIntegration {
    private StarFpsMenuIntegration() {}
    @SubscribeEvent static void addGraphicsButton(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof VideoSettingsScreen screen)) return;
        event.addListener(Button.builder(Component.literal("StarFPS"), button -> {
            StarFpsProfiles.load();
            Minecraft.getInstance().setScreen(new StarFpsScreen(screen));
        }).bounds(screen.width / 2 - 100, screen.height - 52, 98, 20).build());
    }
}

final class StarFpsProfiles {
    static final class Profile {
        String id,name;
        int renderDistance,entityDistance,particles,biomeBlend,mipmaps,targetFps;
        boolean adaptive,clouds,shadows,disabled;
        Profile(String id,String name,int rd,int ed,int particles,int blend,int mip,int fps,boolean adaptive,boolean clouds,boolean shadows,boolean disabled) {
            this.id=id;this.name=name;renderDistance=rd;entityDistance=ed;this.particles=particles;biomeBlend=blend;mipmaps=mip;targetFps=fps;
            this.adaptive=adaptive;this.clouds=clouds;this.shadows=shadows;this.disabled=disabled;
        }
        Profile copy(String id,String name) { return new Profile(id,name,renderDistance,entityDistance,particles,biomeBlend,mipmaps,targetFps,adaptive,clouds,shadows,false); }
    }
    private static final Map<String,Profile> ALL=new LinkedHashMap<>();
    private static String selected="performance";
    private static boolean loaded;
    private static Path config(){return FMLPaths.CONFIGDIR.get().resolve("starfps");}
    private static Path customDir(){return config().resolve("profiles");}
    static synchronized void load() {
        if(loaded)return;
        ALL.clear();
        ALL.put("performance",new Profile("performance","Performance",10,80,2,1,1,100,true,false,false,false));
        ALL.put("low",new Profile("low","Low",7,65,2,1,1,75,true,false,false,false));
        ALL.put("potato",new Profile("potato","Potato",5,50,2,0,0,30,true,false,false,false));
        ALL.put("disabled",new Profile("disabled","Disabled",12,100,0,2,2,60,false,true,true,true));
        try {
            Files.createDirectories(customDir());
            try(var stream=Files.list(customDir())) { stream.filter(p->p.toString().endsWith(".properties")).forEach(StarFpsProfiles::read); }
            Path selectedFile=config().resolve("selected.txt");
            if(Files.exists(selectedFile))selected=Files.readString(selectedFile).trim();
        } catch(IOException ignored) {}
        if(!ALL.containsKey(selected))selected="performance";
        loaded=true;
        StarFpsOptimizer.apply(ALL.get(selected));
    }
    private static int num(Properties p,String key,int fallback){try{return Integer.parseInt(p.getProperty(key,""+fallback));}catch(Exception e){return fallback;}}
    private static void read(Path path) {
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(path)) {
            p.load(in);String id=path.getFileName().toString().replaceFirst("\\.properties$","");
            ALL.put(id,new Profile(id,p.getProperty("name",id),num(p,"renderDistance",8),num(p,"entityDistance",75),num(p,"particles",1),
                num(p,"biomeBlend",1),num(p,"mipmaps",1),num(p,"targetFps",45),Boolean.parseBoolean(p.getProperty("adaptive","true")),
                Boolean.parseBoolean(p.getProperty("clouds","false")),Boolean.parseBoolean(p.getProperty("shadows","false")),false));
        } catch(IOException ignored) {}
    }
    static synchronized Profile current(){load();return ALL.get(selected);}
    static synchronized List<Profile> custom(){load();return ALL.values().stream().filter(p->!Set.of("performance","low","potato","disabled").contains(p.id)).toList();}
    static synchronized void select(String id) {
        load();if(!ALL.containsKey(id))return;selected=id;
        try{Files.createDirectories(config());Files.writeString(config().resolve("selected.txt"),id);}catch(IOException ignored){}
        StarFpsOptimizer.apply(ALL.get(id));
    }
    static synchronized void save(String name,Profile source) {
        load();String id=name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+","-").replaceAll("^-|-$","");
        if(id.isBlank())id="my-profile";if(Set.of("performance","low","potato","disabled").contains(id))id="custom-"+id;
        Profile p=source.copy(id,name.trim().isEmpty()?"My profile":name.trim());ALL.put(id,p);
        Properties props=new Properties();props.setProperty("name",p.name);
        props.setProperty("renderDistance",""+p.renderDistance);props.setProperty("entityDistance",""+p.entityDistance);
        props.setProperty("particles",""+p.particles);props.setProperty("biomeBlend",""+p.biomeBlend);
        props.setProperty("mipmaps",""+p.mipmaps);props.setProperty("targetFps",""+p.targetFps);
        props.setProperty("adaptive",""+p.adaptive);props.setProperty("clouds",""+p.clouds);props.setProperty("shadows",""+p.shadows);
        try{Files.createDirectories(customDir());try(OutputStream out=Files.newOutputStream(customDir().resolve(id+".properties"))){props.store(out,"StarFPS custom profile");}}catch(IOException ignored){}
        select(id);
    }
}

final class StarFpsOptimizer {
    private record Snapshot(int rd,double entities,ParticleStatus particles,CloudStatus clouds,int blend,int mipmaps,boolean shadows,boolean ao) {}
    private static Snapshot baseline;
    private static int dynamicDistance=-1,ticks,lowSamples,highSamples;
    private static Path baselineFile(){return FMLPaths.CONFIGDIR.get().resolve("starfps").resolve("vanilla.properties");}
    private StarFpsOptimizer() {}
    static void apply(StarFpsProfiles.Profile p) {
        Options o=Minecraft.getInstance().options;
        if(p.disabled){restore(o);return;}
        if(baseline==null)baseline=loadBaseline();
        if(baseline==null){baseline=capture(o);saveBaseline(baseline);}
        dynamicDistance=p.renderDistance;ticks=0;lowSamples=0;highSamples=0;applyValues(o,p,dynamicDistance);
    }
    static void tick() {
        StarFpsProfiles.Profile p=StarFpsProfiles.current();
        if(p==null||p.disabled||!p.adaptive||net.neoforged.fml.ModList.get().isLoaded("distanthorizons"))return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.screen!=null)return;
        if(++ticks<100)return;ticks=0;
        int fps=mc.getFps(),next=dynamicDistance<0?p.renderDistance:dynamicDistance;
        if(fps<p.targetFps-10){lowSamples++;highSamples=0;}
        else if(fps>p.targetFps+20){highSamples++;lowSamples=0;}
        else {lowSamples=0;highSamples=0;}
        if(lowSamples>=3){next=Math.max(2,next-1);lowSamples=0;highSamples=0;}
        else if(highSamples>=6){next=Math.min(p.renderDistance,next+1);lowSamples=0;highSamples=0;}
        if(next!=dynamicDistance){dynamicDistance=next;applyValues(mc.options,p,next);}
    }
    static int actualDistance(){return dynamicDistance<0?Minecraft.getInstance().options.renderDistance().get():dynamicDistance;}
    private static void applyValues(Options o,StarFpsProfiles.Profile p,int rd) {
        o.renderDistance().set(Math.max(2,Math.min(32,rd)));
        o.entityDistanceScaling().set(Math.max(.25,Math.min(1,p.entityDistance/100.0)));
        o.particles().set(p.particles==2?ParticleStatus.MINIMAL:p.particles==1?ParticleStatus.DECREASED:ParticleStatus.ALL);
        o.cloudStatus().set(p.clouds?CloudStatus.FANCY:CloudStatus.OFF);
        o.biomeBlendRadius().set(Math.max(0,Math.min(7,p.biomeBlend)));
        o.mipmapLevels().set(Math.max(0,Math.min(4,p.mipmaps)));
        o.entityShadows().set(p.shadows);o.ambientOcclusion().set(false);
    }
    private static Snapshot capture(Options o){return new Snapshot(o.renderDistance().get(),o.entityDistanceScaling().get(),o.particles().get(),o.cloudStatus().get(),o.biomeBlendRadius().get(),o.mipmapLevels().get(),o.entityShadows().get(),o.ambientOcclusion().get());}
    private static void restore(Options o) {
        if(baseline==null)baseline=loadBaseline();if(baseline==null)return;
        o.renderDistance().set(baseline.rd());o.entityDistanceScaling().set(baseline.entities());o.particles().set(baseline.particles());
        o.cloudStatus().set(baseline.clouds());o.biomeBlendRadius().set(baseline.blend());o.mipmapLevels().set(baseline.mipmaps());
        o.entityShadows().set(baseline.shadows());o.ambientOcclusion().set(baseline.ao());dynamicDistance=-1;
    }
    private static Snapshot loadBaseline() {
        if(!Files.exists(baselineFile()))return null;Properties p=new Properties();
        try(InputStream in=Files.newInputStream(baselineFile())) {
            p.load(in);return new Snapshot(Integer.parseInt(p.getProperty("rd")),Double.parseDouble(p.getProperty("entities")),
                ParticleStatus.valueOf(p.getProperty("particles")),CloudStatus.valueOf(p.getProperty("clouds")),
                Integer.parseInt(p.getProperty("blend")),Integer.parseInt(p.getProperty("mipmaps")),
                Boolean.parseBoolean(p.getProperty("shadows")),Boolean.parseBoolean(p.getProperty("ao")));
        } catch(Exception ignored){return null;}
    }
    private static void saveBaseline(Snapshot s) {
        Properties p=new Properties();p.setProperty("rd",""+s.rd());p.setProperty("entities",""+s.entities());p.setProperty("particles",s.particles().name());
        p.setProperty("clouds",s.clouds().name());p.setProperty("blend",""+s.blend());p.setProperty("mipmaps",""+s.mipmaps());
        p.setProperty("shadows",""+s.shadows());p.setProperty("ao",""+s.ao());
        try{Files.createDirectories(baselineFile().getParent());try(OutputStream out=Files.newOutputStream(baselineFile())){p.store(out,"StarFPS original vanilla options");}}catch(IOException ignored){}
    }
}

@EventBusSubscriber(modid=StarFps.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
final class StarFpsRenderEvents {
    private StarFpsRenderEvents() {}
    @SubscribeEvent static void onRenderLiving(RenderLivingEvent.Pre<?,?> event) {
        Minecraft mc=Minecraft.getInstance();if(mc.player==null||event.getEntity() instanceof Player)return;
        StarFpsProfiles.Profile p=StarFpsProfiles.current();if(p.disabled)return;
        var entity=event.getEntity();if(entity.hasCustomName()||entity.isVehicle())return;
        double max=Math.max(24.0,p.renderDistance*16.0);
        if(entity.distanceToSqr(mc.player)>max*max)event.setCanceled(true);
    }
}

final class StarFpsScreen extends Screen {
    private final Screen parent;
    private StarFpsProfiles.Profile profile;private EditBox name;
    StarFpsScreen(Screen parent){super(Component.literal("StarFPS"));this.parent=parent;}
    @Override protected void init() {
        StarFpsProfiles.load();profile=StarFpsProfiles.current();int c=width/2,l=c-205,r=c+12;
        addRenderableWidget(Button.builder(Component.literal("Performance"),b->select("performance")).bounds(l,35,100,22).build());
        addRenderableWidget(Button.builder(Component.literal("Low"),b->select("low")).bounds(l+103,35,65,22).build());
        addRenderableWidget(Button.builder(Component.literal("Potato"),b->select("potato")).bounds(l+171,35,75,22).build());
        addRenderableWidget(Button.builder(Component.literal("Disabled"),b->select("disabled")).bounds(l+249,35,85,22).build());
        List<StarFpsProfiles.Profile> custom=StarFpsProfiles.custom();int x=l;
        for(int i=Math.max(0,custom.size()-4);i<custom.size();i++){var item=custom.get(i);int bx=x;addRenderableWidget(Button.builder(Component.literal(item.name),b->select(item.id)).bounds(bx,62,100,20).build());x+=103;}
        addRenderableWidget(slider(l,112,195,"Дальность прорисовки",2,32,profile.renderDistance,v->profile.renderDistance=v));
        addRenderableWidget(slider(l,151,195,"Дальность сущностей, %",25,100,profile.entityDistance,v->profile.entityDistance=v));
        addRenderableWidget(slider(l,190,195,"Частицы (0–2)",0,2,profile.particles,v->profile.particles=v));
        addRenderableWidget(slider(l,229,195,"Смешивание биомов",0,7,profile.biomeBlend,v->profile.biomeBlend=v));
        addRenderableWidget(slider(r,112,195,"Mipmap",0,4,profile.mipmaps,v->profile.mipmaps=v));
        addRenderableWidget(slider(r,151,195,"Целевой FPS",20,120,profile.targetFps,v->profile.targetFps=v));
        Button adaptiveButton=toggle(r,190,"Адаптивная дальность",profile.adaptive,v->profile.adaptive=v);
        if(net.neoforged.fml.ModList.get().isLoaded("distanthorizons")) {
            adaptiveButton.active=false;
            profile.adaptive=false;
        }
        addRenderableWidget(adaptiveButton);
        addRenderableWidget(toggle(r,219,"Облака",profile.clouds,v->profile.clouds=v));
        addRenderableWidget(toggle(r,248,"Тени сущностей",profile.shadows,v->profile.shadows=v));
        name=new EditBox(font,l,306,250,22,Component.literal("Имя профиля"));name.setMaxLength(32);name.setHint(Component.literal("Название нового профиля"));addRenderableWidget(name);
        addRenderableWidget(Button.builder(Component.literal("Сохранить свой профиль"),b->{if(!name.getValue().isBlank()){StarFpsProfiles.save(name.getValue(),profile);minecraft.setScreen(new StarFpsScreen(parent));}}).bounds(l+258,306,175,22).build());
        addRenderableWidget(Button.builder(Component.literal("Готово"),b->onClose()).bounds(c-50,height-34,100,22).build());
    }
    private AbstractSliderButton slider(int x,int y,int w,String label,int min,int max,int initial,IntConsumer change) {
        return new AbstractSliderButton(x,y,w,22,Component.empty(),(double)(initial-min)/(max-min)) {
            private int current=initial;
            @Override protected void updateMessage(){current=min+(int)Math.round(this.value*(max-min));setMessage(Component.literal(label + ": " + current));}
            @Override protected void applyValue(){current=min+(int)Math.round(this.value*(max-min));change.accept(current);StarFpsOptimizer.apply(profile);}
        };
    }
    private Button toggle(int x,int y,String label,boolean initial,java.util.function.Consumer<Boolean> change) {
        return Button.builder(Component.literal(label+": "+(initial?"ВКЛ":"ВЫКЛ")),b->{boolean next=!b.getMessage().getString().endsWith("ВКЛ");b.setMessage(Component.literal(label+": "+(next?"ВКЛ":"ВЫКЛ")));change.accept(next);StarFpsOptimizer.apply(profile);}).bounds(x,y,195,22).build();
    }
    private void select(String id){StarFpsProfiles.select(id);minecraft.setScreen(new StarFpsScreen(parent));}
    @Override public void render(net.minecraft.client.gui.GuiGraphics g,int mx,int my,float partial) {
        g.fill(0,0,width,height,0xF0101218);g.fill(width/2-212,86,width/2+212,302,0xD0202530);g.fill(width/2-212,30,width/2+212,84,0xB0181D26);g.drawCenteredString(font,"StarFPS — настройки производительности",width/2,13,0xFFFFFF);
        g.drawString(font,"Готовые профили",width/2-205,24,0xA0A0A0);
        g.drawString(font,"Параметры выбранного профиля",width/2-205,91,0xFFFFFF);
        g.drawString(font,"Дальность прорисовки (чанки)",width/2-205,104,0xD0D0D0);
        g.drawString(font,"Дальность сущностей (%)",width/2-205,143,0xD0D0D0);
        g.drawString(font,"Количество частиц",width/2-205,182,0xD0D0D0);
        g.drawString(font,"Смешивание биомов",width/2-205,221,0xD0D0D0);
        g.drawString(font,"Уровень mipmap",width/2+12,104,0xD0D0D0);
        g.drawString(font,"Целевой FPS",width/2+12,143,0xD0D0D0);
        g.drawString(font,"Текущая дальность: "+StarFpsOptimizer.actualDistance()+" / профиль: "+profile.renderDistance+" чанков",width/2-205,340,0xB0B0B0);
        g.drawString(font,"Профили сохраняются в .minecraft/config/starfps/",width/2-205,354,0x909090);
        if(net.neoforged.fml.ModList.get().isLoaded("distanthorizons"))
            g.drawString(font,"Distant Horizons обнаружен: адаптивная дальность отключена.",width/2-205,372,0xFFCC55);
        else
            g.drawString(font,"Проверка раз в 5 сек.; снижение после 15 сек. низкого FPS.",width/2-205,372,0x909090);
        super.render(g,mx,my,partial);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
