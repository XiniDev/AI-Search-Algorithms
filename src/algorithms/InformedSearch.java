package algorithms;

import java.util.Comparator;
import java.util.Queue;
import java.util.PriorityQueue;
import java.util.function.Supplier;
import environment.PolarCoordinate;
import environment.FlightRouteProblem;
import structures.InformedNode;
import structures.Node;

/**
 * Abstract class for informed search algorithms.
 * Used for BestF, AStar, SMAStar.
 * Can do bidirectional search.
 */
public abstract class InformedSearch extends UninformedSearch {
    private static final double EPSILON = 1e-8;

    @Override
    protected Supplier<? extends Queue<Node>> frontierSupplier() {
        // always use priority queue
        return () -> new PriorityQueue<>(getComparator());
    }

    @Override
    protected Node makeNode(Node parent, PolarCoordinate state,
                            FlightRouteProblem problem) {
        // make node with g and h cost now
        double g = 0.0;
        if (parent != null) {
            g = ((InformedNode) parent).getG() + problem.getStepCost(parent.getState(), state);
        }
        double h = problem.getHeuristic(state);
        return new InformedNode(state, parent, g, h, 0);
    }

    @Override
    protected double checkRepeatCost(Node node) {
        // use g cost for inserting to check repeat
        return ((InformedNode) node).getG();
    }

    @Override
    protected Comparator<Node> getComparator() {
        // fixed comparator for all informed
        return (a, b) -> {
            int cmp = 0;
            if (a.getCost() + EPSILON < b.getCost()) cmp = -1;
            if (a.getCost() > b.getCost() + EPSILON) cmp = 1;
            if (cmp != 0) return cmp;
            if (getTieBreaking()) {
                return a.getState().compareTo(b.getState());
            } else {
                return Long.compare(b.getSeqNum(), a.getSeqNum());
            }
        };
    }

    @Override
    protected String snapshot(Queue<Node> frontier) {
        // snapshot includes the cost too
        return SearchUtils.formatWithMetric(
            getFrontierView(frontier),
            getComparator(),
            node -> node.getState().toString(),
            node -> node.getCost()
        );
    }

    @Override
    protected double getFinalCost(Node foundGoal) {
        // uses g cost for the final cost
        return ((InformedNode) foundGoal).getG();
    }
}
