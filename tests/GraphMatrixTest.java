package tests;

import exceptions.GraphException;
import models.GraphMatrix;

public class GraphMatrixTest {

    public static void main(String[] args) {

        // UNDIRECTED 3x3: A - B (5), A - C (2)
        System.out.println("━━━━━━━ UNDIRECTED 3x3 ━━━━━━━");
        GraphMatrix<String> undirected = new GraphMatrix<>(false);
        undirected.addRelationship("A", "B", 5);
        undirected.addRelationship("A", "C", 2);
        System.out.println(undirected);

        // DIRECTED 3x3: A -> B (5), B -> C (3), C -> A (1)
        System.out.println("━━━━━━━ DIRECTED 3x3 ━━━━━━━");
        GraphMatrix<String> directed = new GraphMatrix<>(true);
        directed.addRelationship("A", "B", 5);
        directed.addRelationship("B", "C", 3);
        directed.addRelationship("C", "A", 1);
        System.out.println(directed);

        // NODES w/o RELATIONSHIPS
        System.out.println("━━━━━━━ 3x3 WITHOUT RELATIONSHIPS ━━━━━━━");
        GraphMatrix<String> empty = new GraphMatrix<>(false);
        empty.addNode("X");
        empty.addNode("Y");
        empty.addNode("Z");
        System.out.println(empty);

        // RELATIONSHIP w/o WEIGHT
        System.out.println("━━━━━━━ DEFAULT WEIGHT ━━━━━━━");
        empty.addRelationship("X", "Y");
        System.out.println(empty);

        // CHANGE WEIGHT
        System.out.println("━━━━━━━ SET WEIGHT A - B TO 7 (UNDIRECTED) ━━━━━━━");
        undirected.setWeight("A", "B", 7);
        System.out.println(undirected);
        System.out.println("weight A - B: " + undirected.getWeight("A", "B"));
        System.out.println("weight B - A: " + undirected.getWeight("B", "A") + "\n");

        // ADD NODE
        System.out.println("━━━━━━━ ADD NODE D (3x3 -> 4x4) ━━━━━━━");
        directed.addRelationship("C", "D", 4);
        System.out.println(directed);

        // TARGETS (ROW) AND ORIGINS (COLUMN)
        System.out.println("━━━━━━━ TARGETS & ORIGINS (DIRECTED) ━━━━━━━");
        System.out.println("nodes:          " + directed.getNodes());
        System.out.println("targets of C:   " + directed.getTargets("C"));
        System.out.println("origins of A:   " + directed.getOrigins("A"));
        System.out.println("A -> B exists?  " + directed.existsRelationship("A", "B"));
        System.out.println("B -> A exists?  " + directed.existsRelationship("B", "A") + "\n");

        // REMOVE RELATIONSHIP
        System.out.println("━━━━━━━ REMOVE RELATIONSHIP B -> C ━━━━━━━");
        directed.removeRelationship("B", "C");
        System.out.println(directed);

        // REMOVE NODE
        System.out.println("━━━━━━━ REMOVE NODE B (4x4 -> 3x3) ━━━━━━━");
        directed.removeNode("B");
        System.out.println(directed);

        // REMOVE ALL NODES
        System.out.println("━━━━━━━ REMOVE ALL NODES ━━━━━━━");
        undirected.removeNode("A");
        undirected.removeNode("B");
        undirected.removeNode("C");
        System.out.println(undirected);

        // INTEGER NODES
        System.out.println("━━━━━━━ INTEGER NODES ━━━━━━━");
        GraphMatrix<Integer> numbers = new GraphMatrix<>(true);
        numbers.addRelationship(1, 2, 10);
        numbers.addRelationship(2, 3, 20);
        numbers.addRelationship(3, 1, 30);
        System.out.println(numbers);

        // ERROR BECAUSE NODE DOESN'T EXIST
        System.out.println("━━━━━━━ ERRORS ━━━━━━━");
        try {
            directed.getTargets("Z");
        } catch (GraphException e) {
            System.out.println(e.getMessage());
        }

        // ERROR BECAUSE RELATIONSHIP DOESN'T EXIST
        try {
            directed.getWeight("A", "D");
        } catch (GraphException e) {
            System.out.println(e.getMessage());
        }

        // ERROR BECAUSE WEIGHT IS NaN
        try {
            directed.addRelationship("A", "C", Double.NaN);
        } catch (GraphException e) {
            System.out.println(e.getMessage());
        }

        // ERROR BECAUSE NODE IS NULL
        try {
            directed.addNode(null);
        } catch (GraphException e) {
            System.out.println(e.getMessage());
        }
    }
}