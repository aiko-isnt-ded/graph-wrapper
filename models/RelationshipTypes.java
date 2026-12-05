package models;

import java.util.HashMap;
import java.util.Map;

/*
RELATIONSHIP TYPES

The name of each relationship: origin -> (destination -> type).
A relationship can have no type (null).

It's keyed by node.
*/

public class RelationshipTypes<T> {

    private final Map<T, Map<T, String>> types = new HashMap<>();

    public void set(T origin, T destination, String type) {
        // computeIfAbsent = get this origin's map, or create it if missing
        types.computeIfAbsent(origin, n -> new HashMap<>()).put(destination, type);
    }

    // null if the relationship has no type
    public String get(T origin, T destination) {
        Map<T, String> fromOrigin = types.get(origin);
        return fromOrigin == null ? null : fromOrigin.get(destination);
    }

    public void remove(T origin, T destination) {
        Map<T, String> fromOrigin = types.get(origin);
        if (fromOrigin != null) fromOrigin.remove(destination);
    }

    // When a node is deleted, erase the names of its relationships:
    // - the ones that START at the node (its whole row)
    // - the ones that END at the node (look in everyone else's map)
    public void removeNode(T node) {
        types.remove(node);
        for (Map<T, String> fromOrigin : types.values()) {
            fromOrigin.remove(node);
        }
    }
}
