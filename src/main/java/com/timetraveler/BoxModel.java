package com.timetraveler;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** Простые модели из кубиков. Ноги с именами leg0..leg3 шагают. */
public class BoxModel<T extends Entity> extends HierarchicalModel<T> {
    private final ModelPart root;

    public BoxModel(ModelPart root) {
        this.root = root;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float swing, float amount, float age, float yaw, float pitch) {
        for (int i = 0; i < 4; i++) {
            if (root.hasChild("leg" + i)) {
                float phase = (i == 0 || i == 3) ? 0.0F : (float) Math.PI;
                root.getChild("leg" + i).xRot = Mth.cos(swing * 0.6662F + phase) * amount;
            }
        }
    }

    private static void box(PartDefinition root, String name, float x, float y, float z, int w, int h, int d) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(0, 0).addBox(0, 0, 0, w, h, d),
                PartPose.offset(x, y, z));
    }

    private static void leg(PartDefinition root, int index, float x, float z, int w, int length) {
        root.addOrReplaceChild("leg" + index,
                CubeListBuilder.create().texOffs(0, 0).addBox(-w / 2.0F, 0, -w / 2.0F, w, length, w),
                PartPose.offset(x, 24 - length, z));
    }

    // Ось y смотрит вниз, земля на высоте 24, перед модели - отрицательный z.
    public static LayerDefinition tyrannosaur() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        box(root, "body", -8, -6, -10, 16, 16, 24);
        box(root, "head", -6, -18, -24, 12, 12, 18);
        box(root, "neck", -4, -10, -14, 8, 10, 8);
        box(root, "tail", -4, -4, 14, 8, 8, 22);
        box(root, "arm_left", 8, 2, -9, 3, 8, 3);
        box(root, "arm_right", -11, 2, -9, 3, 8, 3);
        leg(root, 0, 6, 4, 7, 14);
        leg(root, 1, -6, 4, 7, 14);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition brontosaurus() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        box(root, "body", -10, -4, -12, 20, 16, 28);
        box(root, "neck", -3, -30, -16, 6, 30, 8);
        box(root, "head", -4, -36, -24, 8, 8, 14);
        box(root, "tail", -3, 0, 16, 6, 6, 26);
        leg(root, 0, 7, -7, 6, 12);
        leg(root, 1, -7, -7, 6, 12);
        leg(root, 2, 7, 11, 6, 12);
        leg(root, 3, -7, 11, 6, 12);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition car() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        box(root, "body", -10, 12, -16, 20, 8, 32);
        box(root, "windshield", -9, 4, -6, 18, 8, 2);
        for (int i = 0; i < 4; i++) {
            box(root, "wheel" + i, i % 2 == 0 ? -12 : 9, 18, i < 2 ? -13 : 7, 3, 6, 6);
        }
        return LayerDefinition.create(mesh, 128, 128);
    }
}
