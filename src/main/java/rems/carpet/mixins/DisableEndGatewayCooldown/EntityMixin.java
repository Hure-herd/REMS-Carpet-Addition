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

import org.spongepowered.asm.mixin.Mixin;
//#if MC>=12100
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//$$ import net.minecraft.block.Blocks;
//$$ import net.minecraft.block.EndGatewayBlock;
//$$ import net.minecraft.block.Portal;
//$$ import net.minecraft.entity.Entity;
//$$ import net.minecraft.util.math.BlockPos;
//$$ import net.minecraft.world.dimension.PortalManager;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import rems.carpet.REMSSettings;
//#else
import rems.carpet.utils.compat.DummyClass;
//#endif

//#if MC>=12100
//$$ @Mixin(Entity.class)
//#else
@Mixin(DummyClass.class)
//#endif
public abstract class EntityMixin {
    //#if MC>=12100
    //$$ @Shadow public PortalManager portalManager;
    //$$
    //$$ @WrapOperation(method = "tryUsePortal", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;hasPortalCooldown()Z"))
    //$$ private boolean ignoreGatewayEntryCooldown(Entity entity, Operation<Boolean> original, Portal portal, BlockPos pos) {
    //$$     if (REMSSettings.disableEndGatewayCooldown && portal instanceof EndGatewayBlock) return false;
    //$$     return original.call(entity);
    //$$ }
    //$$
    //$$ @WrapOperation(method = "tickPortalTeleportation", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;resetPortalCooldown()V"))
    //$$ private void skipGatewayExitCooldown(Entity entity, Operation<Void> original) {
    //$$     if (REMSSettings.disableEndGatewayCooldown && portalManager != null
    //$$             && portalManager.portalMatches((Portal) Blocks.END_GATEWAY)) return;
    //$$     original.call(entity);
    //$$ }
    //#endif
}
