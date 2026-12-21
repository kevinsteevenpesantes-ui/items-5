package com.tuusuario.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tuusuario.bossmod.BossMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

public class CyclopsVisorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>>
        extends RenderLayer<S, M> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(BossMod.MOD_ID, "textures/item/proyectarse.png");

    private final net.minecraft.client.model.geom.ModelPart visorRoot;

    public CyclopsVisorLayer(RenderLayerParent<S, M> parent) {
        super(parent);
        this.visorRoot = createVisorLayer().bakeRoot();
    }

    public static LayerDefinition createVisorLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Marco frontal amarillo alineado a los ojos (cabeza va de y=-8 a y=0, frente en z=-4)
        root.addOrReplaceChild(
                "front_frame",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5f, -6.5f, -5.2f, 9.0f, 2.5f, 1.4f, new CubeDeformation(0.05f)),
                PartPose.ZERO
        );

        // Patilla izquierda
        root.addOrReplaceChild(
                "temple_left",
                CubeListBuilder.create()
                        .texOffs(0, 6)
                        .addBox(-4.8f, -6.0f, -4.2f, 1.0f, 1.6f, 8.6f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // Patilla derecha
        root.addOrReplaceChild(
                "temple_right",
                CubeListBuilder.create()
                        .texOffs(0, 6)
                        .addBox(3.8f, -6.0f, -4.2f, 1.0f, 1.6f, 8.6f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // Detalle circular lateral izquierdo
        root.addOrReplaceChild(
                "disc_left",
                CubeListBuilder.create()
                        .texOffs(18, 0)
                        .addBox(-5.3f, -6.2f, -1.6f, 0.7f, 2.2f, 2.2f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // Detalle circular lateral derecho
        root.addOrReplaceChild(
                "disc_right",
                CubeListBuilder.create()
                        .texOffs(18, 0)
                        .addBox(4.6f, -6.2f, -1.6f, 0.7f, 2.2f, 2.2f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.getEquipment(EquipmentSlot.HEAD).isEmpty()
                || !state.getEquipment(EquipmentSlot.HEAD).is(BossMod.CYCLOPS_VISOR)) {
            return;
        }

        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);
        poseStack.translate(0.0f, 0.0f, -0.02f);

        collector.submitModelPart(
                visorRoot,
                poseStack,
                RenderType.entityCutoutNoCull(TEXTURE),
                light,
                OverlayTexture.NO_OVERLAY,
                null
        );
        poseStack.popPose();
    }
}
