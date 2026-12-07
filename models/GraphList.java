package models;

import exceptions.NodeException;
import exceptions.RelationshipException;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/*
We're using LinkedHashMap because it allows us to search based on KEYS and order matters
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
    private final Map<T, Map<T, Double>> relationshipsByNode;        
    private final boolean directed;
    private final LabelIndex<T> labels = new LabelIndex<>();
    private final RelationshipTypes<T> types = new RelationshipTypes<>();

    // ====================
    // Constructors
    // ====================

    // Initializes the graph based on whether its directed or undirected
    // Also, creates the nested relationships Map
    public GraphList(boolean directed) {
        this.directed = directed;
        this.relationshipsByNode = new LinkedHashMap<>();
    }

    // ====================
    // Graph info
    // ====================

    @Override
    public boolean isDirected() {
        return directed;
    }

    // ====================
    // Nodes CRUD
    // ====================
    
    @Override 
    public void addNode(T node) {
        // Null is not a valid node
        if (node == null) {
            throw NodeException.nullNode();
        }

        // No duplicate nodes
        if (existsNode(node)) {
            return;
        }
        // Create the new node and an empty relationships Map
        relationshipsByNode.put(node, new LinkedHashMap<>());
    }

    @Override 
    public void addNode(T node, String label) {
        // Null is not a valid node
        if (node == null) {
            throw NodeException.nullNode();
        }

        // No duplicate nodes
        if (existsNode(node)) {
            return;
        }

        // Create the new node and an empty relationships Map
        relationshipsByNode.put(node, new LinkedHashMap<>());

        // Add label 
        setLabel(node, label);
    }

    @Override 
    public void removeNode(T node) {
        // If node doesn't exist, simply return
        if (!existsNode(node)) {
            return;
        }

        // Delete the node (and its labels)
        relationshipsByNode.remove(node);
        labels.remove(node);
        types.removeNode(node);
        
        // Delete all relationships dependent on the removed node
        for (T n: relationshipsByNode.keySet()) {
            relationshipsByNode.get(n).remove(node);
        }
    }

    // ====================
    // Node queries
    // ====================

    @Override
    public boolean existsNode(T node) {
        return relationshipsByNode.containsKey(node);
    }

    @Override
    public Set<T> getNodes() {
        // return copy og the graph 
        return new LinkedHashSet<>(relationshipsByNode.keySet());
    }

    @Override
    public Set<T> getTargets(T node) {
        requireNode(node);
        // The keys are the nodes it points to
        return new LinkedHashSet<>(relationshipsByNode.get(node).keySet());
    }

    @Override
    public Set<T> getOrigins(T node) {
        requireNode(node);

        // who one node points also points to it?
        if (!directed) {
            return getTargets(node);
        }

        // Look for all the connections
        Set<T> origins = new LinkedHashSet<>();
        for (Map.Entry<T, Map<T, Double>> entry : relationshipsByNode.entrySet()) {
            if (entry.getValue().containsKey(node)) {
                origins.add(entry.getKey());
            }
        }
        return origins;
    }


    // ====================
    // Relationships CRUD
    // ====================

    // Gets the nested relationships Map and creates node-weight pairs
    @Override 
    public void addRelationship(T origin, T dest, double w) {
        requireValidWeight(origin, dest, w);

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
        if (!existsNode(origin) || !existsNode(dest)) {
            return;
        }

        // Delete the relationship
        relationshipsByNode.get(origin).remove(dest);
        types.remove(origin, dest);
        if (!directed) types.remove(dest, origin);

        // Undirected: Delete the relationship both ways
        if (!directed) {
            relationshipsByNode.get(dest).remove(origin);
        }
    }

    // ====================
    // Relationship queries
    // ====================

    @Override
    public boolean existsRelationship(T origin, T dest) {
        return existsNode(origin) &&
            relationshipsByNode.get(origin).containsKey(dest);
    }

    // ====================
    // Setters
    // ====================

    @Override 
    public void setWeight(T origin, T dest, double w) {
        // Validations
        requireRelationship(origin, dest);
        requireValidWeight(origin, dest, w);

        relationshipsByNode.get(origin).put(dest, w);

        if (!directed) {
            relationshipsByNode.get(dest).put(origin, w);
        }
    }

    @Override
    public void setRelationshipType(T origin, T dest, String type) {
        requireRelationship(origin, dest);
        if (type == null || type.trim().isEmpty()) {
            throw RelationshipException.invalidType(origin, dest, type);
        }
        types.set(origin, dest, type.trim());

        // Undirected: same name both ways
        if (!directed) {
            types.set(dest, origin, type.trim());
        }
    }

    // ====================
    // Getters
    // ====================

    @Override 
    public double getWeight(T origin, T dest) {
        // If relationship doesn't exist, throw an Exception
        requireRelationship(origin, dest);
        return relationshipsByNode.get(origin).get(dest);
    }

    @Override
    public String getRelationshipType(T origin, T dest) {
        requireRelationship(origin, dest);
        return types.get(origin, dest);
    }

    // ====================
    // Labels
    // ====================

    @Override
    public void setLabel(T node, String label) {
        requireNode(node);
        labels.set(node, label);
    }

    @Override
    public void removeLabel(T node) {
        labels.remove(node);
    }

    @Override
    public String getLabel(T node) {
        requireNode(node);
        return labels.labelOf(node);
    }

    @Override
    public Set<T> getNodesByLabel(String label) {
        return labels.nodesWith(label);
    }

    @Override
    public Set<String> getAllLabels() {
        return labels.allLabels();
    }

    // ====================
    // Validations
    // ====================

    // Throws an exception if the node doesn't exist
    private void requireNode(T node) {
        if (!existsNode(node)) {
            throw NodeException.notFound(node);
        }
    }

    // Throws an exception if the relationship doesn't exist
    private void requireRelationship(T origin, T dest) {
        if (!existsRelationship(origin, dest)) {
            throw RelationshipException.notFound(origin, dest);
        }
    }

    // Throws an exception if the weight is NaN or Infinity
    private void requireValidWeight(T origin, T dest, double w) {
        if (Double.isNaN(w) || Double.isInfinite(w)) {
            throw RelationshipException.invalidWeight(origin, dest, w);
        }
    }

    // ====================
    // Others
    // ====================
    @Override 
    public String toString() {
        String text = (directed?"Directed":"Undirected") + " Graph: ";
        
        // Print one line per node
        for (T node: relationshipsByNode.keySet()) {
            text += "\n" + node + " -> " + relationshipsByNode.get(node);
        }

        return text;
    }
}