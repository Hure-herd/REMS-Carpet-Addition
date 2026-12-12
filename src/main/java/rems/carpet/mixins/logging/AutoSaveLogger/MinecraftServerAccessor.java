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

package rems.carpet.mixins.logging.AutoSaveLogger;

import org.spongepowered.asm.mixin.Mixin;
//#if MC>=12100
//$$ import net.minecraft.server.MinecraftServer;
//$$ import org.spongepowered.asm.mixin.gen.Accessor;
//#else
import rems.carpet.utils.compat.DummyClass;
//#endif

//#if MC>=12100
//$$ @Mixin(MinecraftServer.class)
//#else
@Mixin(DummyClass.class)
//#endif
public interface MinecraftServerAccessor {
    //#if MC>=12100
    //$$ @Accessor("ticksUntilAutosave")
    //$$ int rems$getTicksUntilAutosave();
    //#endif
}
