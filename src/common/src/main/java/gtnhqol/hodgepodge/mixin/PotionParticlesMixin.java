package gtnhqol.hodgepodge.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import gtnhqol.hodgepodge.Hodgepodge;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** No swirls from the player's own potion effects. */
@Mixin(LivingEntity.class)
public abstract class PotionParticlesMixin {

    @WrapWithCondition(method = "tickEffects", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private boolean hodgepodge$ownParticles(Level level, ParticleOptions particle, double x, double y, double z,
            double speedX, double speedY, double speedZ) {
        return !(Hodgepodge.settings.hidePotionParticlesFromSelf && (Object) this instanceof LocalPlayer);
    }
}
