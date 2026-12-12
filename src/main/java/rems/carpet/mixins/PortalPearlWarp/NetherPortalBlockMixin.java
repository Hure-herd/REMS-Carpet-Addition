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

package rems.carpet.mixins.PortalPearlWarp;

import org.spongepowered.asm.mixin.Mixin;
//#if MC>=12100
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//$$ import net.minecraft.block.NetherPortalBlock;
//$$ import net.minecraft.entity.Entity;
//$$ import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import rems.carpet.REMSSettings;
//$$ import rems.carpet.utils.PortalPearlWarpUtil;
//#else
import rems.carpet.utils.compat.DummyClass;
//#endif

//#if MC>=12100
//$$ @Mixin(NetherPortalBlock.class)
//#else
@Mixin(DummyClass.class)
//#endif
public abstract class NetherPortalBlockMixin {
    //#if MC>=12100
    //$$ @WrapOperation(
    //$$         method = "onEntityCollision",
    //$$         at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;canUsePortals(Z)Z")
    //$$ )
    //$$ private boolean keepWarpPearlInSourceWorld(Entity entity, boolean allowVehicles, Operation<Boolean> original) {
    //$$     // Newer projectile ticks process portals before onCollision. Keep the pearl
    //$$     // here until it hits the frame; EnderPearlEntity.canTeleportEntityTo checks
    //$$     // the owner, not the pearl, and cannot prevent this portal transition.
    //$$     if (REMSSettings.PortalPearlWarp && entity instanceof EnderPearlEntity
    //$$             && PortalPearlWarpUtil.isInRange(entity.getX(), entity.getZ())) {
    //$$         return false;
    //$$     }
    //$$     return original.call(entity, allowVehicles);
    //$$ }
    //#endif
}
