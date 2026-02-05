package white.cupidotag.mixin;

import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(PersistentProjectileEntity.class)
public abstract class PersistentProjectileEntityMixin {

    /**
     * Swap vanilla crit particles for hearts on any PersistentProjectileEntity (covers arrows and our LoveArrow).
     */
    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"
            )
    )
    private void cupidotag$useHeartCritParticles(World world, ParticleEffect particle, double x, double y, double z, double vx, double vy, double vz) {
        if (particle == ParticleTypes.CRIT) {
            world.addParticle(ParticleTypes.HEART, x, y, z, vx, vy, vz);
        } else {
            world.addParticle(particle, x, y, z, vx, vy, vz);
        }
    }

    /**
     * Add a light heart trail even on non-critical shots so the effect is visible outside the game mode.
     */
    @Inject(method = "tick", at = @At("TAIL"))
    private void cupidotag$trailHearts(CallbackInfo ci) {
        PersistentProjectileEntity self = (PersistentProjectileEntity) (Object) this;
        World world = self.getWorld();

        if (!world.isClient) {
            return;
        }

        // Reduce density slightly to avoid excessive particles.
        if ((world.getTime() & 1) == 1) {
            return;
        }

        for (int i = 0; i < 2; i++) {
            double offsetX = (world.random.nextDouble() - 0.5) * 0.2;
            double offsetY = (world.random.nextDouble() - 0.5) * 0.2;
            double offsetZ = (world.random.nextDouble() - 0.5) * 0.2;

            world.addParticle(
                    ParticleTypes.HEART,
                    self.getX() + offsetX,
                    self.getY() + offsetY,
                    self.getZ() + offsetZ,
                    0, 0.03, 0
            );
        }
    }
}
