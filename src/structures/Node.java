package structures;

import environment.PolarCoordinate;

/**
 * Node class used for search.
 * Stores basic information for Uninformed Search.
 * Polar coordinates, parents, cost and sequence number.
 */
public class Node {
    private final PolarCoordinate state;
    private final Node parent;
    private double cost;
    private long seqNum;

    /**
     * Constructs a new Node with state, parent, cost, and sequence number.
     *
     * @param state     the polar coordinate.
     * @param parent    the parent node.
     * @param cost      the cost with reaching this node.
     * @param seqNum    the sequence number assigned to this node.
     */
    public Node(PolarCoordinate state, Node parent,
        double cost, long seqNum) {
        this.state = state;
        this.parent = parent;
        this.cost = cost;
        this.seqNum = seqNum;
    }

    /**
     * Gets the state.
     *
     * @return a polar coordinate.
     */
    public PolarCoordinate getState() {
        return state;
    }

    /**
     * Gets the parent.
     *
     * @return the parent node.
     */
    public Node getParent() {
        return parent;
    }

    /**
     * Gets the cost.
     *
     * @return the cost value.
     */
    public double getCost() {
        return cost;
    }

    /**
     * Gets the sequence number.
     *
     * @return the sequence number.
     */
    public long getSeqNum() {
        return seqNum;
    }

    /**
     * Sets the cost.
     *
     * @param cost the cost to set.
     */
    public void setCost(double cost) {
        this.cost = cost;
    }

    /**
     * Sets the sequence number.
     *
     * @param seqNum the sequence number to set.
     */
    public void setSeqNum(long seqNum) {
        this.seqNum = seqNum;
    }
}