package dev.hybridbridging;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class BridgingDetection {
    private static final double MAX_EDGE_LOOK_DISTANCE = 2.5d;
    private static final double MAX_LATERAL_DISTANCE = 0.75d;

    private BridgingDetection() {}

    public static boolean shouldUseEdgeAssistance(Player player, Level level, BlockPos feetPos, Direction facing) {
        if (player == null || level == null || feetPos == null || facing == null) return false;
        if (!player.onGround() && !player.isShiftKeyDown()) return false;

        BlockPos supportAhead = feetPos.below().relative(facing);
        BlockState supportState = level.getBlockState(supportAhead);
        if (!supportState.getCollisionShape(level, supportAhead).isEmpty()) return false;

        Vec3 forward = new Vec3(facing.getStepX(), 0.0d, facing.getStepZ());
        Vec3 toGap = Vec3.atCenterOf(supportAhead).subtract(player.position());
        Vec3 horizontalToGap = new Vec3(toGap.x, 0.0d, toGap.z);
        double forwardDistance = horizontalToGap.dot(forward);
        double lateralDistance = horizontalToGap.subtract(forward.scale(forwardDistance)).length();

        return forwardDistance > 0.0d && forwardDistance <= MAX_EDGE_LOOK_DISTANCE
                && lateralDistance <= MAX_LATERAL_DISTANCE;
    }
}
