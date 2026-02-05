package white.cupidotag.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import white.cupidotag.entity.LoveArrowEntity;

public class LoveArrowModel extends EntityModel<LoveArrowEntity> {
    private final ModelPart root;

    public LoveArrowModel(ModelPart root) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.root = root;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();

        // Cuerpo principal de la flecha (vara)
        modelPartData.addChild("shaft",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F),
                ModelTransform.NONE
        );

        // Punta de la flecha
        modelPartData.addChild("tip",
                ModelPartBuilder.create()
                        .uv(8, 0)
                        .cuboid(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                ModelTransform.NONE
        );

        // Pluma 1 (horizontal)
        modelPartData.addChild("feather1",
                ModelPartBuilder.create()
                        .uv(0, 10)
                        .cuboid(-3.0F, 3.0F, 0.0F, 6.0F, 3.0F, 0.0F),
                ModelTransform.NONE
        );

        // Pluma 2 (vertical)
        modelPartData.addChild("feather2",
                ModelPartBuilder.create()
                        .uv(0, 10)
                        .cuboid(0.0F, 3.0F, -3.0F, 0.0F, 3.0F, 6.0F),
                ModelTransform.NONE
        );

        return TexturedModelData.of(modelData, 32, 32);
    }

    @Override
    public void setAngles(LoveArrowEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light,
                       int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}