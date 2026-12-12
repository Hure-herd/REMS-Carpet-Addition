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

package rems.carpet.utils.NoSensationPearlLoad;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

import rems.carpet.REMSSettings;

import java.util.function.Predicate;

public final class PearlEntityCollision {
    private static final double SEGMENT_SIZE = 64.0;

    public static HitResult findCollision(World world, EnderPearlEntity pearl, Vec3d start, Vec3d end,
                                          Predicate<Entity> predicate) {
        int limit = REMSSettings.projectileRaycastLength;
        if (limit > 0 && start.squaredDistanceTo(end) > (double) limit * limit) {
            end = start.add(end.subtract(start).normalize().multiply(limit));
        }
        BlockHitResult block = null;
        //#if MC>=12104
        //$$ if (world.getWorldBorder().contains(start.x, start.z) && !world.getWorldBorder().contains(end.x, end.z)) {
        //$$     block = world.getCollisionsIncludingWorldBorder(new RaycastContext(start, end,
        //$$             RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, pearl));
        //$$ } else
        //#endif
        if (mayHitBlock(world, start, end)) {
            // A tall block beside the muzzle must not trigger synchronous loads along the entire shot.
            block = new LoadedTerrain(world).raycast(new RaycastContext(start, end,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, pearl));
        }
        Vec3d entityEnd = block != null && block.getType() == HitResult.Type.BLOCK ? block.getPos() : end;
        EntityHitResult entity = findEntityCollision(world, pearl, start, entityEnd, predicate);
        return entity == null ? block : entity;
    }

    private static final class LoadedTerrain implements BlockView {
        private final World world;
        private int chunkX = Integer.MIN_VALUE;
        private int chunkZ = Integer.MIN_VALUE;
        private WorldChunk chunk;

        private LoadedTerrain(World world) {
            this.world = world;
        }

        private WorldChunk chunkAt(BlockPos pos) {
            int x = pos.getX() >> 4;
            int z = pos.getZ() >> 4;
            if (chunkX != x || chunkZ != z) {
                chunkX = x;
                chunkZ = z;
                chunk = world.getChunkManager().getWorldChunk(x, z);
            }
            return chunk;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            WorldChunk current = chunkAt(pos);
            return current == null ? Blocks.AIR.getDefaultState() : current.getBlockState(pos);
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            WorldChunk current = chunkAt(pos);
            return current == null ? null : current.getBlockEntity(pos);
        }

        @Override
        public int getHeight() {
            return world.getHeight();
        }

        @Override
        public int getBottomY() {
            return world.getBottomY();
        }
    }

    public static EntityHitResult findEntityCollision(World world, EnderPearlEntity pearl, Vec3d start, Vec3d end,
                                                      Predicate<Entity> predicate) {
        Vec3d delta = end.subtract(start);
        double longestAxis = Math.max(Math.abs(delta.x), Math.max(Math.abs(delta.y), Math.abs(delta.z)));
        int segments = Math.max(1, (int) Math.ceil(longestAxis / SEGMENT_SIZE));
        Box initialBox = pearl.getBoundingBox();
        //#if MC>=12108
        //$$ float margin = ProjectileUtil.getToleranceMargin(pearl);
        //#else
        float margin = 0.3F;
        //#endif
        EntityHitResult closest = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        Vec3d fromOffset = Vec3d.ZERO;
        for (int i = 0; i < segments; i++) {
            Vec3d toOffset = delta.multiply((double) (i + 1) / segments);
            // Query the loaded entity sections along the ray, including on long diagonal shots.
            Box searchBox = initialBox.offset(fromOffset).stretch(toOffset.subtract(fromOffset)).expand(1.0);
            for (Entity entity : world.getOtherEntities(pearl, searchBox, predicate)) {
                if (entity.isRemoved()) continue;
                // Use the full ray so crossing a query boundary cannot change the impact point.
                var hit = entity.getBoundingBox().expand(margin).raycast(start, end);
                if (hit.isEmpty()) continue;
                double distance = start.squaredDistanceTo(hit.get());
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closest = new EntityHitResult(entity, hit.get());
                }
            }
            if (closest != null && closestDistance <= toOffset.lengthSquared()) return closest;
            fromOffset = toOffset;
        }
        return closest;
    }

    public static boolean mayHitBlock(World world, Vec3d start, Vec3d end) {
        double minY = Math.min(start.y, end.y);
        if (minY > world.getBottomY() + world.getHeight() + 4.0) return false;
        if (minY <= world.getBottomY()) return true;
        double dx = end.x - start.x;
        double dz = end.z - start.z;
        return visitGrid(start.x / 16.0, start.z / 16.0, end.x / 16.0, end.z / 16.0, (cx, cz, enter, exit) -> {
            int x = cx << 4;
            int z = cz << 4;
            // Unloaded columns use bottom Y; out-of-world columns use the sea-level fallback of getTopY.
            if (x < -30000000 || z < -30000000 || x >= 30000000 || z >= 30000000) {
                return minY <= world.getSeaLevel() + 1;
            }
            WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
            if (chunk == null) return false;
            int highestSection = chunk.getHighestNonEmptySection();
            if (highestSection < 0 || minY > (chunk.sectionIndexToCoord(highestSection) + 1) * 16) return false;
            // Work in chunk-local coordinates; endpoints on a border belong to the cell being visited.
            double x0 = start.x - x;
            double z0 = start.z - z;
            return visitGrid(localCoordinate(x0, dx, enter), localCoordinate(z0, dz, enter),
                    localCoordinate(x0, dx, exit), localCoordinate(z0, dz, exit),
                    (bx, bz, from, to) -> minY <= chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE, bx, bz) + 1);
        });
    }

    private static double localCoordinate(double start, double delta, double t) {
        return MathHelper.clamp(Math.fma(delta, t, start), 0.0, Math.nextDown(16.0));
    }

    @FunctionalInterface
    private interface GridVisitor {
        boolean visit(int x, int z, double enter, double exit);
    }

    // Traverse chunks first, then block columns only in chunks tall enough to reach the ray.
    private static boolean visitGrid(double x0, double z0, double x1, double z1, GridVisitor visitor) {
        int x = MathHelper.floor(x0);
        int z = MathHelper.floor(z0);
        int endX = MathHelper.floor(x1);
        int endZ = MathHelper.floor(z1);
        double dx = x1 - x0;
        double dz = z1 - z0;
        int stepX = Integer.compare(endX, x);
        int stepZ = Integer.compare(endZ, z);
        double intervalX = stepX == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dx);
        double intervalZ = stepZ == 0 ? Double.POSITIVE_INFINITY : 1.0 / Math.abs(dz);
        double nextX = stepX == 0 ? Double.POSITIVE_INFINITY : ((stepX > 0 ? x + 1 : x) - x0) / dx;
        double nextZ = stepZ == 0 ? Double.POSITIVE_INFINITY : ((stepZ > 0 ? z + 1 : z) - z0) / dz;
        double enter = 0.0;
        while (true) {
            if (x == endX) nextX = Double.POSITIVE_INFINITY;
            if (z == endZ) nextZ = Double.POSITIVE_INFINITY;
            double exit = Math.min(1.0, Math.min(nextX, nextZ));
            if (visitor.visit(x, z, enter, exit)) return true;
            if (x == endX && z == endZ) return false;
            if (nextX < nextZ) {
                x += stepX;
                nextX += intervalX;
            } else if (nextZ < nextX) {
                z += stepZ;
                nextZ += intervalZ;
            } else {
                if (visitor.visit(x + stepX, z, exit, exit) || visitor.visit(x, z + stepZ, exit, exit)) return true;
                x += stepX;
                z += stepZ;
                nextX += intervalX;
                nextZ += intervalZ;
            }
            enter = exit;
        }
    }

    private PearlEntityCollision() {}
}
