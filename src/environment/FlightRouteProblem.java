package environment;

import java.util.ArrayList;
import java.util.List;

/**
 * FlightRouteProblem models the problem on a polar grid.
 * Start and goal are polar coordinates (form - d:angle, e.g. 4:45).
 * Polar coordinates have a range of d in [0..N-1], and angle in {0,45,…,315}.
 * Generates successors in the four directions (N, E, S, W).
 * Cannot go to d = 0.
 * Step costs: moving between parallels = 1.0, moving along a parallel = (2*π*d)/8.
 * Heuristic: Euclidian distance in Cartesian coords.
 */
public class FlightRouteProblem {
    private final int N;
    private final PolarCoordinate start;
    private final PolarCoordinate goal;

    // precompute the goal for faster heuristic
    private final double goalX, goalY;

    /**
     * Constructs a new FlightRouteProblem with the grid size, start, and goal.
     *
     * @param N                         the number of parallels (grid size), must be greater than 1.
     * @param start                     the starting polar coordinate.
     * @param goal                      the goal polar coordinate.
     * @throws IllegalArgumentException if N ≤ 1 or if start/goal distance d ≥ N.
     */
    public FlightRouteProblem(int N, PolarCoordinate start, PolarCoordinate goal) throws IllegalArgumentException {
        // exceptions for N
        if (N <= 1) {
            throw new IllegalArgumentException("N must be > 1");
        }
        if (start.getD() >= N || goal.getD() >= N) {
            throw new IllegalArgumentException("Start/goal d must be < N");
        }

        this.N = N;
        this.start = start;
        this.goal = goal;
        double thetaG = Math.toRadians(goal.getAngle());
        this.goalX = goal.getD() * Math.cos(thetaG);
        this.goalY = goal.getD() * Math.sin(thetaG);
    }

    /**
     * Gets the starting polar coordinate.
     * 
     * @return the start state.
     * */
    public PolarCoordinate getStart() {
        return start;
    }

    /**
     * Gets the goal polar coordinate.
     * 
     * @return the goal state.
     * */
    public PolarCoordinate getGoal() {
        return goal;
    }

    /**
     * Checks if polar coordinate is goal.
     * 
     * @param s     the polar coordinate being checked.
     * @return      true if s equals the goal.
     * */
    public boolean isGoal(PolarCoordinate s) {
        return s.equals(goal);
    }

    /**
     * Get successors of a polar coordinate (neighbors).
     * This is generated in the order: [N, E, S, W].
     * Never generates any state with d == 0.
     * 
     * @param s     the polar coordinate being checked.
     * @return      a list of valid successor coordinates.
     */
    public List<PolarCoordinate> getSuccessors(PolarCoordinate s) {
        List<PolarCoordinate> succ = new ArrayList<>(4);

        int d = s.getD();
        int angle = s.getAngle();

        // N: d --> d-1, skip if that would be 0
        if (d > 1) {
            succ.add(new PolarCoordinate(d - 1, angle));
        }

        // E: angle + 45 mod 360, only if d > 0
        if (d > 0) {
            int aE = (angle + 45) % 360;
            succ.add(new PolarCoordinate(d, aE));
        }

        // S: d --> d+1, but not beyond N-1
        if (d < N - 1) {
            succ.add(new PolarCoordinate(d + 1, angle));
        }

        // W: angle - 45 mod 360, only if d > 0
        if (d > 0) {
            int aW = (angle + 360 - 45) % 360;
            succ.add(new PolarCoordinate(d, aW));
        }

        return succ;
    }

    /**
     * Get the step cost of two polar coordinates (u and v must be direct neighbors).
     * If d changes the cost is 1.0, otherwise the cost is (2*π*d)/8.
     * 
     * @param u     one polar coordinate
     * @param v     the other polar coordinate
     * @return      the cost of moving from u to v.
     */
    public double getStepCost(PolarCoordinate u, PolarCoordinate v) {
        if (u.getD() != v.getD()) {
            return 1.0;
        } else {
            // moving along the same parallel
            double d = u.getD();
            return 2.0 * Math.PI * d / 8.0;
        }
    }

    /**
     * Gets the Euclidean distance heuristic from s to goal (in the plane).
     * 
     * @param s     the polar coordinate being checked.
     * @return      The Euclidian distance heuristic.
     */
    public double getHeuristic(PolarCoordinate s) {
        double theta = Math.toRadians(s.getAngle());
        double x = s.getD() * Math.cos(theta);
        double y = s.getD() * Math.sin(theta);
        double dx = goalX - x;
        double dy = goalY - y;
        return Math.hypot(dx, dy);
    }

    /**
     * Gets the size N (number of parallels / planets).
     * This is also the memory bound for SMA* Search.
     * 
     * @return the number of parallels.
     */
    public int getSize() {
        return N;
    }
}
