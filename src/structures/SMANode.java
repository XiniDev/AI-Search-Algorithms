package structures;

import java.util.ArrayList;
import java.util.List;

import environment.PolarCoordinate;

/**
 * SMANode extends the InformedNode class.
 * Stores basic information for SMA* Search.
 * Has more information like children, forgotten, depth and is leaf.
 */
public class SMANode extends InformedNode {
    final List<Node> children = new ArrayList<>();
    List<Node> forgotten = null;
    int depth;
    boolean isLeaf = false;

    /**
     * Constructs an SMANode with the state, parent, g cost, h cost, depth, and sequence number.
     *
     * @param state     the polar coordinate.
     * @param parent    the parent node.
     * @param g         cost to reach this node from the start.
     * @param h         heuristic cost to reach the goal from this node.
     * @param depth     the depth of this node.
     * @param seqNum    the sequence number assigned to this node.
     */
    public SMANode(PolarCoordinate state, Node parent,
                   double g, double h, int depth, long seqNum) {
        super(state, parent, g, h, seqNum);
        this.depth = depth;
    }

    /**
     * Gets the list of children nodes for this node.
     *
     * @return the list of child nodes.
     */
    public List<Node> getChildren() {
        return children;
    }

    /**
     * Gets the list of forgotten nodes for this node.
     *
     * @return the list of forgotten nodes.
     */
    public List<Node> getForgotten() {
        return forgotten;
    }

    /**
     * Gets the depth of this node.
     *
     * @return the depth of this node.
     */
    public int getDepth()  {
        return depth;
    }

    /**
     * Checks if this node is a leaf node.
     *
     * @return true if this node is a leaf, false otherwise.
     */
    public boolean isLeaf()  {
        return isLeaf;
    }

    /**
     * Sets the leaf status of this node.
     *
     * @param value true if this node is a leaf, false otherwise.
     */
    public void setLeaf(boolean value) {
        isLeaf = value;
    }

    /**
     * Adds a child node to this node's list of children.
     *
     * @param node the node to add.
     */
    public void addChildren(SMANode node) {
        children.add(node);
    }

    /**
     * Resets the list of forgotten nodes to a new empty list.
     */
    public void resetForgotten() {
        forgotten = new ArrayList<>();
    }

    /**
     * Nullifies the list of forgotten nodes.
     */
    public void nullForgotten() {
        forgotten = null;
    }

    /**
     * Adds a node to the list of forgotten nodes.
     *
     * @param node the node to add.
     */
    public void addForgotten(SMANode node) {
        forgotten.add(node);
    }

    /**
     * Removes a node from the list of forgotten nodes.
     *
     * @param node the node to remove.
     */
    public void removeForgotten(SMANode node) {
        forgotten.remove(node);
    }
}
