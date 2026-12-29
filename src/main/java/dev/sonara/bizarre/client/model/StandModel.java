package dev.sonara.bizarre.client.model;
import dev.sonara.bizarre.entity.StandEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
public final class StandModel extends EntityModel<StandEntity> {
 private final ModelPart root,head,torso,leftArm,rightArm,leftForearm,rightForearm,leftLeg,rightLeg;
 public StandModel(ModelPart root){
  super(RenderType::entityCutoutNoCull);this.root=root;head=root.getChild("head");torso=root.getChild("torso");
  leftArm=root.getChild("left_arm");rightArm=root.getChild("right_arm");
  leftForearm=leftArm.getChild("forearm");rightForearm=rightArm.getChild("forearm");
  leftLeg=root.getChild("left_leg");rightLeg=root.getChild("right_leg");
 }
 public static LayerDefinition createLayer(){
  MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
  PartDefinition torso=root.addOrReplaceChild("torso",CubeListBuilder.create().texOffs(0,30).addBox(-4,-7,-2,8,11,4).texOffs(24,30).addBox(-3,-5,-3,6,6,1),PartPose.offset(0,12,0));
  torso.addOrReplaceChild("abdomen",CubeListBuilder.create().texOffs(0,48).addBox(-2.5f,0,-2.5f,5,4,5),PartPose.offset(0,2,0));
  torso.addOrReplaceChild("collar",CubeListBuilder.create().texOffs(44,30).addBox(-4.5f,-8,-2.5f,9,3,5),PartPose.ZERO);
  root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-3.5f,-7,-3.5f,7,7,7).texOffs(28,0).addBox(-4,-4,-4,8,2,2).texOffs(48,0).addBox(-1,-10,-1,2,4,2).texOffs(52,8).addBox(-2,-2,-4,4,1,1),PartPose.offset(0,4,0));
  PartDefinition leftArm=root.addOrReplaceChild("left_arm",CubeListBuilder.create().texOffs(0,62).addBox(-2,-2,-2,4,8,4).texOffs(18,62).addBox(-2.5f,-2.5f,-2.5f,5,3,5),PartPose.offset(5,7,0));
  PartDefinition leftForearm=leftArm.addOrReplaceChild("forearm",CubeListBuilder.create().texOffs(38,62).addBox(-1.75f,-1,-1.75f,3.5f,6,3.5f),PartPose.offset(0,5,0));
  leftForearm.addOrReplaceChild("fist",CubeListBuilder.create().texOffs(54,62).addBox(-2,-1,-2,4,3,4),PartPose.offset(0,5,0));
  PartDefinition rightArm=root.addOrReplaceChild("right_arm",CubeListBuilder.create().texOffs(0,62).addBox(-2,-2,-2,4,8,4).texOffs(18,62).addBox(-2.5f,-2.5f,-2.5f,5,3,5),PartPose.offset(-5,7,0));
  PartDefinition rightForearm=rightArm.addOrReplaceChild("forearm",CubeListBuilder.create().texOffs(38,62).addBox(-1.75f,-1,-1.75f,3.5f,6,3.5f),PartPose.offset(0,5,0));
  rightForearm.addOrReplaceChild("fist",CubeListBuilder.create().texOffs(54,62).addBox(-2,-1,-2,4,3,4),PartPose.offset(0,5,0));
  root.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(0,82).addBox(-2,-1,-2,4,7,4).texOffs(18,82).addBox(-2,-1,-2.5f,4,3,5),PartPose.offset(2,18,0));
  root.addOrReplaceChild("right_leg",CubeListBuilder.create().texOffs(0,82).addBox(-2,-1,-2,4,7,4).texOffs(18,82).addBox(-2,-1,-2.5f,4,3,5),PartPose.offset(-2,18,0));
  root.addOrReplaceChild("left_pauldron",CubeListBuilder.create().texOffs(38,82).addBox(-3,-2,-3,6,4,6),PartPose.offset(5,6,0));
  root.addOrReplaceChild("right_pauldron",CubeListBuilder.create().texOffs(38,82).addBox(-3,-2,-3,6,4,6),PartPose.offset(-5,6,0));
  return LayerDefinition.create(mesh,128,128);
 }
 @Override public void setupAnim(StandEntity entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch){
  float t=ageInTicks;head.yRot=(float)Math.sin(t*0.035f)*0.035f;head.xRot=(float)Math.sin(t*0.045f)*0.018f;
  torso.yRot=(float)Math.sin(t*0.06f)*0.018f;torso.xRot=(float)Math.sin(t*0.08f)*0.012f;
  leftArm.xRot=-0.12f+(float)Math.sin(t*0.07f)*0.025f;rightArm.xRot=-0.12f-(float)Math.sin(t*0.07f)*0.025f;
  leftForearm.xRot=-0.16f;rightForearm.xRot=-0.16f;
  leftLeg.xRot=(float)Math.sin(t*0.07f)*0.012f;rightLeg.xRot=-leftLeg.xRot;
 }
 @Override public void renderToBuffer(PoseStack poseStack,VertexConsumer buffer,int packedLight,int packedOverlay,int color){root.render(poseStack,buffer,packedLight,packedOverlay,color);}
}
