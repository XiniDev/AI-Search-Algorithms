package algorithms;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.function.Supplier;

import structures.Node;

/**
 * Implements the UCS algorithm using priority queue.
 * Expands the node with the least path cost.
 */
public class UniformCostSearch extends UninformedSearch {
    private static final double EPSILON = 1e-8;

    @Override
    protected Supplier<? extends Queue<Node>> frontierSupplier() {
        // priority queue used
        return () -> new PriorityQueue<>(getComparator());
    }

    @Override
    protected boolean shouldAdd(Node child) {
        // add if node not explored or if cost is lower than the previously explored cost of the same node
        if (explored.containsKey(child.getState())) {
            return child.getCost() < explored.get(child.getState()).getCost();
        } else {
            return child.getCost() < INF;
        }
    }

    @Override
    protected Comparator<Node> getComparator() {
        // comparator with tie breaking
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
}