package com.redstonedev.thehiddentree.event;

import com.redstonedev.thehiddentree.TheHiddenTree;
import com.redstonedev.thehiddentree.entity.KillerTreeEntity;
import com.redstonedev.thehiddentree.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Handles the oak-tree disguise. When a Killer Tree "spawns", a fake oak tree is placed near
 * the player. If the player gets too close OR one of its blocks is broken/altered, the fake
 * tree vanishes and the real Killer Tree appears in its place, already hostile.
 */
public final class FakeTreeManager {
    private FakeTreeManager() {}

    private static final List<FakeTree> ACTIVE = new ArrayList<>();
    private static final double TRIGGER_DISTANCE = 3.0D;

    private static final class FakeTree {
        final UUID dimId;
        final ServerLevel level;
        final BlockPos base;          // bottom log position
        final List<BlockPos> blocks;  // every block we placed
        final List<BlockState> states;// expected state at each block (parallel to blocks)
        final UUID targetPlayer;
        int ageTicks = 0;

        FakeTree(ServerLevel level, BlockPos base, List<BlockPos> blocks, List<BlockState> states, UUID target) {
            this.dimId = UUID.randomUUID();
            this.level = level;
            this.base = base;
            this.blocks = blocks;
            this.states = states;
            this.targetPlayer = target;
        }
    }

    /** Build a small oak tree at a valid surface spot near the player. Returns true on success. */
    public static boolean placeNearPlayer(ServerLevel level, ServerPlayer player) {
        BlockPos spot = pickSurfaceSpot(level, player);
        if (spot == null) return false;

        List<BlockPos> blocks = new ArrayList<>();
        List<BlockState> states = new ArrayList<>();

        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState();

        // Trunk: 5 logs.
        int trunkHeight = 5;
        for (int i = 0; i < trunkHeight; i++) {
            BlockPos p = spot.above(i);
            blocks.add(p); states.add(log);
        }
        // Canopy: 3x3 around the top two layers + a cap.
        int topY = trunkHeight - 1;
        for (int dy = topY - 1; dy <= topY + 1; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0 && dy < topY + 1) continue; // keep trunk clear
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) continue; // round the corners
                    BlockPos p = spot.offset(dx, dy, dz);
                    if (level.getBlockState(p).isAir()) {
                        blocks.add(p); states.add(leaves);
                    }
                }
            }
        }
        // Cap leaf
        BlockPos cap = spot.above(trunkHeight);
        if (level.getBlockState(cap).isAir()) { blocks.add(cap); states.add(leaves); }

        // Place them.
        for (int i = 0; i < blocks.size(); i++) {
            level.setBlock(blocks.get(i), states.get(i), 3);
        }

        ACTIVE.add(new FakeTree(level, spot, blocks, states, player.getUUID()));
        TheHiddenTree.LOGGER.debug("Placed fake oak tree near {} at {}", player.getName().getString(), spot);
        return true;
    }

    private static BlockPos pickSurfaceSpot(ServerLevel level, ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        java.util.Random rng = new java.util.Random();
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2.0;
            double dist = 8 + rng.nextInt(8); // 8-16 blocks away
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * dist);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            BlockPos candidate = new BlockPos(x, y, z);
            // Need ground below and open air above for the trunk.
            if (!level.getBlockState(candidate.below()).isAir()
                    && level.getBlockState(candidate).isAir()
                    && level.getBlockState(candidate.above(2)).isAir()) {
                return candidate;
            }
        }
        return null;
    }

    /** Called every server tick from ForgeEvents. */
    public static void tick() {
        if (ACTIVE.isEmpty()) return;
        java.util.Iterator<FakeTree> it = ACTIVE.iterator();
        while (it.hasNext()) {
            FakeTree tree = it.next();
            tree.ageTicks++;

            // Expire after 5 minutes if never triggered.
            if (tree.ageTicks > 6000) {
                removeBlocks(tree);
                it.remove();
                continue;
            }

            ServerPlayer player = tree.level.getServer().getPlayerList().getPlayer(tree.targetPlayer);

            boolean trigger = false;

            // Trigger 1: a tracked block no longer matches what we placed (broken/changed).
            for (int i = 0; i < tree.blocks.size(); i++) {
                BlockState now = tree.level.getBlockState(tree.blocks.get(i));
                if (now.getBlock() != tree.states.get(i).getBlock()) {
                    trigger = true;
                    break;
                }
            }

            // Trigger 2: any player within TRIGGER_DISTANCE of the trunk.
            if (!trigger) {
                net.minecraft.world.phys.Vec3 c = new net.minecraft.world.phys.Vec3(
                        tree.base.getX() + 0.5, tree.base.getY() + 1, tree.base.getZ() + 0.5);
                if (player != null && player.position().distanceTo(c) <= TRIGGER_DISTANCE) {
                    trigger = true;
                } else {
                    // also check any nearby player, not only the target
                    net.minecraft.world.entity.player.Player nearest =
                            tree.level.getNearestPlayer(c.x, c.y, c.z, TRIGGER_DISTANCE, false);
                    if (nearest != null) trigger = true;
                }
            }

            if (trigger) {
                reveal(tree);
                it.remove();
            }
        }
    }

    private static void removeBlocks(FakeTree tree) {
        for (int i = 0; i < tree.blocks.size(); i++) {
            BlockState now = tree.level.getBlockState(tree.blocks.get(i));
            // Only clear blocks that are still ours (don't delete player-placed stuff).
            if (now.getBlock() == tree.states.get(i).getBlock()) {
                tree.level.setBlock(tree.blocks.get(i), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private static void reveal(FakeTree tree) {
        removeBlocks(tree);
        ServerLevel level = tree.level;
        KillerTreeEntity killer = ModEntities.KILLER_TREE.get().create(level);
        if (killer == null) return;
        killer.moveTo(tree.base.getX() + 0.5, tree.base.getY(), tree.base.getZ() + 0.5,
                level.getRandom().nextFloat() * 360F, 0);
        killer.finalizeSpawn(level, level.getCurrentDifficultyAt(tree.base),
                MobSpawnType.EVENT, null, null);
        level.addFreshEntity(killer);
        TheHiddenTree.LOGGER.debug("Fake tree revealed - Killer Tree spawned at {}", tree.base);
    }
}
