package white.cupidotag.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import white.cupidotag.entity.LoveArrowEntity;
import white.cupidotag.game.GameManager;

@Mixin(BowItem.class)
public class BowItemMixin {

    @Inject(
            method = "onStoppedUsing",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onBowRelease(
            ItemStack stack,
            World world,
            LivingEntity user,
            int remainingUseTicks,
            CallbackInfo ci
    ) {
        // Solo en servidor
        if (world.isClient) {
            return;
        }

        // Solo para jugadores
        if (!(user instanceof ServerPlayerEntity player)) {
            return;
        }

        // Solo si está en el juego
        if (!GameManager.getInstance().isPlayerInGame(player.getUuid())) {
            return;
        }

        // No puede disparar durante invulnerabilidad
        if (GameManager.getInstance().isPlayerInvulnerable(player.getUuid())) {
            ci.cancel();
            return;
        }

        // Cancelar el comportamiento vanilla
        ci.cancel();

        // Calcular el tiempo de carga
        int maxUseTicks = stack.getMaxUseTime(user) - remainingUseTicks;
        float pullProgress = BowItem.getPullProgress(maxUseTicks);

        // Si no se cargó suficiente, no disparar
        if (pullProgress < 0.1f) {
            return;
        }

        // Crear y disparar flecha custom
        LoveArrowEntity arrow = new LoveArrowEntity(world, player);
        arrow.setVelocity(
                player,
                player.getPitch(),
                player.getYaw(),
                0.0f,
                pullProgress * 3.0f,
                1.0f
        );

        // Spawnear la flecha
        world.spawnEntity(arrow);

        // Reproducir sonido de disparo
        world.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENTITY_ARROW_SHOOT,
                SoundCategory.PLAYERS,
                1.0f,
                1.0f / (world.getRandom().nextFloat() * 0.4f + 1.2f) + pullProgress * 0.5f
        );
    }
}
