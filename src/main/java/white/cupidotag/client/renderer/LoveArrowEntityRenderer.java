package white.cupidotag.client.renderer;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import white.cupidotag.CupidoTag;
import white.cupidotag.entity.LoveArrowEntity;

public class LoveArrowEntityRenderer extends EntityRenderer<LoveArrowEntity> {
    private static final Identifier TEXTURE = Identifier.of(CupidoTag.MOD_ID, "textures/entity/love_arrow.png");

    public LoveArrowEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public void render(LoveArrowEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();

        // Rotar la flecha en la dirección del movimiento
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(
                MathHelper.lerp(tickDelta, entity.prevYaw, entity.getYaw()) - 90.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(
                MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch())));

        // Usar tu textura rosa custom
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutout(TEXTURE));

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f positionMatrix = entry.getPositionMatrix();

        // Renderizar la flecha como un sprite con tu textura
        this.vertex(positionMatrix, entry, vertexConsumer, -0.5F, -2, 0, 0.0F, 0.0F, light);
        this.vertex(positionMatrix, entry, vertexConsumer, 0.5F, -2, 0, 1.0F, 0.0F, light);
        this.vertex(positionMatrix, entry, vertexConsumer, 0.5F, 2, 0, 1.0F, 1.0F, light);
        this.vertex(positionMatrix, entry, vertexConsumer, -0.5F, 2, 0, 0.0F, 1.0F, light);

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private void vertex(Matrix4f positionMatrix, MatrixStack.Entry entry, VertexConsumer vertexConsumer,
                        float x, float y, float z, float u, float v, int light) {
        vertexConsumer.vertex(positionMatrix, x, y, z)
                .color(255, 255, 255, 255)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(entry, 0, 1, 0);  // ✅ CORREGIDO - Usa Entry en lugar de Matrix3f
    }

    @Override
    public Identifier getTexture(LoveArrowEntity entity) {
        return TEXTURE;
    }
}