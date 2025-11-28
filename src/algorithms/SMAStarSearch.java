package algorithms;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.stream.Collectors;

import environment.FlightRouteProblem;
import environment.PolarCoordinate;
import structures.Node;
import structures.SMANode;

/**
 * Implements the SMA* algorithm.
 * f(n) = g(n) + h(n) with heuristics from problem.
 * Pretty much same as A* but it is bounded by memory.
 * Frontier actually includes the traversed nodes as well, is separated by the leaf nodes.
 */
public class SMAStarSearch extends InformedSearch {

    int memoryBound = 0;

    Comparator<Node> bestComparator = getComparator();
    Comparator<Node> worstComparator = getComparator().reversed();

    @Override
    protected void setParameters(FlightRouteProblem problem) {
        memoryBound = problem.getSize();
    }

    @Override
    protected Node pollFrontier(Queue<Node> frontier) {
        // does not poll!
        // uses leaves for peeking the frontier (has own shrinking mechanism so no need to poll)
        PriorityQueue<Node> onlyLeaves = frontier.stream()
                                                 .filter(fn -> ((SMANode) fn).isLeaf())
                                                 .collect(Collectors.toCollection(() -> new PriorityQueue<>(bestComparator)));
        return onlyLeaves.peek();
    }

    @Override
    protected Node makeNode(Node parent, PolarCoordinate state,
                          FlightRouteProblem problem) {
        // follows the make node pseudocode
        SMANode p = (SMANode) parent;

        double g = 0.0;
        int depth = 1;

        if (p != null) {
            depth = depth + p.getDepth();
            g = p.getG() + problem.getStepCost(parent.getState(), state);
        }

        double h = problem.getHeuristic(state);

        SMANode n = new SMANode(state, parent, g, h, depth, 0);

        if (p != null) {
            p.addChildren(n);
        }

        n.nullForgotten();
        n.setLeaf(false);

        return n;
    }

    @Override
    protected Node processExpandAndInsert(Node node,
                                         FlightRouteProblem problem,
                                         Queue<Node> frontier) {
        // follows the process expand insert pseudocode
        SMANode n = (SMANode) node;
        List<Node> succList;
        if (n.getForgotten() == null) {
            // expand n
            succList = new ArrayList<>();
            for (PolarCoordinate succState : problem.getSuccessors(n.getState())) {
                Node child = makeNode(n, succState, problem);
                succList.add(child);
            }
        } else {
            succList = new ArrayList<>(n.getForgotten());
        }

        for (Node c : succList) {
            SMANode child = (SMANode) c;
            if (n.getForgotten() != null) {
                n.removeForgotten(child);
            } else {
                // infinite-f at depth == memoryBound
                if (!problem.isGoal(child.getState()) && child.getDepth() == memoryBound) {
                    child.setCost(INF);
                }
            }
            insertNode(frontier, child);
            // mark for bidirectional
            markAdded(child);
            if (isBidirectional() && isMeeting(child)) {
                return child;
            }
        }
        return null;
    }

    @Override
    protected void insertNode(Queue<Node> frontier, Node node) {
        // follows the insert node pseudocode
        super.insertNode(frontier, node);

        SMANode n = (SMANode) node;
        n.setLeaf(true);

        SMANode parent = (SMANode) n.getParent();
        if (parent != null) {
            parent.setLeaf(false);
        }
    }

    @Override 
    protected void shrinkFrontier(Queue<Node> frontier) {
        // follows the shrink frontier pseudocode
        while (frontier.size() > memoryBound) {
            Node worst = getWorstLeaf(frontier);
            removeNode(frontier, worst);
        }
    }

    @Override
    protected void removeNode(Queue<Node> frontier, Node node) {
        // follows the remove node pseudocode
        super.removeNode(frontier, node);
        SMANode n = (SMANode) node;
        n.setLeaf(false);
        if (n.getParent() == null) {
            return;
        }

        SMANode parent = (SMANode) n.getParent();
        if (parent.getForgotten() == null) {
            parent.resetForgotten();
        }
        parent.addForgotten(n);

        // backup parent's f to min of forgotten
        double minF = INF;
        for (Node fn : parent.getForgotten()) minF = Math.min(minF, fn.getCost());
        parent.setCost(minF);

        if (!hasDescendentsOnSearchTree(frontier, parent)) {
            parent.setLeaf(true);;
        }
    }

    private Node getWorstLeaf(Queue<Node> frontier) {
        Node worst = null;
        for (Node n : frontier) {
            SMANode node = (SMANode) n;
            if (node.isLeaf() && (worst == null || worstComparator.compare(node, worst) < 0)) {
                worst = node;
            }
        }
        return worst;
    }

    private boolean hasDescendentsOnSearchTree(Queue<Node> frontier, SMANode node) {
        if (frontier == null || node == null || node.getChildren() == null) {
            return false;
        }

        for (Node child : node.getChildren()) {
            if (frontier.contains(child)) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected Collection<Node> getFrontierView(Queue<Node> frontier) {
        // uses the leaves for frontier view
        return frontier.stream()
                       .filter(fn -> ((SMANode) fn).isLeaf())
                       .collect(Collectors.toCollection(() -> new PriorityQueue<>(bestComparator)));
    }
}