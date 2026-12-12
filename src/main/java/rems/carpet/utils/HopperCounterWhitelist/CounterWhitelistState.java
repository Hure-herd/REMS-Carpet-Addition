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

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import rems.carpet.REMSServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class CounterWhitelistState {
    private static final Map<MinecraftServer, CounterWhitelistState> STATES = new WeakHashMap<>();
    private final Map<DyeColor, Set<Item>> lists = new EnumMap<>(DyeColor.class);
    private final Map<DyeColor, Set<Item>> notified = new EnumMap<>(DyeColor.class);
    private final Path file;
    private boolean available = true;

    CounterWhitelistState(Path file) {
        this.file = file;
        if (!Files.exists(file)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            for (DyeColor color : DyeColor.values()) {
                if (!root.has(color.getName())) continue;
                Set<Item> items = new LinkedHashSet<>();
                for (var element : root.getAsJsonArray(color.getName())) {
                    Identifier id = Identifier.tryParse(element.getAsString());
                    if (id == null || !Registries.ITEM.containsId(id)) {
                        throw new IllegalArgumentException("Unknown whitelist item: " + element);
                    }
                    //#if MC>=12102
                    //$$ items.add(Registries.ITEM.getEntry(id).orElseThrow().value());
                    //#else
                    items.add(Registries.ITEM.get(id));
                    //#endif
                }
                lists.put(color, items);
            }
        } catch (IOException | RuntimeException error) {
            lists.clear();
            available = false;
            REMSServer.LOGGER.error("Cannot load counter whitelists from {}", file, error);
        }
    }

    public static CounterWhitelistState get(MinecraftServer server) {
        return STATES.computeIfAbsent(server, current -> new CounterWhitelistState(
                current.getSavePath(WorldSavePath.ROOT).resolve("data/rems_counter_whitelists.json")));
    }

    public static void clear(MinecraftServer server) {
        STATES.remove(server);
    }

    public boolean isAvailable() {
        return available;
    }

    public Set<Item> items(DyeColor color) {
        return Collections.unmodifiableSet(lists.getOrDefault(color, Collections.emptySet()));
    }

    public void replace(DyeColor color, Set<Item> items) throws IOException {
        if (!available) throw new IOException("Counter whitelist storage could not be loaded");
        Map<DyeColor, Set<Item>> updated = new EnumMap<>(lists);
        updated.put(color, new LinkedHashSet<>(items));
        JsonObject root = new JsonObject();
        for (var entry : updated.entrySet()) {
            JsonArray ids = new JsonArray();
            for (Item item : entry.getValue()) ids.add(Registries.ITEM.getId(item).toString());
            root.add(entry.getKey().getName(), ids);
        }
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "rems_counter_whitelists", ".tmp");
        try {
            Files.writeString(temporary, new GsonBuilder().setPrettyPrinting().create().toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
        lists.clear();
        lists.putAll(updated);
    }

    public boolean firstArrival(DyeColor color, Item item) {
        return notified.computeIfAbsent(color, ignored -> new HashSet<>()).add(item);
    }

    public void resetArrivals(DyeColor color) {
        notified.remove(color);
    }
}
