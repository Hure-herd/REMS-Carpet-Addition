/*
 * This file is part of the REMS-Carpet-Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 Hureherd and contributors
 *
 * REMS-Carpet-Addition is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * REMS-Carpet-Addition is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with REMS-Carpet-Addition. If not, see <https://www.gnu.org/licenses/>.
 */

package rems.carpet.mixins.DisableEndGatewayCooldown;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rems.carpet.REMSSettings;
//#if MC<12100
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
//#endif

@Mixin(EndGatewayBlockEntity.class)
public abstract class EndGatewayBlockEntityMixin {
    @Shadow private int teleportCooldown;

    @Inject(method = "needsCooldownBeforeTeleporting", at = @At("HEAD"), cancellable = true)
    private void ignoreGatewayCooldown(CallbackInfoReturnable<Boolean> cir) {
        if (REMSSettings.disableEndGatewayCooldown) cir.setReturnValue(false);
    }

    @Inject(method = "startTeleportCooldown", at = @At("HEAD"), cancellable = true)
    private static void disableEndGatewayCooldown(
            World world,
            BlockPos pos,
            BlockState state,
            EndGatewayBlockEntity blockEntity,
            CallbackInfo ci
    ) {
        if (REMSSettings.disableEndGatewayCooldown) {
            // Older gateways set a temporary 100-tick cooldown before teleporting.
            // Cancelling the final 40-tick reset alone leaves that value behind.
            ((EndGatewayBlockEntityMixin) (Object) blockEntity).teleportCooldown = 0;
            ci.cancel();
        }
    }

    //#if MC<12100
    @WrapOperation(method = "canTeleport", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;hasPortalCooldown()Z"))
    private static boolean ignoreEntityCooldown(Entity entity, Operation<Boolean> original) {
        return !REMSSettings.disableEndGatewayCooldown && original.call(entity);
    }

    @WrapOperation(method = "tryTeleportingEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;resetPortalCooldown()V"))
    private static void skipEntityCooldown(Entity entity, Operation<Void> original) {
        if (!REMSSettings.disableEndGatewayCooldown) original.call(entity);
    }
    //#endif
}
