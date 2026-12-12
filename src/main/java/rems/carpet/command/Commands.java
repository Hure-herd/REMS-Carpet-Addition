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

package rems.carpet.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.ServerCommandSource;
import rems.carpet.command.ClearPearTrail.ClearPearTrailCommand;
import rems.carpet.command.CommandBlockWhitelist.CommandBlockWhitelist;
import rems.carpet.command.soundsuppressionintroduce.SetNoiseSuppressorCommand;
import rems.carpet.command.PetTransfer.PetTransferCommand;
import rems.carpet.command.PetTransfer.PetCommand;
import rems.carpet.command.VoidTrading.NoEndGatewayTicketCommand;


public class Commands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CommandRegistryAccess context) {
        //#if MC>12001
        //$$ NoEndGatewayTicketCommand.register(dispatcher);
        //#endif
        SetNoiseSuppressorCommand.register(dispatcher, context);
        PetTransferCommand.register(dispatcher);
        PetCommand.register(dispatcher);
        ClearPearTrailCommand.register(dispatcher);
        CommandBlockWhitelist.register(dispatcher);
    }
}
