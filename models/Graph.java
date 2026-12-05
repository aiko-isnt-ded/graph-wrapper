package models;
import java.util.Set;
import java.util.Map;

/* 
Interface because there are two different graph implementations: List & Matrix, that must implement the following methods

<T> refers to the type of the nodes (String, Integer, another Java object). This makes the graph generic
**NOTE**: if T is a cutomized or personal class (not in java by default), it must override equals() and hashcode().

*/

public interface Graph<T> {

    // ====================
    // Graph Info
    // ====================

    boolean isDirected();
    
    // ====================
    // Node CRUD
    // ====================
    
    void addNode(T node); // If duplicates, nothing happens
    void removeNode(T node); //Removes every relationships thats comes or goes

    // ====================
    // Node queries
    // ====================

    boolean existsNode(T node);
    Set<T> getNodes();

    Set<T> getTargets(T node); // Nodes this node points TO
    Set<T> getOrigins(T node);// Nodes that point TO this node

    // ====================
    // Relationship CRUD
    // ====================
    
    void addRelationship(T origin, T destination, double weight);  //If realtionship, weight is overwritten
    default void addRelationship(T origin, T destination) { //Default relathionship if weights dont matter
        addRelationship(origin, destination, 1.0);
    }

    // With a type/name
    default void addRelationship(T origin, T destination, double weight, String type) {
        addRelationship(origin, destination, weight);
        setRelationshipType(origin, destination, type);
    }

    default void addRelationship(T origin, T destination, String type) {
        addRelationship(origin, destination, 1.0, type);
    }

    void removeRelationship(T origin, T destination);

    /// ====================
    // Relationship queries
    // ====================

    boolean existsRelationship(T origin, T destination);

    // ====================
    // Setters
    // ====================

    void setWeight(T origin, T destination, double weight);
    void setRelationshipType(T origin, T destination, String type); // Relationship must exist


    // ====================
    // Getters
    // ====================

    double getWeight(T origin, T destination);
    String getRelationshipType(T origin, T destination); // null if it has no type

    // ====================
    // Labels
    // ====================

    // The node itself is its NAME, the label is its TYPE (only one f/ node):

    
    void setLabel(T node, String label);        // Replaces previous label
    void removeLabel(T node);                   // Node keeps existing, just without label
    String getLabel(T node);                    // null if the node has no label
    Set<T> getNodesByLabel(String label);       // RO -> Empty set if no node has that label
    Set<String> getAllLabels();                 // Every label in use

    default boolean hasLabel(T node, String label) {
        return label.equals(getLabel(node));
    }

    /// Add a node with its label
    default void addNode(T node, String label) {
        addNode(node);
        setLabel(node, label);
    }

    // ====================
    // Functional iteration
    // ====================

    // A function that receives 3 elements (Java doesn't have for 3, at most only for 2)
    @FunctionalInterface
    interface RelationshipConsumer<T> {
        void accept(T origin, T destination, double weight);
    }

    /*
    Runs action ONCE per relationship:
        graph.forEachRelationship((a, b, w) -> System.out.println(a + " -> " + b + " = " + w));
    */
    default void forEachRelationship(RelationshipConsumer<T> action) {
        Set<T> nodes = getNodes();
        Map<T, Integer> position = new java.util.HashMap<>();
        for (T node : nodes) position.put(node, position.size());

        for (T origin : nodes) {
            for (T destination : getTargets(origin)) {
                // Undirected: skip the mirror copy
                if (!isDirected() && position.get(destination) < position.get(origin)) continue;
                action.accept(origin, destination, getWeight(origin, destination));
            }
        }
    }

}
