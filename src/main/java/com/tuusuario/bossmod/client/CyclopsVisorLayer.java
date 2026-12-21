package com.tuusuario.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tuusuario.bossmod.BossMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class CyclopsVisorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>>
        extends RenderLayer<S, M> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(BossMod.MOD_ID, "textures/item/proyectarse.png");

    private final ModelPart visorRoot;

    public CyclopsVisorLayer(RenderLayerParent<S, M> parent) {
        super(parent);
        this.visorRoot = createVisorLayer().bakeRoot();
    }

    public static LayerDefinition createVisorLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // frente: [3, 7, 3] -> [13, 10, 4] (UV principal 0,0)
        root.addOrReplaceChild(
                "frente",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-5.0f, -5.5f, -5.2f, 10.0f, 3.0f, 1.2f, new CubeDeformation(0.02f)),
                PartPose.ZERO
        );

        // patilla_izq: [3, 7.5, 4] -> [4, 9.5, 13] (UV 0,8)
        root.addOrReplaceChild(
                "patilla_izq",
                CubeListBuilder.create()
                        .texOffs(0, 8)
                        .addBox(-5.0f, -5.0f, -4.0f, 1.0f, 2.0f, 9.0f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // patilla_izq_punta: [3, 6.5, 12] -> [4, 7.5, 13] (UV 0,16)
        root.addOrReplaceChild(
                "patilla_izq_punta",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(-5.0f, -3.0f, 4.0f, 1.0f, 1.0f, 1.0f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // disco_izq: [2.5, 7, 4] -> [3.0, 10, 7] (UV 24,0)
        root.addOrReplaceChild(
                "disco_izq",
                CubeListBuilder.create()
                        .texOffs(24, 0)
                        .addBox(-5.6f, -5.5f, -4.0f, 0.6f, 3.0f, 3.0f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // patilla_der: [12, 7.5, 4] -> [13, 9.5, 13] (UV 0,8)
        root.addOrReplaceChild(
                "patilla_der",
                CubeListBuilder.create()
                        .texOffs(0, 8)
                        .addBox(4.0f, -5.0f, -4.0f, 1.0f, 2.0f, 9.0f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // patilla_der_punta: [12, 6.5, 12] -> [13, 7.5, 13] (UV 0,16)
        root.addOrReplaceChild(
                "patilla_der_punta",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(4.0f, -3.0f, 4.0f, 1.0f, 1.0f, 1.0f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        // disco_der: [13, 7, 4] -> [13.5, 10, 7] (UV 24,0)
        root.addOrReplaceChild(
                "disco_der",
                CubeListBuilder.create()
                        .texOffs(24, 0)
                        .addBox(5.0f, -5.5f, -4.0f, 0.6f, 3.0f, 3.0f, CubeDeformation.NONE),
                PartPose.ZERO
        );

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (state.headEquipment.isEmpty() || !state.headEquipment.is(BossMod.CYCLOPS_VISOR)) {
            return;
        }

        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);

        collector.submitModelPart(
                visorRoot,
                poseStack,
                RenderTypes.entityCutout(TEXTURE),
                light,
                OverlayTexture.NO_OVERLAY,
                null
        );
        poseStack.popPose();
    }
}
