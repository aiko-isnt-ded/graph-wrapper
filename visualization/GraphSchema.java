package visualization;

import models.Graph;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/*
SCHEMA of a graph = the graph summarized by its LABELS.

    Graph                                         Schema
    Kim Dokja -[COMPANION_OF]-> Yoo Joonghyuk     (:Character) -[COMPANION_OF]-> (:Character)
    Kim Dokja -[CONTRACTED_WITH]-> Biyoo          (:Character) -[CONTRACTED_WITH]-> (:Dokkaebi)

  - nodeCounts    : label -> how many nodes have it
  - relationships : labelA -> labelB -> type -> how many relationships

Nodes with no label are grouped under NO_LABEL.
Relationships with no type are grouped under NO_TYPE.
*/

public final class GraphSchema {

    public static final String NO_LABEL = "(no label)";
    public static final String NO_TYPE = "(no type)";

    private final boolean directed;
    private final Map<String, Integer> nodeCounts = new LinkedHashMap<>();
    private final Map<String, Map<String, Map<String, Integer>>> relationships = new LinkedHashMap<>(); // from -> to -> type -> count

    private GraphSchema(boolean directed) {
        this.directed = directed;
    }

    public static <T> GraphSchema of(Graph<T> graph) {
        GraphSchema schema = new GraphSchema(graph.isDirected());

        // 1 ~ Count nodes per label
        for (T node : graph.getNodes()) {
            schema.nodeCounts.merge(labelOf(graph, node), 1, Integer::sum);
        }

        // 2 ~ Count relationships per (label of origin, label of destination, type)
        graph.forEachRelationship((origin, destination, weight) -> {
            String type = graph.getRelationshipType(origin, destination);
            String typeName = type == null ? NO_TYPE : type;
            String from = labelOf(graph, origin);
            String to = labelOf(graph, destination);

            // Undirected: A-B and B-A are the same, keep them in alphabetical order
            if (!graph.isDirected() && from.compareTo(to) > 0) {
                String swap = from; from = to; to = swap;
            }

            // computeIfAbsent = get this origin's map, or create it if missing
            schema.relationships
                .computeIfAbsent(from, k -> new LinkedHashMap<>())
                .computeIfAbsent(to, k -> new LinkedHashMap<>())
                .merge(typeName, 1, Integer::sum);
        });
        return schema;
    }

    private static <T> String labelOf(Graph<T> graph, T node) {
        String label = graph.getLabel(node);
        return label == null ? NO_LABEL : label;
    }

    // ====================
    // Getters
    // ====================

    public boolean isDirected() {
        return directed;
    }

    public Map<String, Integer> getNodeCounts() {
        return Collections.unmodifiableMap(nodeCounts);
    }

    public Map<String, Map<String, Map<String, Integer>>> getRelationships() {
        return Collections.unmodifiableMap(relationships);
    }

    public boolean hasRelationship(String from, String to) {
        return relationships.containsKey(from) && relationships.get(from).containsKey(to);
    }

    @Override
    public String toString() {
        String end = directed ? "->" : "-";
        String text = "Schema:\n";
        for (Map.Entry<String, Integer> entry : nodeCounts.entrySet()) {
            text += "  (:" + entry.getKey() + ") x" + entry.getValue() + "\n";
        }
        for (String from : relationships.keySet()) {
            for (String to : relationships.get(from).keySet()) {
                for (Map.Entry<String, Integer> type : relationships.get(from).get(to).entrySet()) {
                    text += "  (:" + from + ") -[" + type.getKey() + "]" + end + " (:" + to + ")  x"
                            + type.getValue() + "\n";
                }
            }
        }
        return text;
    }
}
