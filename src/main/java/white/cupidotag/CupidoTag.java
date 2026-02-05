package white.cupidotag;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import white.cupidotag.command.CupidoCommand;
import white.cupidotag.entity.LoveArrowEntity;
import white.cupidotag.game.GameManager;

public class CupidoTag implements ModInitializer {

    public static final String MOD_ID = "cupidotag";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final EntityType<LoveArrowEntity> LOVE_ARROW_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "love_arrow"),
            FabricEntityTypeBuilder.<LoveArrowEntity>create(SpawnGroup.MISC, LoveArrowEntity::new)
                    .dimensions(EntityDimensions.fixed(0.5f, 0.5f))
                    .trackRangeBlocks(4)
                    .trackedUpdateRate(20)
                    .build()
    );

    @Override
    public void onInitialize() {
        CupidoCommand.register();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            GameManager.getInstance().tick(server);
        });
    }
}