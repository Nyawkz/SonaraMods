package dev.sonara.perspective.mixin;

import dev.sonara.perspective.PerspectiveController;
import dev.sonara.perspective.PerspectiveController.Preset;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow protected abstract void setRotation(float yaw,float pitch,float roll);

    @Inject(method="setup",at=@At("TAIL"))
    private void perspective$apply(BlockGetter level,Entity entity,boolean detached,boolean thirdPersonReverse,float partialTick,CallbackInfo ci){
        Preset preset=PerspectiveController.current();
        if(preset==null||!preset.customCamera||preset.firstPerson||entity==null)return;
        Vec3 anchor=entity.getEyePosition(partialTick);
        double radians=Math.toRadians(entity.getYRot());
        Vec3 forward=new Vec3(-Math.sin(radians),0,Math.cos(radians));
        Vec3 right=new Vec3(Math.cos(radians),0,Math.sin(radians));
        Vec3 desired=anchor.add(right.x*preset.x+forward.x*preset.z,preset.y,right.z*preset.x+forward.z*preset.z);
        BlockHitResult hit=level.clip(new ClipContext(anchor,desired,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,entity));
        if(hit.getType()!=HitResult.Type.MISS){
            Vec3 direction=desired.subtract(anchor).normalize();
            desired=hit.getLocation().subtract(direction.scale(0.25));
        }
        float yaw,pitch;
        if(preset.lookAtPlayer){
            Vec3 target=entity.position().add(0,entity.getBbHeight()*0.5,0);
            Vec3 delta=target.subtract(desired);
            double horizontal=Math.sqrt(delta.x*delta.x+delta.z*delta.z);
            yaw=(float)Math.toDegrees(Math.atan2(-delta.x,delta.z));
            pitch=(float)Math.toDegrees(Math.atan2(-delta.y,horizontal));
        }else{yaw=entity.getYRot()+preset.yaw;pitch=preset.pitch;}
        setPosition(desired.x,desired.y,desired.z);
        setRotation(yaw,pitch,0);
    }
}
