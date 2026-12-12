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

package rems.carpet.command.PetTransfer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import rems.carpet.REMSSettings;
import rems.carpet.utils.ComponentTranslate;
import rems.carpet.utils.PetCapture.PetCapture;
import rems.carpet.utils.PetCapture.PetCaptureRegistry;
import rems.carpet.utils.PetCapture.PetRecall;

import java.util.Locale;
import java.util.UUID;

public final class PetCommand {
    private PetCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("pet")
                .requires(source -> REMSSettings.petCapture && source.getEntity() instanceof ServerPlayerEntity)
                .then(CommandManager.literal("list").executes(ctx -> list(ctx.getSource())))
                .then(CommandManager.literal("recall").then(petId(false)))
                .then(CommandManager.literal("unbind").then(petId(true))));
    }

    private static RequiredArgumentBuilder<ServerCommandSource, String> petId(boolean unbind) {
        return CommandManager.argument("uuid", StringArgumentType.word())
                .suggests((ctx, builder) -> {
                    var source = ctx.getSource();
                    var registry = PetCaptureRegistry.get(source.getServer());
                    String prefix = builder.getRemaining().toLowerCase(Locale.ROOT);
                    if (registry.isAvailable() && source.getEntity() instanceof ServerPlayerEntity player) {
                        for (UUID id : registry.ids(player.getUuid())) {
                            if (id.toString().startsWith(prefix)) builder.suggest(id.toString());
                        }
                    }
                    return builder.buildFuture();
                })
                .executes(ctx -> manage(ctx.getSource(), PetCapture.uuid(StringArgumentType.getString(ctx, "uuid")), unbind));
    }

    private static int list(ServerCommandSource source) {
        if (!(source.getEntity() instanceof ServerPlayerEntity player)) return 0;
        var registry = PetCaptureRegistry.get(source.getServer());
        if (!registry.isAvailable()) return error(source, "petCapture.storage_failed");
        var ids = registry.ids(player.getUuid());
        int limit = REMSSettings.petCaptureTotalLimit;
        source.sendFeedback(() -> ComponentTranslate.tr("petCapture.list", ids.size(), limit == 0 ? "∞" : limit), false);
        for (UUID id : ids) {
            var pet = registry.owned(id, player.getUuid());
            var mob = PetRecall.find(source.getServer(), id, player.getUuid());
            String state;
            if (mob != null) {
                state = PetCapture.world(mob).getRegistryKey().getValue() + " " + mob.getBlockPos().toShortString();
            } else if (pet.isEgg()) {
                state = ComponentTranslate.tr("petCapture.egg").getString();
            } else if (pet.dimension() != null) {
                state = ComponentTranslate.tr("petCapture.unloaded", pet.dimension(), pet.x(), pet.z()).getString();
            } else {
                state = ComponentTranslate.tr("petCapture.legacy").getString();
            }
            source.sendFeedback(() -> ComponentTranslate.tr("petCapture.entry", pet.type(), id, state), false);
        }
        return ids.size();
    }

    private static int manage(ServerCommandSource source, UUID id, boolean unbind) {
        if (!(source.getEntity() instanceof ServerPlayerEntity player)) return 0;
        var registry = PetCaptureRegistry.get(source.getServer());
        if (!registry.isAvailable()) return error(source, "petCapture.storage_failed");
        var pet = registry.owned(id, player.getUuid());
        if (pet == null) return error(source, "petCapture.not_owned");
        if (!unbind) return registry.recall.request(source.getServer(), player, id, pet) ? 1 : 0;
        var mob = PetRecall.find(source.getServer(), id, player.getUuid());
        if (mob != null && (mob.hasPassengers() || mob.hasVehicle())) return error(source, "petCapture.mounted");
        if (!registry.unbind(id, player.getUuid(), mob)) return error(source, "petCapture.storage_failed");
        source.sendFeedback(() -> ComponentTranslate.tr("petCapture.unbound", id), false);
        return 1;
    }

    private static int error(ServerCommandSource source, String key) {
        source.sendError(ComponentTranslate.error(key));
        return 0;
    }
}
