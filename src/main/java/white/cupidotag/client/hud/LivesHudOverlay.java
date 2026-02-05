package white.cupidotag.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import white.cupidotag.game.GameManager;
import white.cupidotag.manager.PlayerDataManager;

public class LivesHudOverlay implements HudRenderCallback {

    private static final Identifier HEART_TEXTURE = Identifier.ofVanilla("textures/gui/icons.png");
    private static final int HEART_SIZE = 9;

    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null) return;
        if (client.options.hudHidden) return;

        // Solo mostrar si el jugador está en el juego
        if (!GameManager.getInstance().isPlayerInGame(client.player.getUuid())) {
            return;
        }

        int lives = PlayerDataManager.getInstance().getLives(client.player.getUuid());
        int maxLives = PlayerDataManager.getInstance().getMaxLives();

        int x = 10;
        int y = drawContext.getScaledWindowHeight() - 50;

        RenderSystem.enableBlend();

        // Renderizar corazones
        for (int i = 0; i < maxLives; i++) {
            int heartX = x + (i * 10);

            if (i < lives) {
                // Corazón lleno
                drawContext.drawTexture(HEART_TEXTURE, heartX, y, 52, 0, HEART_SIZE, HEART_SIZE);
            } else {
                // Corazón vacío
                drawContext.drawTexture(HEART_TEXTURE, heartX, y, 16, 0, HEART_SIZE, HEART_SIZE);
            }
        }

        RenderSystem.disableBlend();
    }
}