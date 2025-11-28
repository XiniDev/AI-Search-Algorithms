package algorithms;

import java.util.List;

import environment.PolarCoordinate;

/**
 * The result of a search algorithm.
 * Contains:
 * - Frontier steps: in the format: (...) or (...)cost.
 * - Success status: T/F.
 * - Path, cost, and number of nodes expanded during the search.
 */
public class SearchResult {
    private final List<String> frontierSteps;
    private final boolean success;
    private final List<PolarCoordinate> path;
    private final double cost;
    private final int nodesExpanded;

    /**
     * Constructs a SearchResult with the search outcomes.
     *
     * @param frontierSteps string for frontier at each step.
     * @param success       true if the search was successful, false otherwise.
     * @param path          list of polar coordinates for path.
     * @param cost          total cost of the path.
     * @param nodesExpanded number of nodes expanded during the search.
     */
    public SearchResult(List<String> frontierSteps,
                        boolean success,
                        List<PolarCoordinate> path,
                        double cost,
                        int nodesExpanded) {
        this.frontierSteps = frontierSteps;
        this.success       = success;
        this.path          = path;
        this.cost          = cost;
        this.nodesExpanded = nodesExpanded;
    }

    /**
     * Gets frontier steps as a string
     * Each step separated by a newline.
     *
     * @return frontier output string.
     */
    public String getFrontierOutput() {
        return String.join("\n", frontierSteps);
    }

    /**
     * Checks if the search was successful.
     *
     * @return true if search succeeded, false otherwise.
     */
    public boolean isSuccessful() {
        return success;
    }

    /**
     * Get path as string of polar coordinates.
     * In format "(d:angle)(d:angle)...".
     *
     * @return A formatted string representing the path.
     */
    public String getPath() {
        if (!success) return "";
        // concatenate without spaces: (d:angle)(d:angle)...
        StringBuilder sb = new StringBuilder();
        for (PolarCoordinate p : path) {
            sb.append("(").append(p.toString()).append(")");
        }
        return sb.toString();
    }

    /**
     * Gets the total cost of the path.
     *
     * @return the cost of the path.
     */
    public double getCost() {
        return cost;
    }

    /**
     * Gets number of nodes expanded during search.
     *
     * @return number of nodes expanded.
     */
    public int getNodesExpanded() {
        return nodesExpanded;
    }
}
