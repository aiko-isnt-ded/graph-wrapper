package models;

import exceptions.NodeException;
import exceptions.RelationshipException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
MATRIX Implementation:
Row = origin, column = destination, cell = weight.

example of undirected:  A --5-- B,  A --2-- C

            A      B      C
      A     -     5.0    2.0
      B    5.0     -      -
      C    2.0     -      -

  - nodes   : position -> node   [A, B, C]
  - indices : node -> position   {A=0, B=1, C=2}
*/

public class GraphMatrix<T> implements Graph<T> {

    // ====================
    // Attributes
    // ====================

    private final boolean directed;
    private final List<T> nodes; // position -> node
    private final Map<T, Integer> indices; // node -> position
    private Double[][] matrix; // cant be final (because of design)
    private final LabelIndex<T> labels = new LabelIndex<>();
    private final RelationshipTypes<T> types = new RelationshipTypes<>();

    // ====================
    // Constructors
    // ====================

    public GraphMatrix(boolean directed) {
        this.directed = directed;
        this.nodes = new ArrayList<>();
        this.indices = new HashMap<>();
        this.matrix = new Double[0][0];
    }

    // ====================
    // Graph info
    // ====================

    @Override
    public boolean isDirected() {
        return directed;
    }

    // ====================
    // Node CRUD
    // ====================

    @Override
    public void addNode(T node) {
        // null is not valid
        if (node == null) {
            throw NodeException.nullNode();
        }

        // No duplicates
        if (existsNode(node)) {
            return;
        }

        // New nodes go to the end
        indices.put(node, nodes.size());
        nodes.add(node);

        // create bigger box and copy the old one into it (arrays cant grow :( )
        int n = nodes.size();
        Double[][] bigger = new Double[n][n];
        for (int i = 0; i < n - 1; i++) {
            System.arraycopy(matrix[i], 0, bigger[i], 0, n - 1);
        }
        matrix = bigger;
    }

    // Create node + add label
    @Override
    public void addNode(T node, String label) {
        // null is not valid
        if (node == null) {
            throw NodeException.nullNode();
        }

        // No duplicates
        if (existsNode(node)) {
            return;
        }

        // New nodes go to the end
        indices.put(node, nodes.size());
        nodes.add(node);

        // create bigger box and copy the old one into it (arrays cant grow :( )
        int n = nodes.size();
        Double[][] bigger = new Double[n][n];
        for (int i = 0; i < n - 1; i++) {
            System.arraycopy(matrix[i], 0, bigger[i], 0, n - 1);
        }
        matrix = bigger;

        // Add label
        setLabel(node, label);
    }

    @Override
    public void removeNode(T node) {
        // If node doesn't exist, simply return
        if (!existsNode(node)) {
            return;
        }

        int removed = indices.get(node);
        int n = nodes.size();

        // 1 ~ Build smaller box, not adding the row and column of the deleted node
        Double[][] smaller = new Double[n - 1][n - 1];
        int newRow = 0;
        for (int row = 0; row < n; row++) {
            if (row == removed) continue;
            int newCol = 0;
            for (int col = 0; col < n; col++) {
                if (col == removed) continue;
                smaller[newRow][newCol] = matrix[row][col];
                newCol++;
            }
            newRow++;
        }
        matrix = smaller;

        // 2 ~ update general variables
        nodes.remove(removed);
        indices.remove(node);
        labels.remove(node);
        types.removeNode(node);

        // 3 ~ Add the nodes after the one that was removed one position back
        for (int i = removed; i < nodes.size(); i++) {
            indices.put(nodes.get(i), i);
        }
    }

    // ====================
    // Node queries
    // ====================

    @Override
    public boolean existsNode(T node) {
        return indices.containsKey(node);
    }

    @Override
    public Set<T> getNodes() {
        // return a copy of the matrix
        return new LinkedHashSet<>(nodes);
    }

    @Override
    public Set<T> getTargets(T node) {
        requireNode(node);

        // Move along the node's ROW
        int row = indices.get(node);
        Set<T> targets = new LinkedHashSet<>();
        for (int col = 0; col < nodes.size(); col++) {
            if (matrix[row][col] != null) {
                targets.add(nodes.get(col));
            }
        }
        return targets;
    }

    @Override
    public Set<T> getOrigins(T node) {
        requireNode(node);

        // Move along the node's COLUMN
        int col = indices.get(node);
        Set<T> origins = new LinkedHashSet<>();
        for (int row = 0; row < nodes.size(); row++) {
            if (matrix[row][col] != null) {
                origins.add(nodes.get(row));
            }
        }
        return origins;
    }

    // ====================
    // Relationships CRUD
    // ====================

    @Override
    public void addRelationship(T origin, T dest, double w) {
        requireValidWeight(origin, dest, w);

        // Create the nodes in case they don't exist
        addNode(origin);
        addNode(dest);

        int o = indices.get(origin);
        int d = indices.get(dest);

        // origin -> destination
        matrix[o][d] = w;

        // if undirected, do the other way ( the matrix must be symetric)
        if (!directed) {
            matrix[d][o] = w;
        }
    }

    @Override
    public void removeRelationship(T origin, T dest) {
        // If nodes don't exist, simply return
        if (!existsNode(origin) || !existsNode(dest)) {
            return;
        }

        int o = indices.get(origin);
        int d = indices.get(dest);

        // null = no relationship
        matrix[o][d] = null;
        types.remove(origin, dest);
        if (!directed) types.remove(dest, origin);

        // Do the other way for undirected
        if (!directed) {
            matrix[d][o] = null;
        }
    }

    // ====================
    // Relationship queries
    // ====================

    @Override
    public boolean existsRelationship(T origin, T dest) {
        return existsNode(origin) && existsNode(dest) &&
            matrix[indices.get(origin)][indices.get(dest)] != null;
    }

    // ====================
    // Setters
    // ====================

    @Override
    public void setWeight(T origin, T dest, double w) {
        requireRelationship(origin, dest);
        requireValidWeight(origin, dest, w);

        int o = indices.get(origin);
        int d = indices.get(dest);

        matrix[o][d] = w;

        if (!directed) {
            matrix[d][o] = w;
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
        requireRelationship(origin, dest);
        return matrix[indices.get(origin)][indices.get(dest)];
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
    // Validations (private helpers)
    // ====================

    // exc if node doesnt exist
    private void requireNode(T node) {
        if (!existsNode(node)) {
            throw NodeException.notFound(node);
        }
    }

    // exc if no relationship exists
    private void requireRelationship(T origin, T dest) {
        if (!existsRelationship(origin, dest)) {
            throw RelationshipException.notFound(origin, dest);
        }
    }

    // excp if invalid weight
    private void requireValidWeight(T origin, T dest, double w) {
        if (Double.isNaN(w) || Double.isInfinite(w)) {
            throw RelationshipException.invalidWeight(origin, dest, w);
        }
    }

    // ====================
    // Others
    // ====================

    // "-" -> no relationship
    @Override
    public String toString() {
        String text = (directed ? "Directed" : "Undirected") + " Graph (Matrix): " + nodes + "\n";

        for (int row = 0; row < nodes.size(); row++) {
            List<String> cells = new ArrayList<>();
            for (int col = 0; col < nodes.size(); col++) {
                cells.add(matrix[row][col] == null ? "-" : matrix[row][col].toString());
            }
            text += nodes.get(row) + " " + cells + "\n";
        }
        return text;
    }
}