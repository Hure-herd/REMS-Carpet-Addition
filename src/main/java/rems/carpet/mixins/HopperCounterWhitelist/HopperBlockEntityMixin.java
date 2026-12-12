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

package rems.carpet.mixins.HopperCounterWhitelist;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import rems.carpet.REMSSettings;
import rems.carpet.utils.HopperCounterWhitelist.HopperCounterWhitelist;
//#if MC<12100
import net.minecraft.block.BlockState;
import net.minecraft.inventory.Inventory;
//#endif

@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {
    @WrapMethod(method = "insert")
    //#if MC>=12100
    //$$ private static boolean locateCounter(World world, BlockPos pos, HopperBlockEntity hopper, Operation<Boolean> original) {
    //$$     if (!REMSSettings.hopperCounterWhitelist || !REMSSettings.hopperCounterWhitelistNotify) return original.call(world, pos, hopper);
    //$$     return HopperCounterWhitelist.withLocation(world, pos, () -> original.call(world, pos, hopper));
    //$$ }
    //#else
    private static boolean locateCounter(World world, BlockPos pos, BlockState state, Inventory inventory, Operation<Boolean> original) {
        if (!REMSSettings.hopperCounterWhitelist || !REMSSettings.hopperCounterWhitelistNotify) return original.call(world, pos, state, inventory);
        return HopperCounterWhitelist.withLocation(world, pos, () -> original.call(world, pos, state, inventory));
    }
    //#endif
}
