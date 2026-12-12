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

import java.util.UUID;
import net.minecraft.block.entity.CreakingHeartBlockEntity;
import net.minecraft.entity.mob.CreakingEntity;
import net.minecraft.server.world.ServerWorld;
//#if MC>=12108
//$$ import net.minecraft.storage.ReadView;
//$$ import net.minecraft.storage.WriteView;
//#else
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
//#endif
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rems.carpet.utils.PetCapture.CapturedHeart;
import rems.carpet.utils.PetCapture.PetCapture;
import rems.carpet.utils.PetCapture.PetCaptureRegistry;

@Mixin(CreakingHeartBlockEntity.class)
public abstract class CreakingHeartBlockEntityMixin implements CapturedHeart {
    @Unique private UUID rems$captured;
    @Unique private static final String REMS_CAPTURED = "rems:captured_creaking";

    @Shadow private void clearCreakingPuppet() { throw new AssertionError(); }

    @Override
    public void rems$reserve(UUID pet) {
        clearCreakingPuppet();
        rems$captured = pet;
    }

    @Inject(method = "spawnCreakingPuppet", at = @At("HEAD"), cancellable = true)
    private static void checkCaptured(ServerWorld world, CreakingHeartBlockEntity heart,
                                      CallbackInfoReturnable<CreakingEntity> cir) {
        CreakingHeartBlockEntityMixin self = (CreakingHeartBlockEntityMixin) (Object) heart;
        if (self.rems$captured == null) return;
        var registry = PetCaptureRegistry.get(world.getServer());
        if (!registry.isAvailable() || registry.contains(self.rems$captured)) {
            cir.setReturnValue(null);
        } else {
            self.rems$captured = null;
            heart.markDirty();
        }
    }

    //#if MC>=12108
    //$$ @Inject(method = "readData", at = @At("TAIL"))
    //$$ private void readPet(ReadView data, CallbackInfo ci) {
    //$$     rems$captured = PetCapture.uuid(data.getString(REMS_CAPTURED, ""));
    //$$ }
    //$$
    //$$ @Inject(method = "writeData", at = @At("TAIL"))
    //$$ private void writePet(WriteView data, CallbackInfo ci) {
    //#else
    @Inject(method = "readNbt", at = @At("TAIL"))
    private void readPet(NbtCompound data, RegistryWrapper.WrapperLookup registries, CallbackInfo ci) {
        rems$captured = PetCapture.uuid(data.getString(REMS_CAPTURED));
    }

    @Inject(method = "writeNbt", at = @At("TAIL"))
    private void writePet(NbtCompound data, RegistryWrapper.WrapperLookup registries, CallbackInfo ci) {
    //#endif
        if (rems$captured != null) data.putString(REMS_CAPTURED, rems$captured.toString());
    }
}
