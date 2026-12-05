package algorithms;
import models.Graph;

// Collections Imports
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;

/*
Implements Dijkstra, which allows for pathing based on relationship weights
*/

public class Traversal {

    /*
    Method available only within the class.
    Receives a map of distances & a Set of nodes that have already been processed
    Returns the closest node that hasn't been processed yet, or null if there are none left
    Also receives previous with the bridge node, to rebuild the routes
    */
    private static <T> T closestUnchecked(Map <T, Double> distances, Set<T> checkedNodes) {
        // Variable to store the closest node 
        T closest = null;

        // Iterates through the nodes that already have a distance in the map
        for (T node: distances.keySet()) {
            // If the node has yet to be traveled through (is not in checkedNodes)
            if (!checkedNodes.contains(node)) {
                // If there's no node yet OR if the distance of this node is smaller, store it
                if (closest == null || distances.get(node) < distances.get(closest)) {
                    closest = node;
                }
            }
        }
        // Returns closest node based on the search above
        // Or null if every node in the map was already processed
        return closest;
    }

    /*
    == Dijkstra Implementation ==
    Returns the total distance (double) from a starting node to every other reachable 
    node in the graph. Receives the graph and a starting node. It returns a Map with
    each reachable node and it's associated distance from the starting node.

        - weighting -> how to read the weights (count hops, use the weight, or 1 / weight)
        - direction -> which way to walk the relationships (OUT, IN or BOTH)
    */
        private static <T> Map <T, Double> runDijkstra(Graph <T> graph, T startNode, Weighting weighting, Direction direction, Map <T, T> previous) {
        // Create a Map to store the closest routes
        Map <T, Double> distances = new LinkedHashMap<>();

        // Create a Set to store the processed nodes
        Set <T> checkedNodes = new HashSet<>();

        // All paths start at 0
        distances.put(startNode, 0.0);

        // Prime the method, so that it starts with startNode
        T current = closestUnchecked(distances, checkedNodes);

        // Loop stops until there's no node left to process
        while (current != null) {
            // Add the current node to the Set to indicate that it has already been checked
            checkedNodes.add(current);

            // Gets nodes (neighbours) related to the current node, following the chosen direction
            for (T neighbour: direction.neighbours(graph, current)) {
                // Calculate distances based on weight, from startNode -> neighbour, going through current
                double newDistance = distances.get(current) + weighting.distance(graph, current, neighbour, direction);

                // Save the distance if the neighbour didn't have one yet OR if the distance is smaller
                if (!distances.containsKey(neighbour) || newDistance < distances.get(neighbour)) {
                    distances.put(neighbour, newDistance);

                    // Remember which nodes we used as bridges :)
                    previous.put(neighbour, current);
                }
            }

            // Pick the next closest node who has not found its closest neighbour.
            // The loop then repeats, and it finds the pathings for this next node
            current = closestUnchecked(distances, checkedNodes);
        }

        // Map with the shortest distance from startNode to every reachable node
        return distances;
    }

    // Public method to help Centrality Algorithms
    public static <T> Map<T, Double> dijkstra(Graph <T> graph, T startNode) {
        return runDijkstra(graph, startNode, Weighting.WEIGHTED, Direction.OUT, new HashMap<>());
    }

    //same but choosing how to read weights and which direction to walk
    public static <T> Map<T, Double> dijkstra(Graph <T> graph, T startNode, Weighting weighting, Direction direction) {
        return runDijkstra(graph, startNode, weighting, direction, new HashMap<>());
    }

    // Shortest Path, using Dijkstra
    public static <T> List<T> shortestPath(Graph <T> graph, T startNode, T endNode) {
        // Run Dijkstra and remember the path it took
        Map <T, T> previous = new HashMap<>();
        Map <T, Double> distances = runDijkstra(graph, startNode, Weighting.WEIGHTED, Direction.OUT, previous);

        List<T> path = new ArrayList<>();

        // In case there's no path
        if (!distances.containsKey(endNode)) {
            return path;
        }

        // Rebuild the pathing, from backwards -> front
        T step = endNode;
        while (step != null) {
            path.add(0, step);
            step = previous.get(step);
        }
        return path;
    }

    // ====================
    // Print
    // ====================

    public static <T> void printRoute(Graph<T> graph, T startNode, T endNode) {
        List<T> path = shortestPath(graph, startNode, endNode);

        // No route
        if (path.isEmpty()) {
            System.out.printf("%s -> %s: no available route\n", startNode, endNode);
            return;
        }

        // Route was found
        double distance = dijkstra(graph, startNode).get(endNode);
        System.out.printf("%s -> %s: %s | Distance: %s\n", startNode, endNode, path, distance);
    }
}