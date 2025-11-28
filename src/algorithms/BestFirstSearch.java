package algorithms;

import environment.FlightRouteProblem;
import environment.PolarCoordinate;
import structures.InformedNode;
import structures.Node;

/**
 * Implements the BestF algorithm.
 * f(n) = h(n) with heuristics from problem.
 */
public class BestFirstSearch extends InformedSearch {

    @Override
    protected Node makeNode(Node parent, PolarCoordinate state,
                            FlightRouteProblem problem) {
        InformedNode node = (InformedNode) super.makeNode(parent, state, problem);
        node.setF(node.getH());
        return node;
    }
}