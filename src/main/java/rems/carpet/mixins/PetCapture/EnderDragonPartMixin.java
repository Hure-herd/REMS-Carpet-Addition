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

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import rems.carpet.utils.PetCapture.CapturedPet;

@Mixin(EnderDragonPart.class)
public abstract class EnderDragonPartMixin extends Entity {
    @Shadow @Final public EnderDragonEntity owner;

    protected EnderDragonPartMixin(EntityType<?> type, World world) { super(type, world); }

    //#if MC>=260102
    //$$ @Override
    //$$ public ActionResult interact(PlayerEntity player, Hand hand, Vec3d hitPos) {
    //$$     return ((CapturedPet) owner).rems$getPetOwner() != null ? owner.interact(player, hand, hitPos) : super.interact(player, hand, hitPos);
    //$$ }
    //#else
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        return ((CapturedPet) owner).rems$getPetOwner() != null ? owner.interact(player, hand) : super.interact(player, hand);
    }

    @Override
    public ActionResult interactAt(PlayerEntity player, Vec3d hitPos, Hand hand) {
        return ((CapturedPet) owner).rems$getPetOwner() != null ? owner.interact(player, hand) : super.interactAt(player, hitPos, hand);
    }
    //#endif
}
