package advancedcrosshair.mixin;

import advancedcrosshair.http.StatusHttpServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class InGameHudMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "tick", at = @At("HEAD"))
    private void updateCrosshairState(CallbackInfo ci) {

        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            return;
        }

        boolean isCriticalHitReady = isReadyForCriticalHit();
        boolean isAttackReady = !isCriticalHitReady && isLookingAtLivingEntityWithReadyAttack();
        boolean cooldownZero = minecraft.player.getAttackStrengthScale(0.0F) >= 1.0F;

        StatusHttpServer.updateState(
            isCriticalHitReady,
            isAttackReady,
            cooldownZero
        );
    }

    private boolean isReadyForCriticalHit() {

        if (minecraft.player == null || minecraft.level == null) {
            return false;
        }

        Vec3 velocity = minecraft.player.getDeltaMovement();

        boolean isFalling =
            velocity.y < 0.0D &&
            !minecraft.player.onGround() &&
            !minecraft.player.onClimbable() &&
            !minecraft.player.isInWater();

        if (!isFalling) return false;

        if (minecraft.player.hasEffect(MobEffects.BLINDNESS)) return false;
        if (minecraft.player.isSprinting()) return false;
        if (minecraft.player.isInLava()) return false;

        return isLookingAtValidTarget();
    }

    private boolean isLookingAtValidTarget() {

        if (!(minecraft.hitResult instanceof EntityHitResult hitResult)) {
            return false;
        }

        Entity entity = hitResult.getEntity();

        if (entity instanceof LivingEntity living) {
            return living.isAlive();
        }

        return false;
    }

    private boolean isLookingAtLivingEntityWithReadyAttack() {
        return isLookingAtValidTarget();
    }
}