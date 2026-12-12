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

package rems.carpet.mixins.EnderPearlChunkLoader;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rems.carpet.REMSServer;
import rems.carpet.REMSSettings;
import rems.carpet.utils.ChunkLoader.ChunkLoaderState;
import rems.carpet.utils.NoSensationPearlLoad.ClearPearTrail;
import rems.carpet.utils.NoSensationPearlLoad.PearlEntityCollision;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Mixin(EnderPearlEntity.class)
public abstract class EnderPearlEntityMixin extends ThrownItemEntity {

    protected EnderPearlEntityMixin(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    //#if MC>12101
    //$$ @Inject(method = "tick",at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/thrown/EnderPearlEntity;isAlive()Z"),cancellable = true)
    //$$ private void noloadingchunk(
    //$$         CallbackInfo ci
    //$$ ){
    //$$     if (REMSSettings.pearlnotloadingchunk) {
    //$$         ci.cancel();
    //$$    }
    //$$ }
    //#endif
    
    @Shadow protected abstract void onCollision(HitResult hitResult);
    @Unique private String cacheKey = null;
    @Unique private boolean isReplaying = false;
    @Unique private boolean isRecording = false;
    @Unique private boolean sharesCachedPrefix = false;
    @Unique private int replayTick = 0;
    @Unique private boolean initialized = false;
    @Unique private boolean cacheGenerationObserved = false;
    @Unique private long cacheGeneration;
    @Unique private List<Vec3d> currentRecordingPath = null;
    @Unique private List<Vec3d> currentRecordingVelocities = null;

    @Unique
    private String generateKey(EnderPearlEntity pearl) {
        Vec3d pos = pearl.getPos();
        Vec3d vel = pearl.getVelocity();
        return String.format(Locale.US, "%.3f,%.3f,%.3f|%.3f,%.3f,%.3f",
                pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void onTickHead(CallbackInfo ci) {
        if(!REMSSettings.noSensationPearlLoad)return;
        EnderPearlEntity pearl = (EnderPearlEntity) (Object) this;

        if (!this.cacheGenerationObserved) {
            this.cacheGenerationObserved = true;
            this.cacheGeneration = ClearPearTrail.generation();
        } else if (this.cacheGeneration != ClearPearTrail.generation()) {
            this.cacheGeneration = ClearPearTrail.generation();
            this.isReplaying = false;
            this.isRecording = false;
            this.sharesCachedPrefix = false;
            this.cacheKey = null;
            this.currentRecordingPath = null;
            this.currentRecordingVelocities = null;
            if (this.initialized) return;
        }

        if (!this.initialized) {
            Vec3d velocity = pearl.getVelocity();

            if (Math.abs(velocity.x) > 300.0D || Math.abs(velocity.z) > 300.0D) {
                this.initialized = true;
                this.cacheKey = this.generateKey(pearl);

                HitResult.Type cachedHit = ClearPearTrail.HIT_CACHE.get(this.cacheKey);
                if (ClearPearTrail.PATH_CACHE.containsKey(this.cacheKey)
                        && ClearPearTrail.VELOCITY_CACHE.containsKey(this.cacheKey)
                        && cachedHit != null) {
                    this.isReplaying = true;
                    // The first cached point is the recording's starting position, not a movement.
                    this.replayTick = 1;
                } else {
                    ClearPearTrail.PATH_CACHE.remove(this.cacheKey);
                    ClearPearTrail.VELOCITY_CACHE.remove(this.cacheKey);
                    ClearPearTrail.HIT_CACHE.remove(this.cacheKey);
                    this.isRecording = true;
                    this.currentRecordingPath = new ArrayList<>();
                    this.currentRecordingVelocities = new ArrayList<>();

                    this.currentRecordingPath.add(pearl.getPos());
                    this.currentRecordingVelocities.add(velocity);
                }
            }
        }

        if (this.isReplaying) {
            List<Vec3d> cachedPath = ClearPearTrail.PATH_CACHE.get(this.cacheKey);
            List<Vec3d> cachedVels = ClearPearTrail.VELOCITY_CACHE.get(this.cacheKey);

            if (cachedPath == null || cachedVels == null || cachedPath.isEmpty()
                    || cachedPath.size() != cachedVels.size()) {
                this.isReplaying = false;
                return;
            }
            if (this.replayTick < cachedPath.size()) {
                Vec3d currentPos = pearl.getPos();
                Vec3d nextPos = cachedPath.get(this.replayTick);
                HitResult hit = PearlEntityCollision.findCollision(pearl.getWorld(), pearl, currentPos, nextPos, this::canHit);
                if (hit != null && hit.getType() != HitResult.Type.MISS) {
                    if (hit.getType() == HitResult.Type.BLOCK) {
                        ClearPearTrail.PATH_CACHE.remove(this.cacheKey);
                        ClearPearTrail.VELOCITY_CACHE.remove(this.cacheKey);
                        ClearPearTrail.HIT_CACHE.remove(this.cacheKey);
                    }
                    pearl.setPosition(hit.getPos());
                    this.onCollision(hit);
                    pearl.discard();
                    ci.cancel();
                    return;
                }
                pearl.setPosition(nextPos);
                pearl.setVelocity(cachedVels.get(this.replayTick));
                // Replay cancels the rest of tick, including the pearl's chunk ticket update.
                if (pearl.getWorld() instanceof ServerWorld && pearl.getOwner() instanceof ServerPlayerEntity) {
                    //#if MC<12102
                    if (REMSSettings.enderpearlloadchunk) this.chunkTicketExpiryTicks = this.handleThrownEnderPearl();
                    //#else
                    //$$ if (!REMSSettings.pearlnotloadingchunk) {
                    //$$     ((ServerPlayerEntity) pearl.getOwner()).handleThrownEnderPearl(pearl);
                    //$$ }
                    //#endif
                }
                //#if MC<260000
                pearl.velocityModified = true;
                //#else
                //$$ pearl.knockedBack = true;
                //#endif
                this.replayTick++;
                ci.cancel();
            } else {
                // No movement was recorded for the impact tick. Let vanilla compute its actual ray.
                this.isReplaying = false;
                this.isRecording = true;
                this.sharesCachedPrefix = true;
                this.currentRecordingPath = cachedPath;
                this.currentRecordingVelocities = cachedVels;
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTickTail(CallbackInfo ci) {
        if(!REMSSettings.noSensationPearlLoad)return;
        EnderPearlEntity pearl = (EnderPearlEntity) (Object) this;

        if (this.isRecording && !pearl.isRemoved() && this.currentRecordingPath != null) {
            // Keep the published trajectory read-only until a surviving pearl actually extends it.
            if (this.sharesCachedPrefix) {
                this.currentRecordingPath = new ArrayList<>(this.currentRecordingPath);
                this.currentRecordingVelocities = new ArrayList<>(this.currentRecordingVelocities);
                this.sharesCachedPrefix = false;
            }
            this.currentRecordingPath.add(pearl.getPos());
            this.currentRecordingVelocities.add(pearl.getVelocity());
        }
    }

    @Inject(method = "onCollision", at = @At("HEAD"))
    private void onCollisionHead(HitResult hitResult, CallbackInfo ci) {
        if(!REMSSettings.noSensationPearlLoad)return;
        if (this.isRecording && this.cacheGeneration == ClearPearTrail.generation()
                && hitResult.getType() != HitResult.Type.MISS
                && this.cacheKey != null && this.currentRecordingPath != null) {
            if (!this.sharesCachedPrefix) {
                ClearPearTrail.PATH_CACHE.put(this.cacheKey, this.currentRecordingPath);
                ClearPearTrail.VELOCITY_CACHE.put(this.cacheKey, this.currentRecordingVelocities);
                ClearPearTrail.HIT_CACHE.put(this.cacheKey, hitResult.getType());
            } else if (ClearPearTrail.PATH_CACHE.get(this.cacheKey) == this.currentRecordingPath) {
                ClearPearTrail.HIT_CACHE.put(this.cacheKey, hitResult.getType());
            }
            this.isRecording = false;
        }
    }

    //#if MC<12102
    @Unique
    private long chunkTicketExpiryTicks = 0L;

    @Unique
    private int highSpeedAge = 0;

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void getVector(CallbackInfo ci, @Share("i") LocalIntRef i, @Share("j") LocalIntRef j) {
        i.set(getSectionCoordFloored(this.getPos().getX()));
        j.set(getSectionCoordFloored(this.getPos().getZ()));
    }

    @Inject(
            method = "tick",
            at = @At("TAIL")
    )
    private void loadingChunks(
            CallbackInfo ci,
            @Local(ordinal = 0) Entity entity,
            @Share("i") LocalIntRef i,
            @Share("j") LocalIntRef j
    ) {
        if (!REMSSettings.enderpearlloadchunk) return;

        if (this.isHighSpeed()) {
            ++this.highSpeedAge;
        } else {
            this.highSpeedAge = 0;
        }
        if (this.isAlive() && this.highSpeedAge > REMSSettings.Pearltime) {
            REMSServer.LOGGER.warn(
                    "The pearl(own: {}) has been in high speed for a long time and has been removed",
                    entity instanceof ServerPlayerEntity ? entity.getName().getString() : "unknown"
            );
            this.discard();
        }

        if (this.isAlive()) {
            BlockPos blockPos = BlockPos.ofFloored(this.getPos());
            if (
                    (
                            --this.chunkTicketExpiryTicks <= 0L
                                    || i.get() != getSectionCoord(blockPos.getX())
                                    || j.get() != getSectionCoord(blockPos.getZ())
                    )
                            && entity instanceof ServerPlayerEntity serverPlayerEntity
            ) {
                this.chunkTicketExpiryTicks = this.handleThrownEnderPearl();
            }
        }
    }

    @Unique
    private boolean isHighSpeed() {
        return Math.abs(this.getVelocity().getX()) > 20.0d || Math.abs(this.getVelocity().getZ()) > 20.0d;
    }

    @Unique
    private long handleThrownEnderPearl() {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            ChunkPos chunkPos = this.getChunkPos();
            serverWorld.resetIdleTimeout();
            return addEnderPearlTicket(serverWorld, chunkPos) - 1L;
        } else {
            return 0L;
        }
    }

    @Unique
    private static int getSectionCoordFloored(double coord) {
        return MathHelper.floor(coord) >> 4;
    }

    @Unique
    private static int getSectionCoord(int coord) {
        return coord >> 4;
    }

    @Unique
    private static long addEnderPearlTicket(ServerWorld ServerWolrd, ChunkPos chunkPos) {
        ServerWolrd.getChunkManager().addTicket(ChunkLoaderState.ENDER_PEARLS, chunkPos, 2, chunkPos);
        return ChunkLoaderState.ENDER_PEARLS.getExpiryTicks();
    }
    //#endif
}

