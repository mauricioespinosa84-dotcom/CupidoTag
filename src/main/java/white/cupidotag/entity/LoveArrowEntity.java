package white.cupidotag.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import white.cupidotag.CupidoTag;
import white.cupidotag.game.GameManager;

public class LoveArrowEntity extends PersistentProjectileEntity {

    private static final int PARTICLE_INTERVAL = 1;
    private int tickCounter = 0;

    public LoveArrowEntity(EntityType<? extends LoveArrowEntity> entityType, World world) {
        super(entityType, world);
        this.setDamage(0.0);
    }

    public LoveArrowEntity(World world, LivingEntity owner) {
        super(CupidoTag.LOVE_ARROW_ENTITY, owner, world, ItemStack.EMPTY, null);
        this.setDamage(0.0);
    }

    @Override
    protected ItemStack getDefaultItemStack() {
        return ItemStack.EMPTY;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.getWorld().isClient) {
            tickCounter++;
            if (tickCounter >= PARTICLE_INTERVAL) {
                tickCounter = 0;
                spawnHeartParticles();
            }
        }
    }

    private void spawnHeartParticles() {
        for (int i = 0; i < 3; i++) {
            double offsetX = (this.random.nextDouble() - 0.5) * 0.3;
            double offsetY = (this.random.nextDouble() - 0.5) * 0.3;
            double offsetZ = (this.random.nextDouble() - 0.5) * 0.3;

            this.getWorld().addParticle(
                    ParticleTypes.HEART,
                    this.getX() + offsetX,
                    this.getY() + offsetY,
                    this.getZ() + offsetZ,
                    0, 0.05, 0
            );
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        Entity entity = entityHitResult.getEntity();

        if (entity instanceof ServerPlayerEntity victim) {
            Entity owner = this.getOwner();

            if (owner instanceof ServerPlayerEntity attacker) {
                if (attacker.getUuid().equals(victim.getUuid())) {
                    return;
                }

                GameManager.getInstance().onPlayerHit(attacker, victim);

                victim.playSound(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
            }
        }

        this.discard();
    }

    @Override
    public boolean hasNoGravity() {
        return false;
    }

    @Override
    protected float getDragInWater() {
        return 0.6f;
    }
}