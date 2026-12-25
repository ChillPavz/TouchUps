package com.chillpavz.touchups.mixin;

import com.chillpavz.touchups.tweak.MilkSupply;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Milk Cooldown: keeps the milk taken from an animal with the animal. */
@Mixin(AgeableMob.class)
abstract class AgeableMobMixin implements MilkSupply {
    @Unique
    private int touchups$taken;
    @Unique
    private long touchups$fullAt;

    @Override
    public int touchups$milkTaken() {
        return touchups$taken;
    }

    @Override
    public long touchups$milkFullAt() {
        return touchups$fullAt;
    }

    @Override
    public void touchups$setMilk(int taken, long fullAt) {
        touchups$taken = taken;
        touchups$fullAt = fullAt;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void touchups$saveMilk(ValueOutput output, CallbackInfo ci) {
        if (touchups$taken > 0) {
            output.putInt("touchups_milk_taken", touchups$taken);
            output.putLong("touchups_milk_full_at", touchups$fullAt);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void touchups$loadMilk(ValueInput input, CallbackInfo ci) {
        touchups$taken = input.getIntOr("touchups_milk_taken", 0);
        touchups$fullAt = input.getLongOr("touchups_milk_full_at", 0L);
    }
}
