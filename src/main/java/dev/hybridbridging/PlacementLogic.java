package dev.hybridbridging;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public final class PlacementLogic {
    private PlacementLogic() {}

    public static double scoreCandidate(Direction supportFace, Vec3 movementVector,
            boolean diagonalAssistance, boolean edgeAssistance, Vec3 hitPoint,
            Vec3 rayStart, Vec3 rayEnd, double tolerance) {
        double safeTolerance = Double.isFinite(tolerance) ? Math.max(0.01d, tolerance) : 0.25d;
        Vec3 horizontalMovement = new Vec3(movementVector.x, 0.0d, movementVector.z);
        Vec3 faceDirection = new Vec3(supportFace.getStepX(), 0.0d, supportFace.getStepZ());

        double alignment = 0.0d;
        if (horizontalMovement.lengthSqr() > 1.0E-6d && faceDirection.lengthSqr() > 0.0d) {
            alignment = faceDirection.dot(horizontalMovement.normalize());
        }

        double score = alignment * 40.0d;
        if (diagonalAssistance && alignment > 0.5d) score += alignment * 8.0d;
        if (edgeAssistance && alignment > 0.5d) score += alignment * 12.0d;

        double rayDistance = distanceToSegment(hitPoint, rayStart, rayEnd);
        double rayProximity = Math.max(0.0d, 1.0d - rayDistance / safeTolerance);
        return score + rayProximity * 20.0d;
    }

    /**
     * The point on one face of the block at (x, y, z) that is closest to the ray segment.
     * Distance from a point on a segment to a flat rectangle is convex, so a ternary search finds it.
     */
    public static Vec3 closestPointOnFace(int x, int y, int z, Direction face, Vec3 rayStart, Vec3 rayEnd) {
        Vec3 ray = rayEnd.subtract(rayStart);
        double low = 0.0d;
        double high = 1.0d;
        for (int i = 0; i < 48; i++) {
            double first = low + (high - low) / 3.0d;
            double second = high - (high - low) / 3.0d;
            Vec3 a = rayStart.add(ray.scale(first));
            Vec3 b = rayStart.add(ray.scale(second));
            if (a.distanceToSqr(clampToFace(a, x, y, z, face)) < b.distanceToSqr(clampToFace(b, x, y, z, face))) {
                high = second;
            } else {
                low = first;
            }
        }
        return clampToFace(rayStart.add(ray.scale((low + high) / 2.0d)), x, y, z, face);
    }

    private static Vec3 clampToFace(Vec3 point, int x, int y, int z, Direction face) {
        return new Vec3(
                clampAxis(point.x, x, face.getStepX()),
                clampAxis(point.y, y, face.getStepY()),
                clampAxis(point.z, z, face.getStepZ()));
    }

    private static double clampAxis(double value, int blockMin, int step) {
        if (step > 0) return blockMin + 1.0d;
        if (step < 0) return blockMin;
        return Math.max(blockMin, Math.min(blockMin + 1.0d, value));
    }

    public static double distanceToSegment(Vec3 point, Vec3 segmentStart, Vec3 segmentEnd) {
        Vec3 segment = segmentEnd.subtract(segmentStart);
        double lengthSquared = segment.lengthSqr();
        if (lengthSquared < 1.0E-12d) return point.distanceTo(segmentStart);
        double projection = point.subtract(segmentStart).dot(segment) / lengthSquared;
        double clampedProjection = Math.max(0.0d, Math.min(1.0d, projection));
        return point.distanceTo(segmentStart.add(segment.scale(clampedProjection)));
    }
}
