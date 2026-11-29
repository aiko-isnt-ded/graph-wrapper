package models;
import java.util.Set;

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

    void removeRelationship(T origin, T destination);

    /// ====================
    // Relationship queries
    // ====================

    boolean existsRelationship(T origin, T destination);

    // ====================
    // Setters
    // ====================

    void setWeight(T origin, T destination, double weight);

    // ====================
    // Getters
    // ====================

    double getWeight(T origin, T destination);

}
