package algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import models.Graph;

/*
Centrality algorithms

This class contains static methods, meaning they are invoked at class level.
They rely on Graph interface, so it works with both GraphList & GraphMatrix :)
Every method returns a score in relation to the node the user is evaluating

They work for DIRECTED and UNDIRECTED graphs, with or without weights:
    - Weighting -> UNWEIGHTED (count hops), WEIGHTED (weight = distance), INVERSE (distance = 1 / weight)
    - Direction -> OUT, IN, BOTH (only changes something in directed graphs)

    Metric        | Question it answers
    --------------|---------------------------------------------
    degree        | how many relationships do I have?
    closeness     | how close am I to everyone else?
    betweenness   | how many shortest paths go THROUGH me?
*/

public class Centrality {

    // ====================
    // Degree Centrality
    // ====================

    /*
        Centrality is a generic, thus, T isn't defined here.
        We're indicating that there's a type T (defined by the Graph implementations)
        which makes up the graph.
     */

    // Returns a Map with one entry per node: Node (T) & score (Integer)
    public static <T> Map<T, Integer> allOutDegree(Graph<T> graph) {
        // Create output map
        Map<T, Integer> result = new LinkedHashMap<>();

        // Iterate through every node in the graph
        for (T node: graph.getNodes()) {
            // Get the nodes the current node points to & count them
            int count = graph.getTargets(node).size();
            // Save the count as the score
            result.put(node, count);
        }

        return result;
    }

    // OutDegree but for 1 specific node
    public static <T> int outDegree(Graph<T> graph, T node) {
        return graph.getTargets(node).size();
    }

    // InDegree for all
    public static <T> Map<T, Integer> allInDegree(Graph <T> graph) {
        // Create output map
        Map<T, Integer> result = new LinkedHashMap<>();

        // Iterate through nodes and count
        for(T node: graph.getNodes()) {
            int count = graph.getOrigins(node).size();
            result.put(node, count);
        }
        return result;
    }

    // InDegree for specific node
    public static <T> int inDegree(Graph<T> graph, T node) {
        return graph.getOrigins(node).size();
    } 

    // Degree for one node
    public static <T> int degree(Graph<T> graph, T node) {
        // In case graph is directed
        if (graph.isDirected()) return inDegree(graph, node) + outDegree(graph, node);

        // In case graph is not directed
        return outDegree(graph, node);
    }

    // Degree for all
    public static <T> Map<T, Integer> allDegree(Graph<T> graph) {
        // Create output map
        Map<T, Integer> result = new LinkedHashMap<>();

        // Iterate through nodes and count
        for(T node: graph.getNodes()) {
            result.put(node, degree(graph, node));
        }

        return result;
    }

    // ====================
    // Closeness
    // ====================

    /*
    The closer a node is to everyone, the higher its score (0..1).

        closeness = (reached / sum of distances) * (reached / (n - 1))

    reached = how many nodes it can get to, n = total nodes.

    Direction.OUT -> how close I am TO the others
    Direction.IN  -> how close the others are TO me
    */

    public static <T> double closeness(Graph<T> graph, T node, Weighting weighting, Direction direction) {
        int n = graph.getNodes().size();
        if (n <= 1) return 0.0;

        // Distances from this node to everyone it can reach (includes itself with 0)
        Map<T, Double> distances = Traversal.dijkstra(graph, node, weighting, direction);

        int reached = distances.size() - 1; // minus the node itself
        double total = 0;
        for (double d : distances.values()) total += d;

        if (reached == 0 || total == 0) return 0.0;
        return (reached / total) * ((double) reached / (n - 1));
    }

    public static <T> Map<T, Double> allCloseness(Graph<T> graph, Weighting weighting, Direction direction) {
        Map<T, Double> result = new LinkedHashMap<>();
        for (T node : graph.getNodes()) {
            result.put(node, closeness(graph, node, weighting, direction));
        }
        return result;
    }

    // ====================
    // Betweenness
    // ====================

    /*
    How often a node is "in the middle" of the shortest paths between other nodes.
    At the end it's divided by the number of possible pairs, so the result is 0..1.
    */
    public static <T> Map<T, Double> betweenness(Graph<T> graph, Weighting weighting, Direction direction) {
        Set<T> nodes = graph.getNodes();

        // 1 ~ From every node: distances (Dijkstra) and how many shortest paths reach each node
        Map<T, Map<T, Double>> distance = new HashMap<>();
        Map<T, Map<T, Double>> paths = new HashMap<>();
        for (T source : nodes) {
            Map<T, Double> fromSource = Traversal.dijkstra(graph, source, weighting, direction);
            distance.put(source, fromSource);
            paths.put(source, countShortestPaths(graph, source, fromSource, weighting, direction));
        }

        // 2 ~ For every node v, check every pair (s, t)
        Map<T, Double> result = new LinkedHashMap<>();
        for (T v : nodes) {
            double score = 0;
            for (T s : nodes) {
                for (T t : nodes) {
                    if (s.equals(v) || t.equals(v) || s.equals(t)) continue;

                    // s must reach v, and v must reach t
                    Double sv = distance.get(s).get(v);
                    Double vt = distance.get(v).get(t);
                    Double st = distance.get(s).get(t);
                    if (sv == null || vt == null || st == null) continue;

                    // Is v in the middle of a shortest path s -> t?
                    if (same(sv + vt, st)) {
                        score += paths.get(s).get(v) * paths.get(v).get(t) / paths.get(s).get(t);
                    }
                }
            }
            result.put(v, score);
        }

        // 3 ~ Divide by the number of possible pairs -> 0..1
        int n = nodes.size();
        if (n > 2) {
            for (T v : nodes) {
                result.put(v, result.get(v) / ((n - 1.0) * (n - 2.0)));
            }
        }
        return result;
    }

    /*
    How many DIFFERENT shortest paths go from source to each node.
    We visit the nodes from closest to farthest: a node passes its number of paths to every
    neighbour it reaches by a shortest path. (A -> B with 1 path, A -> C with 1 path,
    B -> D and C -> D are both shortest -> D has 1 + 1 = 2 paths)
    */
    private static <T> Map<T, Double> countShortestPaths(Graph<T> graph, T source, Map<T, Double> distance,
        Weighting weighting, Direction direction) {
            
        // Reached nodes, sorted from closest to farthest
        List<T> order = new ArrayList<>(distance.keySet());
        order.sort(Comparator.comparingDouble(distance::get));

        Map<T, Double> paths = new HashMap<>();
        for (T node : order) paths.put(node, 0.0);
        paths.put(source, 1.0); // there's 1 way to go from source to itself

        for (T node : order) {
            for (T next : direction.neighbours(graph, node)) {
                double throughNode = distance.get(node) + weighting.distance(graph, node, next, direction);
                // Going through node is a shortest way to reach next -> next gets node's paths
                if (same(throughNode, distance.get(next))) {
                    paths.put(next, paths.get(next) + paths.get(node));
                }
            }
        }
        return paths;
    }

    // Compares two doubles
    private static boolean same(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    // ====================
    // Utilities
    // ====================

    // The k nodes with the highest score, from best to worst
    public static <T, N extends Number> List<Map.Entry<T, N>> top(Map<T, N> scores, int k) {
        return scores.entrySet().stream()
                .sorted(Comparator.comparingDouble((Map.Entry<T, N> e) -> e.getValue().doubleValue()).reversed())
                .limit(k)
                .collect(Collectors.toList());
    }
}