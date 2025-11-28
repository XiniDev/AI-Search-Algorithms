package algorithms;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Supplier;

import environment.FlightRouteProblem;
import environment.PolarCoordinate;
import structures.Node;

/**
 * Abstract class for uninformed search algorithms. 
 * Used for BFS, DFS, UCS.
 * Can do bidirectional search.
 */
public abstract class UninformedSearch implements SearchAlgorithm {
    private boolean tieBreaking = true;
    private long numNode = 0L;
    public static final double INF = 10000.0;

    protected Map<PolarCoordinate, Node> explored = new HashMap<>();

    private boolean isBidirectional = false;

    private final Map<PolarCoordinate, Node> exploredF = new HashMap<>();
    private final Map<PolarCoordinate, Node> exploredB = new HashMap<>();

    // for bidirectional
    private boolean isExpandForward = false;

    /**
     * Abstract method for deciding the type of frontier used in search.
     * Depends on algorithm, but must be implemented for each algorithm.
     *
     * @return a supplier of the frontier queue.
     */
    protected abstract Supplier<? extends Queue<Node>> frontierSupplier();

    /**
     * Determines if a child node should be added to the frontier.
     *
     * @param   child the child node.
     * @return  true if the child node should be added, false otherwise.
     */
    protected boolean shouldAdd(Node child) {
        return !explored.keySet().contains(child.getState());
    }

    /**
     * Marks a child node as added to the explored map.
     *
     * @param child the child node.
     */
    protected void markAdded(Node child) {
        explored.put(child.getState(), child);
    }

    /**
     * Sets parameters related to the problem.
     * 
     * @param problem the flight route problem.
     */
    protected void setParameters(FlightRouteProblem problem) {
        return;
    }

    /**
     * Polls the node from the frontier.
     *
     * @param   frontier the frontier.
     * @return  the node polled from the frontier.
     */
    protected Node pollFrontier(Queue<Node> frontier) {
        return frontier.poll();
    }

    /**
     * Creates a new node based on the parent, state, and the problem.
     *
     * @param parent    the parent node.
     * @param state     the state of the new node.
     * @param problem   the flight route problem.
     * @return          a new node.
     */
    protected Node makeNode(Node parent, PolarCoordinate state,
                            FlightRouteProblem problem) {
        double cost = 0.0;
        if (parent != null) {
            cost = parent.getCost() + problem.getStepCost(parent.getState(), state);
        }
        return new Node(state, parent, cost, 0);
    }

    /**
     * Expands the current node, processes its successors, and inserts them into the frontier.
     * 
     * @param node      the current node to expand.
     * @param problem   the flight route problem.
     * @param frontier  the frontier.
     * @return          the meeting node if found in bidirectional search, null otherwise.
     */
    protected Node processExpandAndInsert(Node node, FlightRouteProblem problem, Queue<Node> frontier) {
        List<PolarCoordinate> successors = problem.getSuccessors(node.getState());
        if (getTieBreaking()) Collections.sort(successors);

        List<PolarCoordinate> ordered = getOrderedSuccStates(successors);
        for (PolarCoordinate succ : ordered) {
            Node child = makeNode(node, succ, problem);
            if (shouldAdd(child)) {
                insertNode(frontier, child);
                markAdded(child);
                if (isBidirectional() && isMeeting(child)) {
                    return child;
                }
            }
        }

        return null;
    }

    /**
     * Inserts a node into the frontier
     * Handles duplicates and cost comparisons.
     *
     * @param frontier  the frontier.
     * @param node      the node to insert.
     */
    protected void insertNode(Queue<Node> frontier, Node node) {
        for (Node m : new ArrayList<>(frontier)) {
            if (m.getState().equals(node.getState())) {
                if (checkRepeatCost(m) > checkRepeatCost(node)) {
                    frontier.remove(m);
                    break;
                } else {
                    return;
                }
            }
        }

        node.setSeqNum(numNode++);
        frontier.add(node);
    }

    /**
     * Shrinks the frontier if needed.
     * For SMA* Search.
     *
     * @param frontier the frontier.
     */
    protected void shrinkFrontier(Queue<Node> frontier) {
        return;
    }

    /**
     * Removes a node from the frontier.
     *
     * @param frontier  the frontier.
     * @param node      the node to remove.
     */
    protected void removeNode(Queue<Node> frontier, Node node) {
        frontier.remove(node);
    }

    /**
     * Checks the cost of a repeated node.
     *
     * @param node  the node to check.
     * @return      the cost of the node.
     */
    protected double checkRepeatCost(Node node) {
        return node.getCost();
    }

    /**
     * Allows subclasses to reorder successors before adding them to the frontier.
     * This depends on the algorithm used.
     *
     * @param succStates    the list of successor states.
     * @return              the ordered list of successor states.
     */
    protected List<PolarCoordinate> getOrderedSuccStates(List<PolarCoordinate> succStates) {
        return succStates;
    }

    /**
     * Gets the view of the frontier to be displayed
     * Default is all nodes in the frontier.
     *
     * @param frontier  the frontier.
     * @return          the collection of nodes to be displayed.
     */
    protected Collection<Node> getFrontierView(Queue<Node> frontier) {
        return frontier;
    }

    /**
     * Sets the comparator used to sort the nodes in the frontier.
     *
     * @return the comparator.
     */
    protected Comparator<Node> getComparator() {
        return null;
    }

    /**
     * Takes a snapshot of the current frontier for printing.
     * Also used for comparison to previous snapshot.
     *
     * @param frontier  the frontier.
     * @return          a string representation of the frontier.
     */
    protected String snapshot(Queue<Node> frontier) {
        return SearchUtils.format(
            getFrontierView(frontier),
            getComparator(),
            node -> node.getState().toString()
        );
    }

    /**
     * Calculates the final cost based on the goal node.
     *
     * @param foundGoal     the goal node.
     * @return              the final cost to reach the goal.
     */
    protected double getFinalCost(Node foundGoal) {
        return foundGoal.getCost();
    }

    // Bidirectional Search Methods

    /**
     * Sets the explored map to either the forward or backward explored map for bidirectional search.
     */
    protected void setOtherForward() {
        explored = isExpandForward() ? exploredF : exploredB;
    }

    /**
     * Gets the meeting node from the other direction in bidirectional search.
     *
     * @param meeting   the meeting node.
     * @return          the meeting node from the other direction.
     */
    protected Node getOtherMeeting(Node meeting) {
        return isExpandForward() ? exploredB.get(meeting.getState()) : exploredF.get(meeting.getState());
    }

    /**
     * Checks if the current child node is meeting the other search direction in bidirectional search.
     *
     * @param child     the child node.
     * @return          true if the child node meets the other direction, false otherwise.
     */
    protected boolean isMeeting(Node child) {
        if (isExpandForward()) {
            return exploredB.containsKey(child.getState());
        } else {
            return exploredF.containsKey(child.getState());
        }
    }

    @Override
    public SearchResult search(FlightRouteProblem problem) {
        setParameters(problem);
        List<String> frontierSteps = new ArrayList<>();
        Queue<Node> frontier = frontierSupplier().get();

        // initialise root node
        Node root = makeNode(null, problem.getStart(), problem);
        insertNode(frontier, root);
        markAdded(root);

        int nodesExpanded = 0;
        Node foundGoal = null;

        String prevSnapshot = null;

        // search loop
        while (!frontier.isEmpty()) {
            nodesExpanded++;
            String snap = snapshot(frontier);
            System.out.println(snap);
            frontierSteps.add(snap);
            if (snap.equals(prevSnapshot)) {
                break;
            }

            Node node = pollFrontier(frontier);

            // Check goal
            if (problem.isGoal(node.getState())) {
                foundGoal = node;
                break;
            }

            if (node.getCost() == INF) {
                break;
            }

            // Update snapshot
            prevSnapshot = snap;

            // expand and insert successors
            processExpandAndInsert(node, problem, frontier);

            // shrink frontier if needed
            shrinkFrontier(frontier);
        }

        // reconstruct result
        boolean success = (foundGoal != null);
        List<PolarCoordinate> path = new ArrayList<>();
        double finalCost = 0.0;
        if (success) {
            for (Node n = foundGoal; n != null; n = n.getParent()) {
                path.add(n.getState());
            }
            Collections.reverse(path);
            finalCost = getFinalCost(foundGoal);
        }

        return new SearchResult(frontierSteps, success, path, finalCost, nodesExpanded);
    }

    @Override
    public SearchResult bidirectionalSearch(FlightRouteProblem problem) {
        setBidirectional(true);
        setParameters(problem);
        List<String> frontierSteps = new ArrayList<>();
        Queue<Node> frontierF = frontierSupplier().get();
        Queue<Node> frontierB = frontierSupplier().get();

        // initialise root node
        Node rootF = makeNode(null, problem.getStart(), problem);
        Node rootB = makeNode(null, problem.getGoal(), problem);
        insertNode(frontierF, rootF);
        insertNode(frontierB, rootB);
        markAdded(rootF);
        markAdded(rootB);

        int nodesExpanded = 0;
        Node meeting = null;

        String prevSnapshot = null;

        // search loop
        while (!frontierF.isEmpty() && !frontierB.isEmpty()) {
            // Expand the smaller frontier to balance search
            setExpandForward(frontierF.size() <= frontierB.size());
            Queue<Node> frontier = isExpandForward() ? frontierF : frontierB;
            setOtherForward();

            nodesExpanded++;
            String snap = snapshot(frontierF) + "|" + snapshot(frontierB);
            frontierSteps.add(snap);
            if (snap.equals(prevSnapshot)) {
                break;
            }

            Node node = pollFrontier(frontier);

            if (node.getCost() == INF) {
                break;
            }

            // Update snapshot
            prevSnapshot = snap;

            // expand and insert successors
            Node maybeMeet = processExpandAndInsert(node, problem, frontier);
            if (maybeMeet != null) {
                meeting = maybeMeet;
                break;
            }

            // shrink frontier if needed
            shrinkFrontier(frontier);
        }

        // reconstruct result
        boolean success = (meeting != null);
        List<PolarCoordinate> path = new ArrayList<>();
        double finalCost = 0.0;
        if (success) {
            if (meeting != null) {
                // Build path from start to meeting
                List<PolarCoordinate> pathF = new ArrayList<>();
                for (Node n = meeting; n != null; n = n.getParent()) {
                    pathF.add(n.getState());
                }
                Collections.reverse(pathF);
                // Build path from meeting to goal
                List<PolarCoordinate> pathB = new ArrayList<>();
                Node otherMeeting = getOtherMeeting(meeting);
                for (Node n = otherMeeting; n != null; n = n.getParent()) {
                    pathB.add(n.getState());
                }
                // Merge, avoiding duplicate meeting
                path.addAll(pathF);
                for (int i = 1; i < pathB.size(); i++) {
                    path.add(pathB.get(i));
                }
                finalCost = getFinalCost(meeting) + getFinalCost(otherMeeting);
            }
        }

        return new SearchResult(frontierSteps, success, path, finalCost, nodesExpanded);
    }

    /**
     * Gets the current tie-breaking flag.
     *
     * @return true if tie-breaking is enabled, false otherwise.
     */
    public boolean getTieBreaking() {
        return tieBreaking;
    }

    /**
     * Sets the tie-breaking flag.
     *
     * @param tieBreaking the new tie-breaking value.
     */
    public void setTieBreaking(boolean tieBreaking) {
        this.tieBreaking = tieBreaking;
    }

    /**
     * Checks if bidirectional search is enabled.
     *
     * @return true if bidirectional search is enabled, false otherwise.
     */
    public boolean isBidirectional() {
        return isBidirectional;
    }

    /**
     * Sets the bidirectional search flag.
     *
     * @param value the new value.
     */
    public void setBidirectional(boolean value) {
        isBidirectional = value;
    }

    /**
     * Checks if the search is currently expanding forward.
     *
     * @return true if expanding forward, false otherwise.
     */
    public boolean isExpandForward() {
        return isExpandForward;
    }

    /**
     * Sets whether the search should expand forward.
     *
     * @param value the new value.
     */
    public void setExpandForward(boolean value) {
        isExpandForward = value;
    }
}