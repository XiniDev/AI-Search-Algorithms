package algorithms;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.function.Supplier;

import environment.PolarCoordinate;
import structures.Node;

/**
 * Implements DFS algorithm using LIFO.
 * DFS explores as deep as possible along each branch before backtracking.
 * It can only visit unexplored states.
 */
public class DepthFirstSearch extends UninformedSearch {
    @Override
    protected Supplier<? extends Queue<Node>> frontierSupplier() {
        // LIFO queue used
        return () -> Collections.asLifoQueue(new ArrayDeque<>());
    }

    @Override
    protected List<PolarCoordinate> getOrderedSuccStates(List<PolarCoordinate> succStates) {
        // reverse order for succession
        List<PolarCoordinate> rev = new ArrayList<>(succStates);
        Collections.reverse(rev);
        return rev;
    }
}