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

package rems.carpet.logging.logger;

import carpet.logging.Logger;
import carpet.logging.LoggerRegistry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import rems.carpet.logging.REMSLogger;
import rems.carpet.logging.REMSLoggerRegistry;
import rems.carpet.mixins.logging.AutoSaveLogger.MinecraftServerAccessor;
import rems.carpet.utils.ComponentTranslate;

import java.util.Locale;

public class AutoSaveLogger implements REMSLogger {

    public static final String NAME = "autosave";

    private static final AutoSaveLogger INSTANCE = new AutoSaveLogger();

    private AutoSaveLogger(){}

    public static AutoSaveLogger getInstance(){return INSTANCE;}

    @Override
    public Logger createCarpetLogger() {
        return REMSLoggerRegistry.standardHUDLogger(NAME, null, new String[]{}, true);
    }

    public void log(MinecraftServer server) {
        LoggerRegistry.getLogger(NAME).log(() -> {
            boolean enabled = false;
            for (ServerWorld world : server.getWorlds()) {
                if (!world.savingDisabled) {
                    enabled = true;
                    break;
                }
            }
            if (!enabled) {
                return new Text[]{ComponentTranslate.tr("autosave.disabled").formatted(Formatting.GRAY)};
            }

            //#if MC>=12100
            //$$ int ticks = Math.max(0, ((MinecraftServerAccessor) server).rems$getTicksUntilAutosave());
            //$$ float tickRate = server.getTickManager().getTickRate();
            //#else
            int ticks = 6000 - Math.floorMod(server.getTicks(), 6000);
            float tickRate = 20.0F;
            //#endif
            int seconds = (int) Math.ceil(ticks / (double) tickRate);
            String time = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            return new Text[]{ComponentTranslate.tr("autosave.countdown", time, ticks).formatted(Formatting.WHITE)};
        });
    }
}
