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

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;
import rems.carpet.REMSServer;
import rems.carpet.REMSSettings;
import rems.carpet.utils.ChunkLoader.ChunkLoaderState;
import rems.carpet.utils.ComponentTranslate;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PetRecall {
    private record Request(UUID owner, int expires, boolean automatic) {}
    private final Map<UUID, Request> pending = new HashMap<>();

    public static MobEntity find(MinecraftServer server, UUID id, UUID owner) {
        for (ServerWorld world : server.getWorlds()) {
            if (world.getEntity(id) instanceof MobEntity mob && mob.isAlive()
                    && owner.equals(((CapturedPet) mob).rems$getPetOwner())) return mob;
        }
        return null;
    }

    // Moving an entity between worlds inside its AI tick can invalidate the entity iteration.
    void follow(MobEntity mob, ServerPlayerEntity owner) {
        pending.putIfAbsent(mob.getUuid(), new Request(owner.getUuid(), 0, true));
    }

    public boolean request(MinecraftServer server, ServerPlayerEntity owner, UUID id, PetCaptureRegistry.Pet pet) {
        MobEntity mob = find(server, id, owner.getUuid());
        if (mob != null) return result(owner, PetCapture.teleportNearOwner(mob, owner));
        if (pet.isEgg() || pet.dimension() == null) return summon(owner, id, pet);
        for (ServerWorld world : server.getWorlds()) {
            if (!world.getRegistryKey().getValue().toString().equals(pet.dimension())) continue;
            if (pending.values().stream().anyMatch(r -> !r.automatic() && r.owner().equals(owner.getUuid()))) {
                owner.sendMessage(ComponentTranslate.error("petCapture.busy"));
                return false;
            }
            var pos = new ChunkPos(pet.x(), pet.z());
            //#if MC<12105
            world.getChunkManager().addTicket(ChunkLoaderState.PET_RECALL, pos, 2, pos);
            //#else
            //$$ world.getChunkManager().addTicket(ChunkLoaderState.PET_RECALL, pos, 2);
            //#endif
            pending.put(id, new Request(owner.getUuid(), server.getTicks() + 100, false));
            owner.sendMessage(ComponentTranslate.tr("petCapture.searching"));
            return true;
        }
        owner.sendMessage(ComponentTranslate.error("petCapture.missing"));
        return false;
    }

    private boolean summon(ServerPlayerEntity owner, UUID id, PetCaptureRegistry.Pet pet) {
        var inventory = owner.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (!PetCapture.isEgg(stack)) continue;
            var payload = PetCapture.compound(PetCapture.data(stack), PetCapture.PAYLOAD);
            if (!id.toString().equals(PetCapture.string(payload, "uuid"))) continue;
            if (pet.isEgg() && !pet.token().equals(PetCapture.uuid(PetCapture.string(payload, "token")))) continue;
            return result(owner, PetCapture.release(stack, owner, null));
        }
        if (!pet.isEgg()) {
            owner.sendMessage(ComponentTranslate.error("petCapture.missing"));
            return false;
        }
        try {
            var payload = pet.readEgg();
            if (!id.toString().equals(PetCapture.string(payload, "uuid"))) throw new IOException("Pet ID mismatch");
            return result(owner, PetCapture.releasePayload(payload, owner, null));
        } catch (IOException | IllegalArgumentException failure) {
            REMSServer.LOGGER.error("Cannot restore pet {}", id, failure);
            owner.sendMessage(ComponentTranslate.error("petCapture.storage_failed"));
            return false;
        }
    }

    void tick(MinecraftServer server, PetCaptureRegistry registry) {
        if (pending.isEmpty()) return;
        var iterator = pending.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            UUID id = entry.getKey();
            Request request = entry.getValue();
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(request.owner());
            var pet = registry.owned(id, request.owner());
            if (!REMSSettings.petCapture || owner == null || !owner.isAlive() || pet == null || pet.isEgg()) {
                iterator.remove();
                continue;
            }
            MobEntity mob = find(server, id, owner.getUuid());
            if (request.automatic()) {
                if (mob != null && !((CapturedPet) mob).rems$isPetSitting()
                        && PetCapture.world(mob) != PetCapture.world(owner)) PetCapture.teleportNearOwner(mob, owner);
            } else if (mob != null) {
                result(owner, PetCapture.teleportNearOwner(mob, owner));
            } else if (server.getTicks() < request.expires()) {
                continue;
            } else {
                owner.sendMessage(ComponentTranslate.error("petCapture.missing"));
            }
            iterator.remove();
        }
    }

    private static boolean result(ServerPlayerEntity owner, boolean success) {
        owner.sendMessage(success ? ComponentTranslate.tr("petCapture.recalled")
                : ComponentTranslate.error("petCapture.recall_failed"));
        return success;
    }
}
