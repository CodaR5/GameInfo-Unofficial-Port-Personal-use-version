package com.codar5.gameinfo.mixin;

import com.codar5.gameinfo.Gameinfo;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Redirect(
            method = "actuallyHurt",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V")
    )
    private void gameinfo$afterDamageApplied(LivingEntity entity, float newHealth) {
        float previousHealth = entity.getHealth();
        entity.setHealth(newHealth);
        if (!entity.level.isClientSide) {
            float damage = previousHealth - newHealth;
            if (damage > 0.0f) {
                Gameinfo.handleDamageApplied(entity, damage);
            }
        }
    }
}
