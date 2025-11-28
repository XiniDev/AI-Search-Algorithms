package algorithms;

import environment.FlightRouteProblem;

/**
 * Interface for all flight‑route search algorithms.
 */
public interface SearchAlgorithm {

    /**
     * Enable or disable the tie‑breaking strategy.
     * Tiebreak: prefer lower d then lower angle when same.
     * No-tie: use insertion order.
     *
     * @param tieBreaking true to apply tie break, false otherwise.
     */
    void setTieBreaking(boolean tieBreaking);

    /**
     * Use the search on the problem.
     *
     * @param problem       the flight route problem.
     * @return              a SearchResult (see that class for more detail).
     */
    SearchResult search(FlightRouteProblem problem);

    /**
     * Use bidirectional search on the problem.
     *
     * @param problem       the flight route problem.
     * @return              a SearchResult (see that class for more detail).
     */
    SearchResult bidirectionalSearch(FlightRouteProblem problem);
}
