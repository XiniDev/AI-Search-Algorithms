package algorithms;

import structures.InformedNode;
import structures.Node;

/**
 * Implements the A* algorithm.
 * f(n) = g(n) + h(n) with heuristics from problem.
 */
public class AStarSearch extends InformedSearch {

    @Override
    protected boolean shouldAdd(Node child) {
        // compares best g cost
        if (explored.containsKey(child.getState())) {
            return ((InformedNode) child).getG() < ((InformedNode) explored.get(child.getState())).getG();
        } else {
            return ((InformedNode) child).getG() < INF;
        }
    }
}