package white.cupidotag.client;

import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import white.cupidotag.CupidoTag;

public class CupidoTagModelLayers {
    public static final EntityModelLayer LOVE_ARROW = new EntityModelLayer(
            Identifier.of(CupidoTag.MOD_ID, "love_arrow"),
            "main"
    );
}