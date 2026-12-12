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

package rems.carpet.utils.PetCapture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
//#if MC>=12100
//$$ import net.minecraft.nbt.NbtSizeTracker;
//#endif
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import rems.carpet.REMSSettings;
import rems.carpet.REMSServer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public final class PetCaptureRegistry {
    private static final Map<MinecraftServer, PetCaptureRegistry> REGISTRIES = new WeakHashMap<>();
    private final Map<UUID, Pet> pets = new HashMap<>();
    private final Set<UUID> pendingUnbind = new HashSet<>();
    public final PetRecall recall = new PetRecall();
    private final Path file;
    private boolean available = true;

    // Version 1 entries lack both an egg snapshot and a last known location.
    public record Pet(UUID owner, String type, UUID token, String snapshot, String dimension, int x, int z) {
        static Pet active(MobEntity mob, UUID owner) {
            var chunk = mob.getChunkPos();
            return new Pet(owner, PetCaptureRegistry.type(mob), null, null,
                    PetCapture.world(mob).getRegistryKey().getValue().toString(), chunk.x, chunk.z);
        }

        public boolean isEgg() {
            return token != null;
        }

        boolean acceptsEgg(int version, UUID eggToken) {
            if (dimension != null) return false;
            if (isEgg()) return version == 2 && token.equals(eggToken);
            return version == 1;
        }

        NbtCompound readEgg() throws IOException {
            try (var bytes = new ByteArrayInputStream(Base64.getDecoder().decode(snapshot))) {
                //#if MC>=12100
                //$$ return NbtIo.readCompressed(bytes, NbtSizeTracker.ofUnlimitedBytes());
                //#else
                return NbtIo.readCompressed(bytes);
                //#endif
            }
        }
    }

    private PetCaptureRegistry(Path file) {
        this.file = file;
        if (!Files.exists(file)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            int version = root.get("version").getAsInt();
            if (version != 1 && version != 2) throw new IOException("Unsupported pet registry version");
            if (root.has("pendingUnbind")) {
                for (var entry : root.getAsJsonArray("pendingUnbind")) pendingUnbind.add(UUID.fromString(entry.getAsString()));
            }
            for (var entry : root.getAsJsonObject("pets").entrySet()) {
                UUID id = UUID.fromString(entry.getKey());
                JsonObject data = entry.getValue().getAsJsonObject();
                UUID owner = UUID.fromString(data.get("owner").getAsString());
                String type = data.get("type").getAsString();
                if (Identifier.tryParse(type) == null) throw new IOException("Invalid pet type: " + type);
                UUID token = data.has("token") ? UUID.fromString(data.get("token").getAsString()) : null;
                String snapshot = token == null ? null : data.get("snapshot").getAsString();
                String dimension = data.has("dimension") ? data.get("dimension").getAsString() : null;
                int x = dimension == null ? 0 : data.get("x").getAsInt();
                int z = dimension == null ? 0 : data.get("z").getAsInt();
                pets.put(id, new Pet(owner, type, token, snapshot, dimension, x, z));
            }
        } catch (IOException | RuntimeException invalid) {
            available = false;
            REMSServer.LOGGER.error("Cannot load pet capture registry {}; capture and transfer are blocked", file, invalid);
        }
    }

    public static void initialize() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof MobEntity mob) observe(mob);
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (!(entity instanceof MobEntity mob)) return;
            UUID owner = ((CapturedPet) mob).rems$getPetOwner();
            if (owner == null) return;
            PetCaptureRegistry registry = get(world.getServer());
            Pet pet = registry.owned(mob.getUuid(), owner);
            // Capturing/reclaiming also discards an entity, after its egg is registered.
            if (pet == null || pet.isEgg()) return;
            var reason = mob.getRemovalReason();
            if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
                registry.remove(mob.getUuid(), owner);
            } else if (reason == Entity.RemovalReason.UNLOADED_TO_CHUNK
                    || reason == Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
                registry.record(mob.getUuid(), Pet.active(mob, owner));
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            PetCaptureRegistry registry = REGISTRIES.get(server);
            if (registry != null) registry.recall.tick(server, registry);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            PetCaptureRegistry registry = REGISTRIES.get(server);
            if (registry != null) registry.saveLocations(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(PetCaptureRegistry::clear);
    }

    public static PetCaptureRegistry get(MinecraftServer server) {
        return REGISTRIES.computeIfAbsent(server, current -> new PetCaptureRegistry(
                current.getSavePath(WorldSavePath.ROOT).resolve("data/rems_pet_capture.json")));
    }

    public static void clear(MinecraftServer server) {
        REGISTRIES.remove(server);
    }

    public long count(UUID owner, String type) {
        return pets.values().stream().filter(pet -> pet.owner().equals(owner) && pet.type().equals(type)).count();
    }

    public List<UUID> ids(UUID owner) {
        return pets.entrySet().stream().filter(e -> e.getValue().owner().equals(owner))
                .map(Map.Entry::getKey).sorted().toList();
    }

    public Pet owned(UUID id, UUID owner) {
        Pet pet = pets.get(id);
        return pet != null && pet.owner().equals(owner) ? pet : null;
    }

    public boolean totalFull(UUID owner) {
        int limit = REMSSettings.petCaptureTotalLimit;
        return limit > 0 && pets.values().stream().filter(pet -> pet.owner().equals(owner)).limit(limit).count() == limit;
    }

    public boolean canAcquire(UUID id, UUID owner, String type) {
        if (!available) return false;
        Pet existing = owned(id, owner);
        if (existing != null) return existing.type().equals(type);
        return !totalFull(owner) && (REMSSettings.petCaptureLimit == 0 || count(owner, type) < REMSSettings.petCaptureLimit);
    }

    public boolean activate(MobEntity mob, UUID owner) {
        return canAcquire(mob.getUuid(), owner, type(mob)) && record(mob.getUuid(), Pet.active(mob, owner));
    }

    boolean storeEgg(MobEntity mob, UUID owner, NbtCompound payload) {
        if (!canAcquire(mob.getUuid(), owner, type(mob))) return false;
        try (var bytes = new ByteArrayOutputStream()) {
            NbtIo.writeCompressed(payload, bytes);
            String snapshot = Base64.getEncoder().encodeToString(bytes.toByteArray());
            return record(mob.getUuid(), new Pet(owner, type(mob), UUID.fromString(PetCapture.string(payload, "token")),
                    snapshot, null, 0, 0));
        } catch (IOException | RuntimeException failure) {
            REMSServer.LOGGER.error("Cannot save pet egg {}", mob.getUuid(), failure);
            return false;
        }
    }

    boolean record(UUID id, Pet pet) {
        if (!available) return false;
        Pet previous = pets.get(id);
        if (java.util.Objects.equals(pet, previous)) return true;
        if (pet == null) pets.remove(id);
        else pets.put(id, pet);
        if (save()) return true;
        if (previous == null) pets.remove(id);
        else pets.put(id, previous);
        return false;
    }

    public boolean remove(UUID id, UUID owner) {
        return owned(id, owner) != null && record(id, null);
    }

    public boolean unbind(UUID id, UUID owner, MobEntity loaded) {
        Pet pet = owned(id, owner);
        if (pet == null || !available) return false;
        if (loaded != null && (!id.equals(loaded.getUuid()) || !owner.equals(((CapturedPet) loaded).rems$getPetOwner()))) return false;
        boolean defer = loaded == null && !pet.isEgg();
        if (defer) pendingUnbind.add(id);
        if (remove(id, owner)) {
            if (loaded != null) PetCapture.unbind(loaded);
            return true;
        }
        if (defer) pendingUnbind.remove(id);
        return false;
    }

    public boolean contains(UUID id) {
        return pets.containsKey(id);
    }

    public boolean isAvailable() {
        return available;
    }

    private void saveLocations(MinecraftServer server) {
        if (!available) return;
        boolean changed = false;
        for (var entry : pets.entrySet()) {
            Pet pet = entry.getValue();
            if (pet.isEgg()) continue;
            MobEntity mob = PetRecall.find(server, entry.getKey(), pet.owner());
            if (mob == null) continue;
            Pet current = Pet.active(mob, pet.owner());
            if (!current.equals(pet)) {
                entry.setValue(current);
                changed = true;
            }
        }
        if (changed) save();
    }

    public static String type(MobEntity mob) {
        return Registries.ENTITY_TYPE.getId(mob.getType()).toString();
    }

    public static void observe(MobEntity mob) {
        UUID owner = ((CapturedPet) mob).rems$getPetOwner();
        if (owner == null || !mob.isAlive() || !(PetCapture.world(mob) instanceof ServerWorld world)) return;
        PetCaptureRegistry registry = get(world.getServer());
        if (!registry.available) return;
        UUID id = mob.getUuid();
        if (registry.pendingUnbind.remove(id)) {
            PetCapture.unbind(mob);
            if (!registry.save()) registry.pendingUnbind.add(id);
            return;
        }
        registry.record(id, Pet.active(mob, owner));
    }

    public static void onDeath(MobEntity mob) {
        UUID owner = ((CapturedPet) mob).rems$getPetOwner();
        if (owner != null && PetCapture.world(mob) instanceof ServerWorld world) {
            get(world.getServer()).remove(mob.getUuid(), owner);
        }
    }

    private boolean save() {
        JsonObject root = new JsonObject();
        root.addProperty("version", 2);
        JsonArray unbound = new JsonArray();
        pendingUnbind.forEach(id -> unbound.add(id.toString()));
        root.add("pendingUnbind", unbound);
        JsonObject records = new JsonObject();
        pets.forEach((id, pet) -> {
            JsonObject data = new JsonObject();
            data.addProperty("owner", pet.owner().toString());
            data.addProperty("type", pet.type());
            if (pet.isEgg()) {
                data.addProperty("token", pet.token().toString());
                data.addProperty("snapshot", pet.snapshot());
            } else if (pet.dimension() != null) {
                data.addProperty("dimension", pet.dimension());
                data.addProperty("x", pet.x());
                data.addProperty("z", pet.z());
            }
            records.add(id.toString(), data);
        });
        root.add("pets", records);
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(temporary, root.toString(), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException | RuntimeException failure) {
            REMSServer.LOGGER.error("Cannot save pet capture registry {}", file, failure);
            return false;
        }
    }
}
