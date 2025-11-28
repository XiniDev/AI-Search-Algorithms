import java.util.Arrays;
import java.util.List;

import algorithms.AStarSearch;
import algorithms.BestFirstSearch;
import algorithms.BreadthFirstSearch;
import algorithms.DepthFirstSearch;
import algorithms.SMAStarSearch;
import algorithms.SearchAlgorithm;
import algorithms.SearchResult;
import algorithms.UniformCostSearch;
import environment.FlightRouteProblem;
import environment.PolarCoordinate;

/**
 * Main class for executing search algorithms to solve the problem.
 * The program accepts command-line arguments to specify the algorithm, grid size, start and goal, and tie-breaker condition.
 */
public class P2main {

    /**
     * Prints an error message and exits the program if invalid arguments are provided.
     */
	private static void printInvalidAndExit() {
		System.out.println("Invalid arguments!");
		System.out.println("Usage: java P2main <DFS|BFS|UCS|AStar|BestF|SMAStar|...> <N> <d_s,angle_s> <d_g,angle_g> [no-tie]");
		System.exit(1);
    }

    /**
     * The main method that processes the command-line arguments, initializes the problem, 
     * selects the appropriate search algorithm, and outputs the result.
     * 
     * @param args the command-line arguments that specify the search algorithm, grid size,
     *             start and goal, and tie-breaker condition.
     */
	public static void main(String[] args) {
        // check valid arg length
        if (args.length != 4 && args.length != 5) {
            printInvalidAndExit();
        }

        // algo name parse
        String algorithm = args[0];
        int N = 0;

        // grid size parse
        try {
            N = Integer.parseInt(args[1]);
            if (N <= 0) {
                printInvalidAndExit();
            }
        } catch (NumberFormatException e) {
            printInvalidAndExit();
        }

        // start and goal polar coordinates parse
        PolarCoordinate start = parseCoordinate(args[2]);
        if (start == null) {
            printInvalidAndExit();
        }

        PolarCoordinate goal = parseCoordinate(args[3]);
        if (goal == null) {
            printInvalidAndExit();
        }

        // tie-breaker parse
        boolean tieBreaking = true;
        if (args.length == 5) {
            if (!args[4].equalsIgnoreCase("no-tie")) {
                printInvalidAndExit();
            } else {
                tieBreaking = false;
            }
        }

        // problem initialisation
        FlightRouteProblem problem = null;
        try {
            problem = new FlightRouteProblem(N, start, goal);
        } catch (IllegalArgumentException e) {
            printInvalidAndExit();
        }
        if (problem == null) {
            printInvalidAndExit();
        }

        // bidirectional parse
        boolean isBidirectional = false;
        String algoKey = algorithm;
        if (algoKey.startsWith("BD")) {
            isBidirectional = true;
            algoKey = algoKey.substring(2);
        }

        // search algo chooser
        SearchAlgorithm searcher;
        switch (algoKey) {
            case "DFS":
                searcher = new DepthFirstSearch();
                break;
            case "BFS":
                searcher = new BreadthFirstSearch();
                break;
            case "UCS":
                searcher = new UniformCostSearch();
                break;
            case "AStar":
                searcher = new AStarSearch();
                break;
            case "BestF":
                searcher = new BestFirstSearch();
                break;
            case "SMAStar":
                searcher = new SMAStarSearch();
                break;
            default:
                printInvalidAndExit();
                return;
        }

        // set tie breaker for search
        searcher.setTieBreaking(tieBreaking);
        SearchResult result = isBidirectional ? searcher.bidirectionalSearch(problem) : searcher.search(problem);

        // print results
        System.out.println("World: Oedipus " + N);
        System.out.println("Departure airport -- Start: " + start.toString());
        System.out.println("Destination airport -- Goal: " + goal.toString());
        System.out.println("Search algorithm: " + algorithm + "\n");
        System.out.println(result.getFrontierOutput());
        if (result.isSuccessful()) {
            System.out.println(result.getPath());
            System.out.println(String.format("%.3f", result.getCost()));
        } else {
            System.out.println("fail");
        }
        System.out.println(result.getNodesExpanded());
	}

    /**
     * Parses a coordinate string in the form "d_s,angle_s" or "d_g,angle_g".
     * Checks if the angle is valid and returns a polar coordinate, or null if invalid.
     * 
     * @param coordinateStr     the coordinate string to parse.
     * @return                  a PolarCoordinate object if valid, null otherwise.
     */
    private static PolarCoordinate parseCoordinate(String coordinateStr) {
        String[] parts = coordinateStr.split(":");
        if (parts.length != 2) {
            return null;
        }
        try {
            int d = Integer.parseInt(parts[0]);
            int angle = Integer.parseInt(parts[1]);
            // Valid angles for our grid: {0, 45, 90, 135, 180, 225, 270, 315}
            List<Integer> validAngles = Arrays.asList(0, 45, 90, 135, 180, 225, 270, 315);
            if (!validAngles.contains(angle)) {
                return null;
            }
            return new PolarCoordinate(d, angle);
        } catch (NumberFormatException e) {
            return null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}