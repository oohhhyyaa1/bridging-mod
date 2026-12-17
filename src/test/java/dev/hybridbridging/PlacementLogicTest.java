package dev.hybridbridging;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlacementLogicTest {
    private static final Vec3 RAY_START = Vec3.ZERO;
    private static final Vec3 RAY_END = new Vec3(4.5d, 0.0d, 0.0d);

    @Test
    void prefersForwardPlacementOverTopPlacement() {
        Vec3 movement = new Vec3(1.0d, 0.0d, 0.0d);
        Vec3 point = new Vec3(2.0d, 0.0d, 0.0d);
        double forward = PlacementLogic.scoreCandidate(Direction.EAST, movement, false, false,
                point, RAY_START, RAY_END, 0.25d);
        double top = PlacementLogic.scoreCandidate(Direction.UP, movement, false, false,
                point, RAY_START, RAY_END, 0.25d);
        assertTrue(forward > top);
    }

    @Test
    void diagonalMovementPrefersBetterAlignedFace() {
        Vec3 movement = new Vec3(1.0d, 0.0d, 0.2d);
        Vec3 point = new Vec3(2.0d, 0.0d, 0.0d);
        double east = PlacementLogic.scoreCandidate(Direction.EAST, movement, true, false,
                point, RAY_START, RAY_END, 0.25d);
        double south = PlacementLogic.scoreCandidate(Direction.SOUTH, movement, true, false,
                point, RAY_START, RAY_END, 0.25d);
        assertTrue(east > south);
    }

    @Test
    void edgeAssistanceOnlyBoostsForwardAlignedFaces() {
        Vec3 movement = new Vec3(1.0d, 0.0d, 0.0d);
        Vec3 point = new Vec3(2.0d, 0.0d, 0.0d);
        double forwardBase = PlacementLogic.scoreCandidate(Direction.EAST, movement, false, false,
                point, RAY_START, RAY_END, 0.25d);
        double forwardEdge = PlacementLogic.scoreCandidate(Direction.EAST, movement, false, true,
                point, RAY_START, RAY_END, 0.25d);
        double sideBase = PlacementLogic.scoreCandidate(Direction.NORTH, movement, false, false,
                point, RAY_START, RAY_END, 0.25d);
        double sideEdge = PlacementLogic.scoreCandidate(Direction.NORTH, movement, false, true,
                point, RAY_START, RAY_END, 0.25d);
        assertTrue(forwardEdge > forwardBase);
        assertEquals(sideBase, sideEdge, 1.0E-6d);
    }

    @Test
    void distanceUsesClosestPointOnRaySegment() {
        assertEquals(3.0d, PlacementLogic.distanceToSegment(
                new Vec3(2.0d, 3.0d, 0.0d), RAY_START, RAY_END), 1.0E-6d);
    }

    @Test
    void pointsBeyondRayEndAreMeasuredFromEndpoint() {
        assertEquals(1.5d, PlacementLogic.distanceToSegment(
                new Vec3(6.0d, 0.0d, 0.0d), RAY_START, RAY_END), 1.0E-6d);
    }

    @Test
    void degenerateSegmentUsesDistanceFromItsSinglePoint() {
        assertEquals(3.0d, PlacementLogic.distanceToSegment(
                new Vec3(1.0d, 2.0d, 2.0d), Vec3.ZERO, Vec3.ZERO), 1.0E-6d);
    }

    @Test
    void closestFacePointIsWhereTheRayPassesTheFace() {
        Vec3 point = PlacementLogic.closestPointOnFace(0, 0, 0, Direction.EAST,
                new Vec3(1.5d, 3.0d, 0.5d), new Vec3(1.5d, -3.0d, 0.5d));
        assertEquals(1.0d, point.x, 1.0E-6d);
        assertEquals(0.5d, point.z, 1.0E-6d);
        assertEquals(0.5d, PlacementLogic.distanceToSegment(point,
                new Vec3(1.5d, 3.0d, 0.5d), new Vec3(1.5d, -3.0d, 0.5d)), 1.0E-6d);
    }

    @Test
    void closestFacePointStaysInsideTheFace() {
        Vec3 point = PlacementLogic.closestPointOnFace(0, 0, 0, Direction.UP,
                new Vec3(3.0d, 2.0d, 0.5d), new Vec3(3.0d, 1.5d, 0.5d));
        assertEquals(1.0d, point.x, 1.0E-6d);
        assertEquals(1.0d, point.y, 1.0E-6d);
    }
}
