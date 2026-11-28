package models;

import java.util.HashMap;
import java.util.Map;

/*
We're using HashMaps because it allows us to search based on KEYS
In this case, our keys are the nodes 
*/

public class GraphList<T> implements Graph<T> {

    // ====================
    // Attributes
    // ====================

    /*
     Nodes will be linked between each other in [Key, Value] pairs 
     There's a "parent" node (the first Map <T>), upon which all relationships are originated
     The other Map<T, Double> are the destination nodes and relationship weights :) 
     Thus, GraphList is a nested Map
    */
    private Map<T, Map<T, Double>> relationshipsByNode;        
    private boolean directed;

    // ====================
    // Constructors
    // ====================

    // Initializes the graph based on whether its directed or undirected
    // Also, creates the nested relationships Map
    public GraphList(boolean directed) {
        this.directed = directed;
        this.relationshipsByNode = new HashMap<>();
    }

    // ====================
    // Nodes CRUD
    // ====================
    
    @Override 
    public void addNode(T node) {
        // No duplicate nodes
        if (relationshipsByNode.containsKey(node)) {
            return;
        }
        // Create the new node and an empty relationships Map
        relationshipsByNode.put(node, new HashMap<>());
    }

    @Override 
    public void removeNode(T node) {
        // If node doesn't exist, simply return
        if (!relationshipsByNode.containsKey(node)) {
            return;
        }

        // Delete the node
        relationshipsByNode.remove(node);
        
        // Delete all relationships dependent on the removed node
        for (T n: relationshipsByNode.keySet()) {
            relationshipsByNode.get(n).remove(node);
        }
    }


    // ====================
    // Relationships CRUD
    // ====================

    // Directed/Undirected flag
    @Override 
    public boolean isDirected() {
        return directed;
    }

    // Gets the nested relationships Map and creates node-weight pairs
    @Override 
    public void addRelationship(T origin, T dest, double w) {
        // Create the nodes in case they don't exist
        addNode(origin);
        addNode(dest);
        
        // Directed: relationship goes ONE way
        relationshipsByNode.get(origin).put(dest, w);

        // Undirected: relationship goes BOTH ways
        if (!directed) {
            relationshipsByNode.get(dest).put(origin, w);
        }
    }

    // Remove a relationship
    @Override 
    public void removeRelationship(T origin, T dest) {
        // If nodes doesn't exist, simply return
        if (!relationshipsByNode.containsKey(origin) || !relationshipsByNode.containsKey(dest)) {
            return;
        }

        // Delete the relationship
        relationshipsByNode.get(origin).remove(dest);

        // Undirected: Delete the relationship both ways
        if (!directed) {
            relationshipsByNode.get(dest).remove(origin);
        }
    }

    private boolean hasRelationship(T origin, T dest) {
        return relationshipsByNode.containsKey(origin) &&
               relationshipsByNode.get(origin).containsKey(dest);
    }

    @Override 
    public void setWeight(T origin, T dest, double w) {
        // If relationship doesn't exist, return nothing
        if (!hasRelationship(origin, dest)) {
            return;
        }

        relationshipsByNode.get(origin).put(dest, w);

        if (!directed) {
            relationshipsByNode.get(dest).put(origin, w);
        }
    }

    @Override 
    public double getWeight(T origin, T dest) {
        // If relationship doesn't exist, throw an Exception
        if (!hasRelationship(origin, dest)) {
            throw new IllegalArgumentException("Relationship does not exist: " + origin + " -> " + dest);
        }
        else return relationshipsByNode.get(origin).get(dest);
    }

    @Override 
    public String toString() {
        return String.format("%s Graph: %s", directed?"Directed":"Undirected", relationshipsByNode);
    }
}