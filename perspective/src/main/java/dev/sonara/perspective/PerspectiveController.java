package dev.sonara.perspective;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.loading.FMLPaths;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class PerspectiveController {
    public static final class Preset {
        public String id,name;
        public boolean enabled,customCamera,lookAtPlayer,firstPerson,front,customFov;
        public double x,y,z;
        public float yaw,pitch,fov;
        Preset(String id,String name,boolean enabled,boolean customCamera,boolean lookAtPlayer,boolean firstPerson,boolean front,
               double x,double y,double z,float yaw,float pitch,float fov) {
            this.id=id;this.name=name;this.enabled=enabled;this.customCamera=customCamera;this.lookAtPlayer=lookAtPlayer;
            this.firstPerson=firstPerson;this.front=front;this.x=x;this.y=y;this.z=z;this.yaw=yaw;this.pitch=pitch;this.fov=fov;
        }
        Preset copy(String newId,String newName) {
            Preset p=new Preset(newId,newName,true,customCamera,lookAtPlayer,firstPerson,false,x,y,z,yaw,pitch,fov);p.customFov=true;return p;
        }
    }
    private static final LinkedHashMap<String,Preset> PRESETS=new LinkedHashMap<>();
    private static boolean loaded;
    private static String currentId="first_person";
    private static Path file(){return FMLPaths.CONFIGDIR.get().resolve("perspective").resolve("presets.properties");}
    private PerspectiveController(){}
    public static synchronized void load(){
        if(loaded)return;
        PRESETS.clear();
        add(new Preset("first_person","Первое лицо",true,false,false,true,false,0,0,0,0,0,70));
        add(new Preset("third_person","Третье лицо",true,false,false,false,false,0,0,0,0,0,70));
        add(new Preset("front_view","Вид спереди",true,false,false,false,true,0,0,0,0,0,70));
        add(new Preset("dungeons_view","Изометрия (Dungeons)",true,true,true,false,false,9,9,-9,0,0,70));
        add(new Preset("side_view","Вид сбоку",true,true,true,false,false,7,2,0,0,0,70));
        add(new Preset("low_angle","Низкий ракурс",true,true,true,false,false,0,1.5,-6,0,0,70));
        try{
            Files.createDirectories(file().getParent());
            if(Files.exists(file())){
                Properties p=new Properties();try(InputStream in=Files.newInputStream(file())){p.load(in);}
                currentId=p.getProperty("current",currentId);\n                if(currentId.equals("top_down"))currentId="dungeons_view";
                for(String id:PRESETS.keySet())readPreset(p,id,PRESETS.get(id));
                for(String id:p.getProperty("custom.ids","").split(",")){
                    if(id.isBlank())continue;
                    Preset customPreset=new Preset(id,p.getProperty(id+".name",id),bool(p,id+".enabled",true),
                        bool(p,id+".customCamera",true),bool(p,id+".lookAtPlayer",true),bool(p,id+".firstPerson",false),false,
                        num(p,id+".x",0),num(p,id+".y",3),num(p,id+".z",-5),(float)num(p,id+".yaw",0),
                        (float)num(p,id+".pitch",0),(float)num(p,id+".fov",70));
                    customPreset.customFov=bool(p,id+".customFov",true);
                    add(customPreset);
                }
            }
        }catch(IOException ignored){}
        if(!PRESETS.containsKey(currentId)||!PRESETS.get(currentId).enabled)currentId="first_person";
        loaded=true;applyCameraType();
    }
    private static void add(Preset p){PRESETS.put(p.id,p);}
    private static boolean bool(Properties p,String k,boolean d){return Boolean.parseBoolean(p.getProperty(k,Boolean.toString(d)));}
    private static double num(Properties p,String k,double d){try{return Double.parseDouble(p.getProperty(k,Double.toString(d)));}catch(Exception e){return d;}}
    private static void readPreset(Properties p,String id,Preset v){
        v.enabled=bool(p,id+".enabled",v.enabled);v.x=num(p,id+".x",v.x);v.y=num(p,id+".y",v.y);v.z=num(p,id+".z",v.z);
        v.yaw=(float)num(p,id+".yaw",v.yaw);v.pitch=(float)num(p,id+".pitch",v.pitch);v.fov=(float)num(p,id+".fov",v.fov);
        v.lookAtPlayer=bool(p,id+".lookAtPlayer",v.lookAtPlayer);v.customFov=bool(p,id+".customFov",v.customFov);
        v.customCamera=bool(p,id+".customCamera",v.customCamera);v.firstPerson=bool(p,id+".firstPerson",v.firstPerson);v.front=bool(p,id+".front",v.front);
    }
    public static synchronized List<Preset> all(){load();return new ArrayList<>(PRESETS.values());}
    public static synchronized Preset current(){load();return PRESETS.get(currentId);}
    public static synchronized void select(String id){load();if(PRESETS.containsKey(id)&&PRESETS.get(id).enabled){currentId=id;applyCameraType();save();}}
    public static synchronized void next(){
        load();List<Preset> list=new ArrayList<>(PRESETS.values());if(list.isEmpty())return;
        int start=0;for(int i=0;i<list.size();i++)if(list.get(i).id.equals(currentId)){start=i;break;}
        for(int step=1;step<=list.size();step++){Preset p=list.get((start+step)%list.size());if(p.enabled){currentId=p.id;applyCameraType();save();return;}}
    }
    public static synchronized void setEnabled(String id,boolean enabled){
        load();Preset p=PRESETS.get(id);if(p==null)return;p.enabled=enabled;
        if(!enabled&&id.equals(currentId))next();else save();
    }
    public static synchronized void saveAs(String name){
        load();Preset source=current();String base=name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+","-").replaceAll("^-|-$","");
        if(base.isBlank())base="custom-camera";String id=base;int i=2;while(PRESETS.containsKey(id))id=base+"-"+(i++);
        Preset copy=source.copy(id,name.isBlank()?"Мой ракурс":name.trim());copy.customCamera=!copy.firstPerson;copy.front=false;
        add(copy);currentId=id;applyCameraType();save();
    }
    public static synchronized void save(){
        if(!loaded){load();return;}
        Properties p=new Properties();p.setProperty("current",currentId);List<String> custom=new ArrayList<>();
        for(Preset v:PRESETS.values()){
            String id=v.id;p.setProperty(id+".enabled",Boolean.toString(v.enabled));p.setProperty(id+".x",Double.toString(v.x));
            p.setProperty(id+".y",Double.toString(v.y));p.setProperty(id+".z",Double.toString(v.z));p.setProperty(id+".yaw",Float.toString(v.yaw));
            p.setProperty(id+".pitch",Float.toString(v.pitch));p.setProperty(id+".fov",Float.toString(v.fov));
            p.setProperty(id+".lookAtPlayer",Boolean.toString(v.lookAtPlayer));p.setProperty(id+".customFov",Boolean.toString(v.customFov));
            p.setProperty(id+".customCamera",Boolean.toString(v.customCamera));p.setProperty(id+".firstPerson",Boolean.toString(v.firstPerson));p.setProperty(id+".front",Boolean.toString(v.front));
            if(!Set.of("first_person","third_person","front_view","dungeons_view","side_view","low_angle","top_down","under_view").contains(id)){
                custom.add(id);p.setProperty(id+".name",v.name);p.setProperty(id+".customCamera",Boolean.toString(v.customCamera));p.setProperty(id+".firstPerson",Boolean.toString(v.firstPerson));
            }
        }
        p.setProperty("custom.ids",String.join(",",custom));
        try{Files.createDirectories(file().getParent());try(OutputStream out=Files.newOutputStream(file())){p.store(out,"Perspective camera presets");}}catch(IOException ignored){}
    }
    public static synchronized void refresh(){load();applyCameraType();}
    private static void applyCameraType(){
        Minecraft mc=Minecraft.getInstance();if(mc==null)return;Preset p=PRESETS.get(currentId);if(p==null)return;
        mc.options.setCameraType(p.firstPerson?CameraType.FIRST_PERSON:p.front?CameraType.THIRD_PERSON_FRONT:CameraType.THIRD_PERSON_BACK);
    }
}
