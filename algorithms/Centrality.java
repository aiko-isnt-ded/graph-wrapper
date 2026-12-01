package algorithms;

import java.util.LinkedHashMap;
import java.util.Map;
import models.Graph;

/*
Centrality algorithms

This class contains static methods, meaning they are invoked at class level.
They rely on Graph interface, so it works with both GraphList & GraphMatrix :)
Every method returns a score in relation to the node the user is evaluating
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

    // ====================
    // Betweenness 
    // ====================
}