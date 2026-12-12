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

package rems.carpet.command.HopperCounterWhitelist;

import carpet.CarpetSettings;
import carpet.helpers.HopperCounter;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import rems.carpet.REMSServer;
import rems.carpet.REMSSettings;
import rems.carpet.utils.ComponentTranslate;
import rems.carpet.utils.HopperCounterWhitelist.CounterWhitelistState;
import rems.carpet.utils.HopperCounterWhitelist.HopperCounterWhitelist;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class CounterWhitelistCommand {
    private CounterWhitelistCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        var root = literal("counter").requires(source -> CarpetSettings.hopperCounters);
        root.then(whitelist(DyeColor.WHITE));
        for (DyeColor color : DyeColor.values()) {
            root.then(literal(color.getName()).then(whitelist(color)));
        }
        dispatcher.register(root);
    }

    private static LiteralArgumentBuilder<ServerCommandSource> whitelist(DyeColor color) {
        var node = literal("whitelist").requires(source -> REMSSettings.hopperCounterWhitelist)
                .executes(context -> list(context.getSource(), color))
                .then(literal("list").executes(context -> list(context.getSource(), color)))
                .then(literal("hidden").executes(context -> display(context.getSource(), color, false))
                        .then(literal("realtime").executes(context -> display(context.getSource(), color, true))))
                .then(literal("clear")
                        .executes(context -> change(context.getSource(), color, "clear", "")));
        for (String action : List.of("add", "remove")) {
            node.then(literal(action)
                    .then(argument("items", StringArgumentType.greedyString())
                            .suggests((context, builder) -> {
                                String remaining = builder.getRemaining();
                                int separator = remaining.lastIndexOf(',');
                                int offset = separator + 1;
                                while (offset < remaining.length() && Character.isWhitespace(remaining.charAt(offset))) offset++;
                                var itemBuilder = builder.createOffset(builder.getStart() + offset);
                                String prefix = itemBuilder.getRemaining().toLowerCase(Locale.ROOT);
                                for (Item item : Registries.ITEM) {
                                    if (item == Items.AIR) continue;
                                    Identifier id = Registries.ITEM.getId(item);
                                    String name = id.toString();
                                    if (name.startsWith(prefix)) itemBuilder.suggest(name);
                                    if (id.getNamespace().equals("minecraft") && id.getPath().startsWith(prefix)) {
                                        itemBuilder.suggest(id.getPath());
                                    }
                                }
                                return itemBuilder.buildFuture();
                            })
                            .executes(context -> change(context.getSource(), color, action,
                                    StringArgumentType.getString(context, "items")))));
        }
        return node;
    }

    private static int list(ServerCommandSource source, DyeColor color) {
        CounterWhitelistState state = CounterWhitelistState.get(source.getServer());
        if (!state.isAvailable()) {
            source.sendError(ComponentTranslate.tr("counterWhitelist.storage_error"));
            return 0;
        }
        var message = ComponentTranslate.tr("counterWhitelist.list", HopperCounterWhitelist.colorName(color));
        boolean first = true;
        for (Item item : state.items(color)) {
            if (!first) message.append(Text.literal(", "));
            first = false;
            message.append(Text.translatable(item.getTranslationKey()));
            message.append(Text.literal(" (" + Registries.ITEM.getId(item) + ")"));
        }
        if (first) message.append(ComponentTranslate.tr("counterWhitelist.empty"));
        source.sendFeedback(() -> message, false);
        return 1;
    }

    private static int display(ServerCommandSource source, DyeColor color, boolean realtime) {
        HopperCounter counter = HopperCounter.getCounter(color);
        for (Text line : HopperCounterWhitelist.format(source.getServer(), counter, realtime, false, true)) {
            source.sendFeedback(() -> line, false);
        }
        return 1;
    }

    private static int change(ServerCommandSource source, DyeColor color, String action, String input) throws CommandSyntaxException {
        // Parse every item before changing anything, so a typo cannot partially edit a whitelist.
        Set<Item> parsed = action.equals("clear") ? Set.of() : parseItems(input);
        CounterWhitelistState state = CounterWhitelistState.get(source.getServer());
        Set<Item> updated = new LinkedHashSet<>(state.items(color));
        switch (action) {
            case "add" -> updated.addAll(parsed);
            case "remove" -> updated.removeAll(parsed);
            case "clear" -> updated.clear();
            default -> throw new IllegalArgumentException(action);
        }
        try {
            state.replace(color, updated);
        } catch (IOException error) {
            REMSServer.LOGGER.error("Cannot save counter whitelist", error);
            source.sendError(ComponentTranslate.tr("counterWhitelist.storage_error"));
            return 0;
        }
        return list(source, color);
    }

    public static Set<Item> parseItems(String input) throws CommandSyntaxException {
        Set<Item> items = new LinkedHashSet<>();
        for (String part : input.split(",", -1)) {
            String name = part.trim().toLowerCase(Locale.ROOT);
            Identifier id = Identifier.tryParse(name);
            if (id == null || !Registries.ITEM.containsId(id)) {
                throw new SimpleCommandExceptionType(ComponentTranslate.tr("counterWhitelist.unknown_item", part.trim())).create();
            }
            //#if MC>=12102
            //$$ Item item = Registries.ITEM.getEntry(id).orElseThrow().value();
            //#else
            Item item = Registries.ITEM.get(id);
            //#endif
            if (item == Items.AIR) {
                throw new SimpleCommandExceptionType(ComponentTranslate.tr("counterWhitelist.unknown_item", part.trim())).create();
            }
            items.add(item);
        }
        return items;
    }
}
