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

package rems.carpet.mixins.PetCapture;

import java.util.Optional;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.mob.CreakingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rems.carpet.utils.PetCapture.CapturedPet;
import rems.carpet.utils.PetCapture.PetCapture;

@Mixin(CreakingEntity.class)
public abstract class CreakingEntityMixin {
    @Shadow @Final private static TrackedData<Optional<BlockPos>> HOME_POS;

    // Existing pets may still have a vanilla home saved by an earlier release.
    @Inject(method = "tick", at = @At("HEAD"))
    private void detachLegacyPet(CallbackInfo ci) {
        CreakingEntity mob = (CreakingEntity) (Object) this;
        if (((CapturedPet) mob).rems$getPetOwner() != null && mob.getHomePos() != null
                && PetCapture.world(mob) instanceof ServerWorld world) {
            PetCapture.reserveHeart(mob, world);
            mob.getDataTracker().set(HOME_POS, Optional.empty());
        }
    }
}
