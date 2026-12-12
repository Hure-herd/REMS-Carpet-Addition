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

package rems.carpet.utils.HopperCounterWhitelist;

import carpet.helpers.HopperCounter;
import carpet.utils.Messenger;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import rems.carpet.REMSSettings;
import rems.carpet.utils.ComponentTranslate;
//#if MC<12100
import carpet.helpers.TickSpeed;
//#endif

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

public final class HopperCounterWhitelist {
    private record Location(ServerWorld world, BlockPos pos) {}
    private static final ThreadLocal<Location> LOCATION = new ThreadLocal<>();
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private HopperCounterWhitelist() {}

    public static boolean withLocation(World world, BlockPos pos, Supplier<Boolean> action) {
        Location previous = LOCATION.get();
        if (world instanceof ServerWorld serverWorld) LOCATION.set(new Location(serverWorld, pos.toImmutable()));
        try {
            return action.get();
        } finally {
            if (previous == null) LOCATION.remove();
            else LOCATION.set(previous);
        }
    }

    public static boolean filters(MinecraftServer server, DyeColor color) {
        return REMSSettings.hopperCounterWhitelist && !CounterWhitelistState.get(server).items(color).isEmpty();
    }

    public static String colorName(DyeColor color) {
        return ComponentTranslate.tr("counterWhitelist.color." + color.getName()).getString();
    }

    // Only the display is filtered. Carpet retains and counts every item normally.
    public static List<Text> format(MinecraftServer server, HopperCounter counter, boolean realtime, boolean brief, boolean hidden) {
        return format(counter, CounterWhitelistState.get(server).items(counter.color),
                server.getOverworld().getTime(), System.currentTimeMillis(), realtime, brief, hidden);
    }

    static List<Text> format(HopperCounter counter, Set<Item> allowed, long gameTime, long millis,
                             boolean realtime, boolean brief, boolean hidden) {
        CounterAccess access = (CounterAccess) counter;
        List<Object2LongMap.Entry<Item>> entries = access.rems$getCounts().object2LongEntrySet().stream()
                .filter(entry -> hidden != allowed.contains(entry.getKey()))
                .sorted(Comparator.comparingLong((Object2LongMap.Entry<Item> entry) -> entry.getLongValue()).reversed())
                .toList();
        long ticks = access.rems$getStartTick() < 0 ? 0 : Math.max(1, realtime
                ? (millis - access.rems$getStartMillis()) / 50
                : gameTime - access.rems$getStartTick());
        long total = entries.stream().mapToLong(Object2LongMap.Entry::getLongValue).sum();
        double rate = ticks > 0 ? total * 72000.0 / ticks : 0;
        String duration = String.format(Locale.ROOT, "%.2f", ticks / 1200.0);
        String rateText = String.format(Locale.ROOT, "%.1f", rate);
        List<Text> result = new ArrayList<>();
        MutableText header = ComponentTranslate.tr("counterWhitelist.summary", colorName(counter.color), total, rateText, duration);
        if (hidden) header.append(ComponentTranslate.tr("counterWhitelist.hidden_label"));
        if (realtime) header.append(ComponentTranslate.tr("counterWhitelist.realtime"));
        result.add(brief ? header : Messenger.c(header, "w  [X]", "^g reset", "!/counter " + counter.color.getName() + " reset"));
        if (brief) return result;
        for (var entry : entries) {
            result.add(Text.literal(" - ").formatted(Formatting.GRAY)
                    .append(Text.translatable(entry.getKey().getTranslationKey()))
                    .append(Text.literal(String.format(Locale.ROOT, ": %d, %.1f /h", entry.getLongValue(),
                            ticks > 0 ? entry.getLongValue() * 72000.0 / ticks : 0))));
        }
        long hiddenTypes = access.rems$getCounts().keySet().stream().filter(item -> !allowed.contains(item)).count();
        if (!hidden && hiddenTypes > 0) {
            result.add(Messenger.c(ComponentTranslate.tr("counterWhitelist.show_hidden", hiddenTypes).formatted(Formatting.AQUA),
                    "!/counter " + counter.color.getName() + " whitelist hidden" + (realtime ? " realtime" : "")));
        }
        return result;
    }

    public static void onArrival(MinecraftServer server, HopperCounter counter, ItemStack stack) {
        if (!REMSSettings.hopperCounterWhitelist || !REMSSettings.hopperCounterWhitelistNotify || stack.getCount() <= 0) return;
        Location location = LOCATION.get();
        if (location == null) return;
        CounterWhitelistState state = CounterWhitelistState.get(server);
        if (!state.items(counter.color).contains(stack.getItem()) || !state.firstArrival(counter.color, stack.getItem())) return;
        boolean freeze = REMSSettings.hopperCounterWhitelistFreeze;
        if (freeze) {
            //#if MC>=12100
            //$$ server.getTickManager().setFrozen(true);
            //#else
            TickSpeed.setFrozenState(true, false);
            //#endif
        }
        CounterAccess access = (CounterAccess) counter;
        long elapsed = Math.max(0, server.getOverworld().getTime() - access.rems$getStartTick());
        BlockPos pos = location.pos();
        MutableText message = ComponentTranslate.tr("counterWhitelist.arrival_prefix", CLOCK.format(LocalTime.now()),
                        location.world().getRegistryKey().getValue().toString(), pos.getX(), pos.getY(), pos.getZ())
                .append(Text.translatable(stack.getItem().getTranslationKey()))
                .append(ComponentTranslate.tr("counterWhitelist.arrival_suffix", colorName(counter.color),
                        String.format(Locale.ROOT, "%.2f", elapsed / 1200.0), elapsed));
        if (freeze) message.append(ComponentTranslate.tr("counterWhitelist.frozen").formatted(Formatting.RED));
        Messenger.print_server_message(server, message);
    }
}
