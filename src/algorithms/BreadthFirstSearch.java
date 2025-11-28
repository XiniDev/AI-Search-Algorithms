package algorithms;

import java.util.LinkedList;
import java.util.Queue;
import java.util.function.Supplier;

import structures.Node;

/**
 * Implements BFS algorithm using FIFO.
 * BFS explores all neighboring nodes at the current depth level before the next depth level.
 * It can only visit unexplored states.
 */
public class BreadthFirstSearch extends UninformedSearch {

    @Override
    protected Supplier<? extends Queue<Node>> frontierSupplier() {
        // FIFO linked list (queue) used
        return LinkedList::new;
    }

}