package white.cupidotag.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import white.cupidotag.CupidoTag;
import white.cupidotag.client.hud.LivesHudOverlay;
import white.cupidotag.client.renderer.LoveArrowEntityRenderer;

public class CupidoTagClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Registrar renderer
        EntityRendererRegistry.register(CupidoTag.LOVE_ARROW_ENTITY, LoveArrowEntityRenderer::new);

        // Registrar HUD
        HudRenderCallback.EVENT.register(new LivesHudOverlay());
    }
}