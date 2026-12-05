package models;

import exceptions.LabelException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/*
LABEL = the TYPE of a node (like Neo4j labels: :Human, :Animal, :City)
The node itself is its NAME:

    graph.addNode("Kim Dokja", "Human");   // name = "Kim Dokja", label = "Human"
    graph.addNode("Bruno", "Animal");      // name = "Bruno",     label = "Animal"

Each node has AT MOST ONE label. We keep TWO maps so both questions are fast:
    - labelByNode  : node  -> label     "what is Bruno?"         -> Animal
    - nodesByLabel : label -> {nodes}   "give me every :Human"   -> {Kim Dokja, ...}
*/

public class LabelIndex<T> {

    private final Map<T, String> labelByNode = new LinkedHashMap<>();
    private final Map<String, Set<T>> nodesByLabel = new LinkedHashMap<>();

    // Sets the label of a node (will replace the old one)
    public void set(T node, String label) {
        String clean = requireValidLabel(label);
        remove(node); // forget the old label (if any)
        labelByNode.put(node, clean);
        nodesByLabel.computeIfAbsent(clean, l -> new LinkedHashSet<>()).add(node);
    }

    // Removes the label of a node (called when the node is deleted)
    public void remove(T node) {
        String old = labelByNode.remove(node);
        if (old == null) return;

        Set<T> nodes = nodesByLabel.get(old);
        nodes.remove(node);
        if (nodes.isEmpty()) nodesByLabel.remove(old);
    }

    // null if the node has no label
    public String labelOf(T node) {
        return labelByNode.get(node);
    }

    // unmodifiableSet = read-only version of the Set :)
    // if try to add/remove something it throws an error.
    public Set<T> nodesWith(String label) {
        Set<T> nodes = nodesByLabel.get(label);
        return nodes == null ? Collections.emptySet() : Collections.unmodifiableSet(nodes);
    }

    public Set<String> allLabels() {
        return Collections.unmodifiableSet(nodesByLabel.keySet());
    }

    private static String requireValidLabel(String label) {
        if (label == null || label.trim().isEmpty()) {
            throw LabelException.invalid(label);
        }
        return label.trim();
    }
}
