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

import carpet.helpers.HopperCounter;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rems.carpet.utils.HopperCounterWhitelist.CounterAccess;
import rems.carpet.utils.HopperCounterWhitelist.CounterWhitelistState;
import rems.carpet.utils.HopperCounterWhitelist.HopperCounterWhitelist;

import java.util.List;

@Mixin(value = HopperCounter.class, remap = false)
public abstract class HopperCounterMixin implements CounterAccess {
    @Shadow @Final private Object2LongMap<Item> counter;
    @Shadow @Final public DyeColor color;
    @Shadow private long startTick;
    @Shadow private long startMillis;

    @Override public Object2LongMap<Item> rems$getCounts() { return counter; }
    @Override public long rems$getStartTick() { return startTick; }
    @Override public long rems$getStartMillis() { return startMillis; }

    @Inject(method = "format", at = @At("HEAD"), cancellable = true)
    private void filterItems(MinecraftServer server, boolean realtime, boolean brief, CallbackInfoReturnable<List<Text>> cir) {
        if (HopperCounterWhitelist.filters(server, color)) {
            cir.setReturnValue(HopperCounterWhitelist.format(server, (HopperCounter) (Object) this, realtime, brief, false));
        }
    }

    @Inject(method = "add", at = @At("TAIL"))
    private void notifyArrival(MinecraftServer server, ItemStack stack, CallbackInfo ci) {
        HopperCounterWhitelist.onArrival(server, (HopperCounter) (Object) this, stack);
    }

    @Inject(method = "reset", at = @At("TAIL"))
    private void resetArrivals(MinecraftServer server, CallbackInfo ci) {
        CounterWhitelistState.get(server).resetArrivals(color);
    }
}
