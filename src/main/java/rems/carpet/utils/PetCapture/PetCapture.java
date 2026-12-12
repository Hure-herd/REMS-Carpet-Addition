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

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;
import rems.carpet.REMSSettings;
import rems.carpet.utils.ComponentTranslate;
import carpet.CarpetSettings;

import java.util.UUID;
import java.util.Set;

//#if MC>=12100
//$$ import net.minecraft.component.DataComponentTypes;
//$$ import net.minecraft.component.type.NbtComponent;
//#endif
//#if MC>=12104
//$$ import net.minecraft.entity.SpawnReason;
//#endif
//#if MC>=12108
//$$ import net.minecraft.storage.NbtReadView;
//$$ import net.minecraft.storage.NbtWriteView;
//$$ import net.minecraft.util.ErrorReporter;
//#endif

public final class PetCapture {
    public static final String PAYLOAD = "rems:pet_capture";
    public static final String PROJECTILE = "rems:capture_eye";
    public static final String OWNER = "rems:pet_owner";
    public static final String SITTING = "rems:pet_sitting";

    public static World world(Entity entity) {
        //#if MC>=12110
        //$$ return entity.getEntityWorld();
        //#else
        return entity.getWorld();
        //#endif
    }

    public static NbtCompound data(ItemStack stack) {
        //#if MC>=12100
        //$$ NbtComponent component = stack.get(DataComponentTypes.CUSTOM_DATA);
        //$$ return component == null ? new NbtCompound() : component.copyNbt();
        //#else
        return stack.hasNbt() ? stack.getNbt().copy() : new NbtCompound();
        //#endif
    }

    public static void setData(ItemStack stack, NbtCompound data) {
        //#if MC>=12100
        //$$ stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(data));
        //#else
        stack.setNbt(data);
        //#endif
    }

    public static String string(NbtCompound data, String key) {
        //#if MC>=12108
        //$$ return data.getString(key, "");
        //#else
        return data.getString(key);
        //#endif
    }

    public static NbtCompound compound(NbtCompound data, String key) {
        //#if MC>=12108
        //$$ return data.getCompoundOrEmpty(key);
        //#else
        return data.getCompound(key);
        //#endif
    }

    public static UUID uuid(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException invalid) {
            return null;
        }
    }

    public static boolean isEye(ItemStack stack) {
        if (stack.getItem() != Items.ENDER_EYE || stack.isEmpty()) return false;
        //#if MC>=12100
        //$$ if (stack.get(DataComponentTypes.CUSTOM_NAME) == null) return false;
        //#else
        if (!stack.hasCustomName()) return false;
        //#endif
        String name = stack.getName().getString().trim();
        return name.equals("收服之眼") || name.equalsIgnoreCase("Capture Eye");
    }

    public static boolean isEgg(ItemStack stack) {
        return stack.getItem() instanceof SpawnEggItem && data(stack).contains(PAYLOAD);
    }

    public static boolean isProjectile(ItemStack stack) {
        return data(stack).contains(PROJECTILE);
    }

    public static boolean throwEye(PlayerEntity player, ItemStack stack) {
        if (!(world(player) instanceof ServerWorld serverWorld)) return false;
        ItemStack thrown = stack.copyWithCount(1);
        NbtCompound data = data(thrown);
        data.putBoolean(PROJECTILE, true);
        setData(thrown, data);
        //#if MC>=12104
        //$$ SnowballEntity projectile = new SnowballEntity(serverWorld, player, thrown);
        //#else
        SnowballEntity projectile = new SnowballEntity(EntityType.SNOWBALL, serverWorld);
        //#endif
        projectile.setOwner(player);
        projectile.setItem(thrown);
        projectile.setPosition(player.getX(), player.getEyeY() - 0.1, player.getZ());
        projectile.setVelocity(player, player.getPitch(), player.getYaw(), 0.0F, 1.5F, 1.0F);
        if (!serverWorld.spawnEntity(projectile)) return false;
        if (!player.isCreative()) stack.decrement(1);
        //#if MC>=12104
        //$$ player.getItemCooldownManager().set(thrown, 10);
        //#else
        player.getItemCooldownManager().set(Items.ENDER_EYE, 10);
        //#endif
        return true;
    }

    public static UUID owner(MobEntity mob) {
        UUID custom = ((CapturedPet) mob).rems$getPetOwner();
        if (custom != null) return custom;
        if (mob instanceof TameableEntity tameable && tameable.isTamed()) {
            //#if MC>=12108
            //$$ return tameable.getOwnerReference() == null ? null : tameable.getOwnerReference().getUuid();
            //#else
            return tameable.getOwnerUuid();
            //#endif
        }
        if (mob instanceof AbstractHorseEntity horse && horse.isTame()) {
            //#if MC>=12108
            //$$ return horse.getOwnerReference() == null ? null : horse.getOwnerReference().getUuid();
            //#else
            return horse.getOwnerUuid();
            //#endif
        }
        return null;
    }

    public static boolean canCapture(MobEntity mob, PlayerEntity player) {
        UUID owner = owner(mob);
        return mob.isAlive() && !mob.isRemoved() && !mob.hasPassengers() && !mob.hasVehicle()
                && (owner == null || owner.equals(player.getUuid()))
                && (!(mob instanceof TameableEntity tameable) || !tameable.isTamed() || owner != null)
                && (!(mob instanceof AbstractHorseEntity horse) || !horse.isTame() || owner != null);
    }

    public static void assignOwner(MobEntity mob, PlayerEntity player) {
        ((CapturedPet) mob).rems$setPetOwner(player.getUuid());
        ((CapturedPet) mob).rems$setPetSitting(false);
        mob.setPersistent();
        mob.setTarget(null);
        mob.setAiDisabled(false);
        if (mob instanceof BatEntity bat) bat.setRoosting(false);
        if (mob instanceof net.minecraft.entity.boss.WitherEntity wither) {
            wither.setInvulTimer(0);
            for (int head = 0; head < 3; head++) wither.setTrackedEntityId(head, 0);
        }
        if (mob instanceof net.minecraft.entity.boss.dragon.EnderDragonEntity dragon) dragon.setFight(null);
        if (mob instanceof TameableEntity tameable) {
            //#if MC>=12100
            //$$ tameable.setTamed(true, true);
            //#else
            tameable.setTamed(true);
            //#endif
            tameable.setOwner(player);
            tameable.setSitting(false);
        }
        if (mob instanceof AbstractHorseEntity horse) {
            //#if MC>=12108
            //$$ horse.setOwner(player);
            //#else
            horse.setOwnerUuid(player.getUuid());
            //#endif
            horse.setTame(true);
        }
    }

    public static void unbind(MobEntity mob) {
        CapturedPet pet = (CapturedPet) mob;
        pet.rems$setPetSitting(false);
        pet.rems$setPetOwner(null);
        mob.getNavigation().stop();
        if (mob instanceof TameableEntity tameable) {
            //#if MC>=12108
            //$$ tameable.setOwner((net.minecraft.entity.LivingEntity) null);
            //#else
            tameable.setOwnerUuid(null);
            //#endif
            //#if MC>=12100
            //$$ tameable.setTamed(false, true);
            //#else
            tameable.setTamed(false);
            //#endif
        }
        if (mob instanceof AbstractHorseEntity horse) {
            //#if MC>=12108
            //$$ horse.setOwner(null);
            //#else
            horse.setOwnerUuid(null);
            //#endif
            horse.setTame(false);
        }
    }

    public static void reserveHeart(MobEntity mob, ServerWorld world) {
        //#if MC>=12104
        //$$ if (mob instanceof net.minecraft.entity.mob.CreakingEntity creaking) {
        //$$     BlockPos home = creaking.getHomePos();
        //$$     if (home != null && world.isChunkLoaded(home)
        //$$             && world.getBlockEntity(home) instanceof net.minecraft.block.entity.CreakingHeartBlockEntity heart
        //$$             && heart.isPuppet(creaking)) {
        //$$         ((CapturedHeart) heart).rems$reserve(mob.getUuid());
        //$$         heart.markDirty();
        //$$     }
        //$$ }
        //#endif
    }

    public static NbtCompound save(MobEntity mob) {
        //#if MC>=12108
        //$$ NbtWriteView view = NbtWriteView.create(ErrorReporter.EMPTY, world(mob).getRegistryManager());
        //$$ if (!mob.saveSelfData(view)) return null;
        //$$ NbtCompound saved = view.getNbt();
        //#else
        NbtCompound saved = new NbtCompound();
        if (!mob.saveSelfNbt(saved)) return null;
        //#endif
        saved.remove("Passengers");
        saved.remove("Leash");
        saved.remove("leash");
        if ("minecraft:creaking".equals(PetCaptureRegistry.type(mob))) saved.remove("home_pos");
        if (mob instanceof net.minecraft.entity.mob.CreeperEntity) saved.putBoolean("ignited", false);
        return saved;
    }

    public static ItemStack egg(MobEntity mob, PlayerEntity player) {
        NbtCompound saved = save(mob);
        if (saved == null) return ItemStack.EMPTY;
        saved.putString(OWNER, player.getUuidAsString());
        saved.putBoolean(SITTING, false);
        //#if MC>=260100
        //$$ ItemStack egg = SpawnEggItem.forEntity(mob.getType()).map(entry -> new ItemStack(entry, 1)).orElseGet(() -> new ItemStack(Items.PIG_SPAWN_EGG));
        //#else
        SpawnEggItem item = SpawnEggItem.forEntity(mob.getType());
        ItemStack egg = new ItemStack(item == null ? Items.PIG_SPAWN_EGG : item);
        //#endif
        NbtCompound payload = new NbtCompound();
        payload.putInt("version", 2);
        payload.putString("token", UUID.randomUUID().toString());
        payload.putString("owner", player.getUuidAsString());
        payload.putString("uuid", mob.getUuidAsString());
        payload.put("entity", saved);
        NbtCompound data = new NbtCompound();
        data.put(PAYLOAD, payload);
        setData(egg, data);
        Text name = petEggName(mob, player);
        //#if MC>=12100
        //$$ egg.set(DataComponentTypes.CUSTOM_NAME, name);
        //$$ egg.set(DataComponentTypes.MAX_STACK_SIZE, 1);
        //#else
        egg.setCustomName(name);
        //#endif
        return egg;
    }

    private static Text petEggName(MobEntity mob, PlayerEntity player) {
        String language = CarpetSettings.language == null ? "en_us" : CarpetSettings.language.toLowerCase();
        boolean chinese = language.startsWith("zh");
        String prefix = chinese ? "宠物" : "Pet: ";
        Text officialName = mob.getName();
        Text customName = mob.getCustomName();
        Text displayedName = customName == null ? officialName : customName;
        return Text.literal(prefix).append(displayedName);
    }

    public static boolean capture(MobEntity mob, PlayerEntity player, float roll) {
        if (!REMSSettings.petCapture || !canCapture(mob, player) || !(world(mob) instanceof ServerWorld serverWorld)) return false;
        PetCaptureRegistry.observe(mob);
        PetCaptureRegistry registry = PetCaptureRegistry.get(serverWorld.getServer());
        if (!registry.isAvailable()) {
            notify(player, "petCapture.storage_failed");
            return false;
        }
        String type = PetCaptureRegistry.type(mob);
        if (!registry.canAcquire(mob.getUuid(), player.getUuid(), type)) {
            notify(player, registry.totalFull(player.getUuid()) ? "petCapture.total_limit" : "petCapture.limit");
            return false;
        }
        if (roll >= 0.25F) {
            notify(player, "petCapture.failed");
            return false;
        }
        return storePet(mob, player, serverWorld, registry, "petCapture.success");
    }

    public static boolean reclaim(MobEntity mob, PlayerEntity player) {
        if (!REMSSettings.petCapture || !canCapture(mob, player)
                || !player.isSneaking() || !(world(mob) instanceof ServerWorld serverWorld)) return false;
        UUID owner = ((CapturedPet) mob).rems$getPetOwner();
        if (owner == null || !owner.equals(player.getUuid())) return false;
        return storePet(mob, player, serverWorld, PetCaptureRegistry.get(serverWorld.getServer()), "petCapture.reclaimed");
    }

    private static boolean storePet(MobEntity mob, PlayerEntity player, ServerWorld serverWorld,
                                    PetCaptureRegistry registry, String message) {
        ItemStack egg = egg(mob, player);
        if (egg.isEmpty()) return false;
        var previous = registry.owned(mob.getUuid(), player.getUuid());
        if (!registry.storeEgg(mob, player.getUuid(), compound(data(egg), PAYLOAD))) {
            notify(player, "petCapture.storage_failed");
            return false;
        }
        if (!giveEgg(player, mob, egg, serverWorld)) {
            registry.record(mob.getUuid(), previous);
            return false;
        }
        reserveHeart(mob, serverWorld);
        mob.discard();
        notify(player, message);
        return true;
    }

    private static boolean giveEgg(PlayerEntity player, MobEntity mob, ItemStack egg, ServerWorld world) {
        player.getInventory().insertStack(egg);
        if (egg.isEmpty()) return true;
        net.minecraft.entity.ItemEntity drop = new net.minecraft.entity.ItemEntity(world, mob.getX(), mob.getY(), mob.getZ(), egg);
        drop.setPickupDelay(0);
        return world.spawnEntity(drop);
    }

    public static boolean release(ItemStack egg, PlayerEntity player, Vec3d position) {
        if (!isEgg(egg) || egg.getCount() <= 0) return false;
        NbtCompound payload = compound(data(egg), PAYLOAD);
        if (!releasePayload(payload, player, position)) return false;
        egg.decrement(1);
        return true;
    }

    static boolean releasePayload(NbtCompound payload, PlayerEntity player, Vec3d position) {
        if (!REMSSettings.petCapture || !(world(player) instanceof ServerWorld serverWorld)) return false;
        //#if MC>=12108
        //$$ int version = payload.getInt("version", 0);
        //#else
        int version = payload.getInt("version");
        //#endif
        UUID owner = uuid(string(payload, "owner"));
        UUID entityUuid = uuid(string(payload, "uuid"));
        if (owner == null || entityUuid == null || !owner.equals(player.getUuid())) return false;
        PetCaptureRegistry registry = PetCaptureRegistry.get(serverWorld.getServer());
        if (!registry.isAvailable()) {
            notify(player, "petCapture.storage_failed");
            return false;
        }
        var previous = registry.owned(entityUuid, owner);
        if (previous == null || !previous.acceptsEgg(version, uuid(string(payload, "token")))) {
            notify(player, "petCapture.invalid_egg");
            return false;
        }
        for (ServerWorld dimension : serverWorld.getServer().getWorlds()) {
            if (dimension.getEntity(entityUuid) != null) return false;
        }
        NbtCompound saved = compound(payload, "entity").copy();
        Identifier id = Identifier.tryParse(string(saved, "id"));
        if (id == null || !previous.type().equals(id.toString()) || !Registries.ENTITY_TYPE.containsId(id)) return false;
        if ("minecraft:creaking".equals(previous.type())) saved.remove("home_pos");
        //#if MC>=12104
        //$$ EntityType<?> type = Registries.ENTITY_TYPE.get(id);
        //$$ Entity entity = type.create(serverWorld, SpawnReason.SPAWN_ITEM_USE);
        //#else
        EntityType<?> type = Registries.ENTITY_TYPE.get(id);
        Entity entity = type.create(serverWorld);
        //#endif
        if (!(entity instanceof MobEntity mob)) return false;
        saved.remove("Passengers");
        saved.remove("Leash");
        saved.remove("leash");
        try {
            //#if MC>=12108
            //$$ mob.readData(NbtReadView.create(ErrorReporter.EMPTY, serverWorld.getRegistryManager(), saved));
            //#else
            mob.readNbt(saved);
            //#endif
        } catch (RuntimeException invalidData) {
            return false;
        }
        mob.setUuid(entityUuid);
        if (position == null) {
            position = safePosition(mob, player);
            if (position == null) return false;
        }
        mob.refreshPositionAndAngles(position.x, position.y, position.z, player.getYaw(), 0.0F);
        mob.setVelocity(Vec3d.ZERO);
        mob.fallDistance = 0;
        assignOwner(mob, player);
        if (!mob.isAlive() || !serverWorld.getWorldBorder().contains(mob.getBoundingBox())
                || !serverWorld.isSpaceEmpty(mob, mob.getBoundingBox())) return false;
        if (!registry.activate(mob, owner)) {
            notify(player, "petCapture.storage_failed");
            return false;
        }
        if (!serverWorld.spawnEntity(mob)) {
            registry.record(entityUuid, previous);
            return false;
        }
        return true;
    }

    public static void tickPet(MobEntity mob) {
        CapturedPet pet = (CapturedPet) mob;
        if (mob.age % 200 == 0 && mob.getHealth() < mob.getMaxHealth()) mob.heal(1.0F);
        mob.setTarget(null);
        if (controlRiddenPet(mob)) return;
        PlayerEntity owner = world(mob).getPlayerByUuid(pet.rems$getPetOwner());
        if (owner == null) followAcrossWorlds(mob, pet);
        if (pet.rems$isPetSitting() || owner == null || !owner.isAlive()) {
            mob.getNavigation().stop();
            mob.setVelocity(0.0, mob.getVelocity().y, 0.0);
            return;
        }
        if (mob instanceof BatEntity bat) bat.setRoosting(false);
        if (mob.squaredDistanceTo(owner) >= 144.0 && mob.age % 10 == 0 && !mob.hasVehicle() && !mob.hasPassengers()) {
            teleportNearOwner(mob, owner);
        }
        if (mob instanceof BatEntity) {
            mob.getLookControl().lookAt(owner, 30.0F, 30.0F);
            Vec3d velocity = mob.getVelocity();
            if (mob.squaredDistanceTo(owner) > 9.0) {
                Vec3d direction = owner.getPos().add(0.0, owner.getHeight() * 0.5, 0.0)
                        .subtract(mob.getPos()).normalize();
                Vec3d desired = direction.multiply(0.5, 0.7, 0.5);
                mob.setVelocity(velocity.add(desired.subtract(velocity).multiply(0.1)));
            } else {
                mob.setVelocity(velocity.multiply(0.8));
            }
            mob.getLookControl().tick();
            return;
        }
        mob.getLookControl().lookAt(owner, 30.0F, 30.0F);
        if (mob.squaredDistanceTo(owner) > 9.0 && mob.squaredDistanceTo(owner) < 16384.0) {
            mob.getNavigation().startMovingTo(owner, 1.1);
        } else {
            mob.getNavigation().stop();
        }
        mob.getNavigation().tick();
        mob.getMoveControl().tick();
        mob.getLookControl().tick();
        mob.getJumpControl().tick();
    }

    public static boolean controlRiddenPet(MobEntity mob) {
        if (!(mob.getFirstPassenger() instanceof ServerPlayerEntity rider)
                || !rider.getUuid().equals(((CapturedPet) mob).rems$getPetOwner())) return false;
        //#if MC>=12104
        //$$ var input = rider.getPlayerInput();
        //$$ float forward = (input.forward() ? 1.0F : 0.0F) - (input.backward() ? 1.0F : 0.0F);
        //$$ float sideways = (input.left() ? 1.0F : 0.0F) - (input.right() ? 1.0F : 0.0F);
        //$$ boolean jump = input.jump();
        //#else
        float forward = rider.forwardSpeed;
        float sideways = rider.sidewaysSpeed;
        boolean jump = ((RiderInput) rider).rems$isRiderJumping();
        //#endif
        mob.getNavigation().stop();
        mob.setYaw(rider.getYaw());
        double angle = Math.toRadians(rider.getYaw());
        Vec3d direction = new Vec3d(sideways * Math.cos(angle) - forward * Math.sin(angle), 0.0,
                forward * Math.cos(angle) + sideways * Math.sin(angle));
        if (direction.lengthSquared() > 1.0) direction = direction.normalize();
        boolean flying = mob instanceof BatEntity || switch (Registries.ENTITY_TYPE.getId(mob.getType()).toString()) {
            case "minecraft:ghast", "minecraft:phantom", "minecraft:blaze", "minecraft:vex",
                    "minecraft:allay", "minecraft:bee", "minecraft:parrot", "minecraft:wither",
                    "minecraft:ender_dragon" -> true;
            default -> false;
        };
        if (flying) {
            if (mob instanceof BatEntity bat) bat.setRoosting(false);
            double vertical = jump ? 0.3 : -Math.sin(Math.toRadians(rider.getPitch())) * forward * 0.3;
            Vec3d movement = direction.multiply(0.3).add(0.0, vertical, 0.0);
            mob.setVelocity(Vec3d.ZERO);
            mob.move(MovementType.SELF, movement);
        } else {
            Vec3d velocity = mob.getVelocity();
            double vertical = jump && mob.isOnGround() ? 0.42 : velocity.y;
            mob.setVelocity(direction.x * 0.3, vertical, direction.z * 0.3);
        }
        return true;
    }

    public static void followAcrossWorlds(MobEntity mob, CapturedPet pet) {
        if (!REMSSettings.petCapture || pet.rems$isPetSitting() || mob.age % 20 != 0
                || mob.hasVehicle() || mob.hasPassengers() || !(world(mob) instanceof ServerWorld source)) return;
        var owner = source.getServer().getPlayerManager().getPlayer(pet.rems$getPetOwner());
        if (owner != null && owner.isAlive() && world(owner) != source) {
            PetCaptureRegistry.get(source.getServer()).recall.follow(mob, owner);
        }
    }

    static boolean teleportNearOwner(MobEntity mob, PlayerEntity owner) {
        if (!mob.isAlive() || !owner.isAlive() || mob.hasVehicle() || mob.hasPassengers()
                || !(world(owner) instanceof ServerWorld target)) return false;
        Vec3d pos = safePosition(mob, owner);
        if (pos == null) return false;
        mob.getNavigation().stop();
        if (world(mob) == target) {
            mob.requestTeleport(pos.x, pos.y, pos.z);
        } else {
            //#if MC>=12104
            //$$ if (!mob.teleport(target, pos.x, pos.y, pos.z, Set.of(), mob.getYaw(), mob.getPitch(), false)) return false;
            //#else
            if (!mob.teleport(target, pos.x, pos.y, pos.z, Set.of(), mob.getYaw(), mob.getPitch())) return false;
            //#endif
            if (!(target.getEntity(mob.getUuid()) instanceof MobEntity moved)) return false;
            mob = moved;
        }
        mob.setVelocity(Vec3d.ZERO);
        mob.fallDistance = 0;
        ((CapturedPet) mob).rems$setPetSitting(false);
        return true;
    }

    private static final int[][] LANDING_DIRECTIONS = {
            {0, 1}, {1, 1}, {1, 0}, {1, -1}, {0, -1}, {-1, -1}, {-1, 0}, {-1, 1}
    };
    private static final int[] LANDING_HEIGHTS = {0, 1, -1};

    private static Vec3d safePosition(MobEntity mob, PlayerEntity owner) {
        World world = world(owner);
        BlockPos origin = owner.getBlockPos();
        int minRadius = (int) Math.ceil(mob.getWidth() / 2.0) + 1;
        int start = mob.getRandom().nextInt(LANDING_DIRECTIONS.length);
        for (int dy : LANDING_HEIGHTS) {
            for (int radius = minRadius; radius <= minRadius + 1; radius++) {
                for (int i = 0; i < LANDING_DIRECTIONS.length; i++) {
                    int[] direction = LANDING_DIRECTIONS[(start + i) % LANDING_DIRECTIONS.length];
                    BlockPos pos = origin.add(direction[0] * radius, dy, direction[1] * radius);
                    if (canLand(world, mob, pos)) return Vec3d.ofBottomCenter(pos);
                }
            }
        }
        return null;
    }

    private static boolean canLand(World world, MobEntity mob, BlockPos pos) {
        BlockPos below = pos.down();
        var floor = world.getBlockState(below);
        var feet = world.getBlockState(pos);
        if (!floor.isSideSolidFullSquare(world, below, Direction.UP)
                || floor.getBlock() == Blocks.MAGMA_BLOCK || floor.getBlock() == Blocks.CAMPFIRE
                || floor.getBlock() == Blocks.SOUL_CAMPFIRE || floor.getBlock() == Blocks.CACTUS
                || !feet.getFluidState().isEmpty() || feet.getBlock() == Blocks.FIRE
                || feet.getBlock() == Blocks.SOUL_FIRE) return false;
        var box = mob.getBoundingBox().offset(Vec3d.ofBottomCenter(pos).subtract(mob.getPos()));
        return world.getWorldBorder().contains(box) && world.isSpaceEmpty(mob, box);
    }

    private static void notify(PlayerEntity player, String key, Object... arguments) {
        //#if MC>=260100
        //$$ player.sendOverlayMessage(ComponentTranslate.tr(key, arguments));
        //#else
        player.sendMessage(ComponentTranslate.tr(key, arguments), true);
        //#endif
    }

    private PetCapture() {
    }
}
