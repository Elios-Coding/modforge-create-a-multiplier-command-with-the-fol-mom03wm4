package com.modforge.createamultipliercommandwiththefol.mixin;

import com.modforge.createamultipliercommandwiththefol.CreateAMultiplierCommandWithTheFolMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public class CreateAMultiplierCommandWithTheFolModMixin {
    @Unique
    private boolean modforge$multiplied = false;

    @Inject(method = "onPlayerCollision", at = @At("HEAD"), require = 0)
    private void modforge_multiplyOnPickup(PlayerEntity player, CallbackInfo ci) {
        try {
            if (this.modforge$multiplied) return;
            ItemEntity self = (ItemEntity) (Object) this;
            if (player.getEntityWorld().isClient()) return;
            ItemStack stack = self.getStack();
            if (stack.isEmpty()) return;

            Entity source = self.getOwner();
            boolean fromMob = source instanceof LivingEntity && !(source instanceof PlayerEntity);
            int multiplier = fromMob
                ? (CreateAMultiplierCommandWithTheFolMod.MOB_DROP_ENABLED ? CreateAMultiplierCommandWithTheFolMod.MOB_DROP_MULTIPLIER : 1)
                : (CreateAMultiplierCommandWithTheFolMod.BLOCK_DROP_ENABLED ? CreateAMultiplierCommandWithTheFolMod.BLOCK_DROP_MULTIPLIER : 1);
            if (multiplier <= 1) return;

            int newCount = Math.min(stack.getCount() * multiplier, stack.getMaxCount() * multiplier);
            stack.setCount(newCount);
            this.modforge$multiplied = true;
        } catch (Throwable ignored) {
        }
    }
}
