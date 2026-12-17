package dev.hybridbridging;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Picks the block face to click when the crosshair misses every block. */
public final class FallbackPlacement {
    private FallbackPlacement() {}

    public static BlockHitResult find(Minecraft client) {
        LocalPlayer player = client.player;
        BridgingConfig config = BridgingConfig.get();
        if (!config.enabled || player == null || client.level == null || client.gameMode == null) return null;
        if (client.hitResult == null || client.hitResult.getType() != HitResult.Type.MISS) return null;
        if (client.gameMode.isDestroying() || player.isHandsBusy()
                || player.isSpectator() || !player.isAlive()) return null;

        // A non-block item in the main hand would be used on the support block (hoe, shovel, ...).
        InteractionHand hand = InteractionHand.MAIN_HAND;
        if (player.getMainHandItem().isEmpty()) hand = InteractionHand.OFF_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) return null;

        return search(client, player, client.level, hand, stack, blockItem, config);
    }

    private static BlockHitResult search(Minecraft client, LocalPlayer player, Level level,
            InteractionHand hand, ItemStack stack, BlockItem blockItem, BridgingConfig config) {
        double reach = Reach.of(client);
        Vec3 rayStart = player.getEyePosition();
        Vec3 rayEnd = rayStart.add(player.getViewVector(1.0f).scale(reach));
        BlockPos feet = player.blockPosition();
        Direction facing = player.getDirection();

        Vec3 movement = new Vec3(player.getDeltaMovement().x, 0.0d, player.getDeltaMovement().z);
        if (movement.lengthSqr() < 1.0E-4d) {
            movement = new Vec3(facing.getStepX(), 0.0d, facing.getStepZ());
        }
        Vec3 normalized = movement.normalize();
        boolean diagonal = config.diagonalAssistance
                && Math.abs(normalized.x) > 0.2d && Math.abs(normalized.z) > 0.2d;
        boolean edge = config.edgeAssistance
                && BridgingDetection.shouldUseEdgeAssistance(player, level, feet, facing);

        AABB playerBounds = player.getBoundingBox();
        BlockPos origin = feet.below();
        int radius = config.fallbackSearchRadius;
        BlockHitResult best = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (BlockPos supportPos : BlockPos.betweenClosed(origin.offset(-radius, -radius, -radius),
                origin.offset(radius, radius, radius))) {
            BlockState supportState = level.getBlockState(supportPos);
            if (supportState.isAir() || isInteractive(player, level, supportPos, supportState)) continue;

            for (Direction face : Direction.values()) {
                BlockPos placePos = supportPos.relative(face);
                // Bridging only: never build at or above the height of the player's feet.
                if (placePos.getY() >= feet.getY()) continue;
                if (!supportState.isFaceSturdy(level, supportPos, face)) continue;
                if (!level.getBlockState(placePos).canBeReplaced()) continue;
                if (playerBounds.intersects(new AABB(placePos.getX(), placePos.getY(), placePos.getZ(),
                        placePos.getX() + 1.0d, placePos.getY() + 1.0d, placePos.getZ() + 1.0d))) continue;

                Vec3 hitPoint = PlacementLogic.closestPointOnFace(supportPos.getX(), supportPos.getY(),
                        supportPos.getZ(), face, rayStart, rayEnd);
                double rayDistance = PlacementLogic.distanceToSegment(hitPoint, rayStart, rayEnd);
                if (rayDistance > config.placementTolerance
                        || hitPoint.distanceToSqr(rayStart) > reach * reach) continue;

                BlockHitResult hit = new BlockHitResult(hitPoint, face, supportPos.immutable(), false);
                BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
                if (!context.canPlace() || !context.getClickedPos().equals(placePos)
                        || blockItem.getBlock().getStateForPlacement(context) == null) continue;

                double score = PlacementLogic.scoreCandidate(face, movement, diagonal, edge, hitPoint,
                        rayStart, rayEnd, config.placementTolerance);
                if (score > bestScore) {
                    bestScore = score;
                    best = hit;
                }
            }
        }
        return best;
    }

    /** Clicking these without sneaking would open or change them instead of placing against them. */
    private static boolean isInteractive(LocalPlayer player, Level level, BlockPos pos, BlockState state) {
        if (player.isSecondaryUseActive()) return false;
        return state.hasBlockEntity() || state.getMenuProvider(level, pos) != null
                || state.getBlock() instanceof NoteBlock;
    }
}
