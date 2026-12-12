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

package rems.carpet;


import static rems.carpet.utils.REMSRuleCategory.*;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.Rule;
import carpet.api.settings.Validator;
import carpet.api.settings.Validators;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import java.util.*;


public class REMSSettings
{

    @Rule(
            categories = {REMS, BUGFIX}
    )
    public static boolean flushFakePlayerNetworkQueue = false;

    @Rule(
            categories = {REMS,EXPERIMENTAL,OPTIMIZATION},
            options = {"0","200"},
            strict = false,
            validators = Validators.NonNegativeNumber.class
    )
    public static int projectileRaycastLength = 0;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean chestMinecartChunkLoader = false;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean wanderingTraderNoDisappear = false;

    @Rule(
           categories = {REMS, FEATURE}
    )
    public static boolean PortalPearlWarp = false;

    @Rule(
            categories = {REMS, SURVIVAL}
    )
    public static boolean pistonBlockChunkloader =  false;

    @Rule(
            categories = {REMS, SURVIVAL}
    )
    public static boolean stridergodie = false;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean keepWorldTickUpdate = false;

    @Rule(
            categories = {REMS, FEATURE, SURVIVAL}
    )
    public static boolean scheduledRandomTickPlants = false;

    @Rule(
            categories = {REMS, FEATURE, SURVIVAL,TNT}
    )
    public static boolean mergeTNTPro = false;

    @Rule(
            categories = {REMS, FEATURE, SURVIVAL,TNT}
    )
    public static boolean mergeTNTMax = false;

    @Rule(
            categories = {REMS, FEATURE, SURVIVAL, TNT},
            options = {"0","80"},
            strict = false,
            validators = MergeTNTFuseThresholdValidator.class
    )
    public static int mergeTNTFuseThreshold = 60;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean disableBatCanSpawn = false;

    @Rule(
            categories = {REMS, CREATIVE, SURVIVAL}
    )
    public static boolean cactusWrenchSound = false;

    @Rule(
            categories = {REMS, CREATIVE}
    )
    public static boolean disablePortalUpdate = false;

    @Rule(
            categories = {REMS, FEATURE, SURVIVAL}
    )
    public static boolean disableEndGatewayCooldown = false;

    //#if MC<12100
    @Rule(
            categories = {REMS, SURVIVAL}
    )
    public static boolean endGatewayChunkLoader = false;
    //#endif

    @Rule(
            categories = {REMS, EXPERIMENTAL}
    )
    public static boolean itemShadowing = false;

    @Rule(categories = {REMS, EXPERIMENTAL})
    public static boolean negativeItemStacks = false;

    @Rule(categories = {REMS, FEATURE, SURVIVAL})
    public static boolean hopperCounterWhitelist = false;

    @Rule(categories = {REMS, FEATURE, SURVIVAL})
    public static boolean hopperCounterWhitelistNotify = false;

    @Rule(categories = {REMS, FEATURE, SURVIVAL}, validators = CounterWhitelistFreezeValidator.class)
    public static boolean hopperCounterWhitelistFreeze = false;

    public static class CounterWhitelistFreezeValidator extends Validator<Boolean> {
        @Override
        public Boolean validate(ServerCommandSource source, CarpetRule<Boolean> rule, Boolean value, String input) {
            if (value && !hopperCounterWhitelistNotify) {
                if (source != null) source.sendError(rems.carpet.utils.ComponentTranslate.tr("counterWhitelist.notify_required"));
                return null;
            }
            return value;
        }
    }

    @Rule(categories = {REMS, FEATURE, SURVIVAL})
    public static boolean petCapture = false;

    @Rule(categories = {REMS, FEATURE, SURVIVAL}, options = {"0", "3", "4"}, strict = false,
            validators = Validators.NonNegativeNumber.class)
    public static int petCaptureLimit = 0;

    @Rule(categories = {REMS, FEATURE, SURVIVAL}, options = {"0", "10", "20"}, strict = false,
            validators = Validators.NonNegativeNumber.class)
    public static int petCaptureTotalLimit = 0;

    @Rule(
            categories = {REMS, FEATURE, SURVIVAL}
    )
    public static boolean sharedVillagerDiscounts = false;

    @Rule(
            categories = {REMS, EXPERIMENTAL}
    )
    public static boolean  endstonefram = false;

    @Rule(
            categories = {REMS, SURVIVAL}
    )
    public static boolean reloadrefreshirongolem = false;

    @Rule(
             categories = {REMS, EXPERIMENTAL}
    )
    public static boolean teleportToPoiWithoutPortals = false;

    @Rule(
            categories = {REMS, SURVIVAL}
    )
    public static boolean SignCommand = false;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean reintroduceLlamaItemDuplicating = false;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean reintroduceDolphinPortalItemDupe = false;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean noAnimalGenerationInNewChunks = false;

    //#if MC<260300
    @Rule(
            categories = {REMS, BUGFIX}
    )
    public static boolean fixMiningFatigue = false;
    //#endif

    @Rule(
            categories = {REMS, FEATURE, SURVIVAL}
    )
    public static boolean noCreativePickupWhenFull = false;

    @Rule(
            categories = {REMS, CREATIVE, FEATURE}
    )
    public static boolean creativeCtrlPickBlockContents = false;

    @Rule(
            options = {"ops", "true", "false"},
            categories = {REMS, SURVIVAL, COMMAND}
    )
    public static String commandpetOwnerTransfer = "false";

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean opInSurvivalCommandBlocks = false;

    @Rule(
            categories = {REMS,FEATURE},
            options = {"8","16","32"},
            strict = false,
            validators = soundSuppressionMaxRadiusValue.class
    )
    public static int soundSuppressionRadius = 16;

    @Rule(
            categories = {REMS, FEATURE, CREATIVE},
            options = {"false", "5", "9", "10", "11", "5,9,10,11"},
            strict = false,
            validators = GlobalSoundSuppressionValidator.class
    )
    public static String globalSoundSuppression = "false";

    public static class GlobalSoundSuppressionValidator extends Validator<String> {
        @Override
        public String validate(ServerCommandSource source, CarpetRule<String> currentRule, String newValue, String string) {
            String normalized = newValue.toLowerCase(Locale.ROOT).trim();
            if (normalized.equals("false")) {
                return normalized;
            }

            Set<String> frequencies = new LinkedHashSet<>();
            for (String part : normalized.split(",", -1)) {
                String frequency = part.trim();
                if (!frequency.equals("5") && !frequency.equals("9")
                        && !frequency.equals("10") && !frequency.equals("11")) {
                    return null;
                }
                frequencies.add(frequency);
            }
            return frequencies.isEmpty() ? null : String.join(",", frequencies);
        }
    }

    private static class soundSuppressionMaxRadiusValue extends Validator<Integer> {
       @Override public Integer validate(ServerCommandSource source, CarpetRule<Integer> currentRule, Integer newValue, String string) {
           return newValue > 0 && newValue <= 64 ? newValue : null;
       }
       @Override
       public String description() { return Language.getInstance().get("carpet.rule.soundSuppressionRadius.validate");}
    }

    //#if MC<12102
    @Rule(
            categories = {REMS,FEATURE},
            options = {"0","40"},
            strict = false,
            validators = Validators.NonNegativeNumber.class
    )
    public static int Pearltime = 40;

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean enderpearlloadchunk = false;
    //#endif

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean durableItemShadow = false;

    @Rule(
             options = {"ops", "true", "false"},
             categories = {REMS, CREATIVE,COMMAND}
    )
    public static String commandClearPearTrail = "ops";

    @Rule(
            options = {"ops", "true", "false"},
            categories = {REMS, CREATIVE,COMMAND}
    )
    public static String commandsetnoisesuppressor = "false";

    //#if MC>=12006
    //$$ @Rule(
    //$$        categories = {REMS, FEATURE}
    //$$ )
    //$$ public static boolean ComparatorIgnoresStateUpdatesFromBelow = false;
    //#endif

    //#if MC>=12102
    //$$ @Rule(
    //$$ categories = {REMS, FEATURE, SURVIVAL}
    //$$ )
    //$$ public static boolean stringDupeReintroduced = false;
    //#endif

    //#if MC>=12102
    //$$ @Rule(
    //$$ categories = {REMS, FEATURE}
    //$$ )
    //$$ public static boolean pre21ThrowableEntityMovement = false;
    //#endif

    //#if MC>=12102
    //$$ @Rule(
    //$$ categories = {REMS, FEATURE}
    //$$ )
    //$$ public static boolean pearlnotloadingchunk = false;
    //#endif

    //#if MC<12102
    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean introduceHighVersionThrowableEntityMovement = false;
    //#endif

    @Rule(
            categories = {REMS, BUGFIX}
    )
    public static boolean fixedpearlloading = false;

    //#if MC>=12004
    //$$ @Rule(
    //$$ categories = {REMS,EXPERIMENTAL}
    //$$ )
    //$$ public static boolean blockentityreplacement = false;
    //#endif

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean noSensationPearlLoad = false;

    @Rule(
            categories = {REMS, SURVIVAL},
            validators = CommandListValidator.class,
            options = {"false", "say", "player,tick", "say,player,tick"},
            strict = false
    )
    public static String signAllowedCommands = "false";

    public static final Set<String> ALLOWED_COMMANDS = new HashSet<>();

    public static class CommandListValidator extends Validator<String> {

        @Override
        public String validate(ServerCommandSource source, CarpetRule<String> currentRule, String newValue, String string) {
            String normalizedValue = newValue.toLowerCase().trim();
            ALLOWED_COMMANDS.clear();
            if (normalizedValue.equals("false") || normalizedValue.isEmpty()) {
                return "false";
            }
            String[] parts = normalizedValue.split(",");
            for (String part : parts) {
                String cmd = part.trim();
                if (!cmd.isEmpty()) {
                    ALLOWED_COMMANDS.add(cmd);
                }
            }
            return normalizedValue;
        }
    }

    public static final Set<Class<?>> DISABLED_GOAL_CLASSES = new HashSet<>();
    public static final Map<String, List<Class<?>>> GOAL_MAPPING = new HashMap<>();

    @Rule(
            categories = {REMS, FEATURE},
            validators = EntityListValidator.class,
            options = {"false", "zombie", "creeper", "zombie,skeleton"},
            strict = false
    )
    public static String disableAIEntitities = "false";

    @Rule(
            categories = {REMS, FEATURE},
            validators = GoalListValidator.class,
            options = {"false", "move", "attack", "move,attack,look", "breed,tempt,pickup,work", "all"},
            strict = false
    )
    public static String disableAiGoals = "false";

    @Rule(
            categories = {REMS, FEATURE},
            validators = FragileBlocksValidator.class,
            options = {"false", "obsidian", "obsidian,vault"},
            strict = false
    )
    public static String fragileBlocks = "false";

    @Rule(
            categories = {REMS, FEATURE}
    )
    public static boolean revertZombieFeatures = false;

    public static final Set<Block> FRAGILE_BLOCKS = new HashSet<>();

    public static final Set<EntityType<?>> NO_AI_TYPES = new HashSet<>();

    public static class EntityListValidator extends Validator<String> {

        @Override
        public String validate(ServerCommandSource source, CarpetRule<String> currentRule, String newValue, String string) {
            String normalizedValue = newValue.toLowerCase().trim();
            NO_AI_TYPES.clear();
            if (normalizedValue.equals("false") || normalizedValue.isEmpty()) {
                return "false";
            }
            String[] parts = normalizedValue.split(",");
            for (String part : parts) {
                String entityName = part.trim();
                Identifier id;
                if (entityName.contains(":")) {
                    String[] split = entityName.split(":");
                    id = Identifier.of(split[0], split[1]);
                } else {
                    id = Identifier.of("minecraft", entityName);
                }
                //#if MC<12102
                if (Registries.ENTITY_TYPE.containsId(id)) {
                    EntityType<?> type = Registries.ENTITY_TYPE.get(id);
                    NO_AI_TYPES.add(type);
                }
                //#else
                //$$ if (Registries.ENTITY_TYPE.containsId(id)) {
                //$$     EntityType<?> type = Registries.ENTITY_TYPE.getEntry(id).get().value();
                //$$     NO_AI_TYPES.add(type);
                //$$ }
                //#endif
            }
            return normalizedValue;
        }
    }

    public static class GoalListValidator extends Validator<String> {
        @Override
        public String validate(ServerCommandSource source, CarpetRule<String> currentRule, String newValue, String string) {
            String normalized = newValue.toLowerCase().trim();
            if (normalized.equals("false") || normalized.isEmpty()) {
                DISABLED_GOAL_CLASSES.clear();
                return "false";
            }
            Set<Class<?>> tempSet = new HashSet<>();
            String[] parts = normalized.split(",");
            for (String part : parts) {
                String key = part.trim();
                if (GOAL_MAPPING.containsKey(key)) {
                    tempSet.addAll(GOAL_MAPPING.get(key));
                } else {
                    return null;
                }
            }
            DISABLED_GOAL_CLASSES.clear();
            DISABLED_GOAL_CLASSES.addAll(tempSet);
            return normalized;
        }
    }

    public static class FragileBlocksValidator extends Validator<String> {

        @Override
        public String validate(ServerCommandSource source, CarpetRule<String> currentRule, String newValue, String string) {
            String normalizedValue = newValue.toLowerCase().trim();
            FRAGILE_BLOCKS.clear();
            if (normalizedValue.equals("false") || normalizedValue.isEmpty()) {
                return "false";
            }
            String[] parts = normalizedValue.split(",");
            for (String part : parts) {
                String blockId = part.trim();
                Identifier id;
                if (blockId.contains(":")) {
                    String[] split = blockId.split(":");
                    id = Identifier.of(split[0], split[1]);
                } else {
                    id = Identifier.of("minecraft", blockId);
                }
                //#if MC<12102
                if (Registries.BLOCK.containsId(id)) {
                    Block block = Registries.BLOCK.get(id);
                    FRAGILE_BLOCKS.add(block);
                }
                //#else
                //$$ if (Registries.BLOCK.containsId(id)) {
                //$$     Block block = Registries.BLOCK.getEntry(id).get().value();
                //$$     FRAGILE_BLOCKS.add(block);
                //$$ }
                //#endif
            }
            return normalizedValue;
        }
    }

    public static class MergeTNTFuseThresholdValidator extends Validator<Integer> {
        @Override
        public Integer validate(ServerCommandSource source, CarpetRule<Integer> currentRule, Integer newValue, String string) {
            if (newValue < 0 || newValue > 80) {
                return null;
            }
            return newValue;
        }

        @Override
        public String description() {
            return Language.getInstance().get("rems.rule.mergeTNTFuseThreshold.validate");
        }
    }

    //#if MC>=12110
    //$$ @Rule(
    //$$        categories = {REMS, EXPERIMENTAL}
    //$$ )
    //$$ public static boolean dispenserSpearCharge = false;
    //#endif

    //#if MC>=12111
    //$$ @Rule(
    //$$        categories = {REMS, BUGFIX}
    //$$ )
    //$$ public static boolean fixSpearHitDetection = false;
    //#endif

    //#if MC>=12006
    //$$ @Rule(
    //$$        categories = {REMS, FEATURE}
    //$$ )
    //$$ public static boolean allowTripwirePlatformDeletion = false;
    //#endif

    //#if MC>=12006
    //$$ @Rule(
    //$$         categories = {REMS, SURVIVAL}
    //$$ )
    //$$ public static boolean voidTrading = false;

    //$$ @Rule(
    //$$         options = {"ops", "true", "false"},
    //$$         categories = {REMS, CREATIVE,COMMAND}
    //$$ )
    //$$ public static String commandnoEndGatewayTicket = "ops";
    //#endif

    @Rule(
            categories = {REMS, SURVIVAL, FEATURE}
    )
    public static boolean reintroduceFallingBlockSliding = false;
}
