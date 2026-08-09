package net.noiilive.hahueuh.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.noiilive.hahueuh.HahUeuh;

public class SubaruTracksuitModel extends HumanoidModel<LivingEntity> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(HahUeuh.MODID, "subaru_tracksuit"), "main");

    public static final ResourceLocation TEXTURE =
            new ResourceLocation(HahUeuh.MODID, "textures/armor/subaru_tracksuit.png");

    private static final CubeDeformation INNER = new CubeDeformation(0.1F);
    private static final CubeDeformation OUTER = new CubeDeformation(0.35F);
    private static final CubeDeformation HOOD = new CubeDeformation(0.6F);

    private final ModelPart hood;
    private final ModelPart torso;
    private final ModelPart waist;
    private final ModelPart leftSleeve;
    private final ModelPart rightSleeve;
    private final ModelPart leftPant;
    private final ModelPart rightPant;
    private final ModelPart leftShoe;
    private final ModelPart rightShoe;
    private EquipmentSlot slot = EquipmentSlot.CHEST;

    public SubaruTracksuitModel(ModelPart root) {
        super(root);
        this.hood = head.getChild("hood");
        this.torso = body.getChild("torso");
        this.waist = body.getChild("waist");
        this.leftSleeve = leftArm.getChild("sleeve");
        this.rightSleeve = rightArm.getChild("sleeve");
        this.leftPant = leftLeg.getChild("pant");
        this.rightPant = rightLeg.getChild("pant");
        this.leftShoe = leftLeg.getChild("shoe");
        this.rightShoe = rightLeg.getChild("shoe");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("hood", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, HOOD), PartPose.ZERO);

        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(), PartPose.ZERO);
        body.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, INNER)
                .texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, OUTER), PartPose.ZERO);
        body.addOrReplaceChild("waist", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, INNER), PartPose.ZERO);

        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        leftArm.addOrReplaceChild("sleeve", CubeListBuilder.create()
                .texOffs(32, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, INNER)
                .texOffs(0, 48).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, OUTER), PartPose.ZERO);

        PartDefinition rightArm = root.addOrReplaceChild("right_arm",
                CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        rightArm.addOrReplaceChild("sleeve", CubeListBuilder.create()
                .texOffs(32, 16).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, INNER).mirror(false)
                .texOffs(0, 48).mirror().addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, OUTER).mirror(false),
                PartPose.ZERO);

        PartDefinition leftLeg = root.addOrReplaceChild("left_leg",
                CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
        leftLeg.addOrReplaceChild("pant", CubeListBuilder.create()
                .texOffs(24, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, INNER)
                .texOffs(40, 32).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, OUTER), PartPose.ZERO);
        leftLeg.addOrReplaceChild("shoe", CubeListBuilder.create()
                .texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, INNER)
                .texOffs(32, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, OUTER), PartPose.ZERO);

        PartDefinition rightLeg = root.addOrReplaceChild("right_leg",
                CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
        rightLeg.addOrReplaceChild("pant", CubeListBuilder.create()
                .texOffs(24, 32).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, INNER).mirror(false)
                .texOffs(40, 32).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, OUTER).mirror(false),
                PartPose.ZERO);
        rightLeg.addOrReplaceChild("shoe", CubeListBuilder.create()
                .texOffs(16, 48).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, INNER).mirror(false)
                .texOffs(32, 48).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, OUTER).mirror(false),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    public void applySlot(EquipmentSlot slot) {
        this.slot = slot;
        updateVisibility();
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        updateVisibility();
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private void updateVisibility() {
        boolean chest = slot == EquipmentSlot.CHEST;
        boolean legs = slot == EquipmentSlot.LEGS;
        boolean feet = slot == EquipmentSlot.FEET;

        head.visible = chest;
        hat.visible = false;
        body.visible = chest || legs;
        leftArm.visible = chest;
        rightArm.visible = chest;
        leftLeg.visible = legs || feet;
        rightLeg.visible = legs || feet;

        hood.visible = chest;
        torso.visible = chest;
        leftSleeve.visible = chest;
        rightSleeve.visible = chest;
        waist.visible = legs;
        leftPant.visible = legs;
        rightPant.visible = legs;
        leftShoe.visible = feet;
        rightShoe.visible = feet;
    }
}
