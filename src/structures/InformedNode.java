package structures;

import environment.PolarCoordinate;

/**
 * InformedNode extends the Node class.
 * Stores basic information for Informed Search.
 * Has other costs like g and h.
 */
public class InformedNode extends Node {
    private final double g;
    private final double h;

    /**
     * Constructs a new InformedNode with state, parent, g cost, h cost, and sequence number.
     *
     * @param state     the polar coordinate.
     * @param parent    the parent node.
     * @param g         cost to reach this node from the start.
     * @param h         heuristic cost to reach the goal from this node.
     * @param seqNum    the sequence number assigned to this node.
     */
    public InformedNode(PolarCoordinate state, Node parent,
                        double g, double h, long seq) {
        super(state, parent, g+h, seq);
        this.g = g;
        this.h = h;
    }

    /**
     * Gets the cost to reach this node from the start.
     *
     * @return the g cost of this node.
     */
    public double getG() {
        return g;
    }
    /**
     * Gets the heuristic cost to reach the goal from this node.
     *
     * @return the h heuristic cost of this node.
     */
    public double getH() {
        return h;
    }

    /**
     * Gets the total cost (f = g + h) for this node.
     * Same as cost calculated by the parent class.
     *
     * @return the f of this node.
     */
    public double getF()  {
        return getCost();
    }

    /**
     * Sets the total cost for this node.
     * Changes the cost in parent class.
     *
     * @param f the new f to set for this node.
     */
    public void setF(double f)  {
        setCost(f);
    }
}
