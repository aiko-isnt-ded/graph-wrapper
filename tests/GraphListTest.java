package tests;
import algorithms.*;
import models.*;

public class GraphListTest {
    
    public static void main(String[] args) {
        // Create a graph
        GraphList<String> myGraphList = new GraphList<>(true);

        // Add nodes
        myGraphList.addNode("Kim Dokja", "Incarnation");
        myGraphList.addNode("Yoo Joonghyuk");
        myGraphList.addNode("Han Sooyoung");
        myGraphList.addNode("Yoo Sangah");
        myGraphList.addNode("Biyoo", "Dokkaebi");

        // Print nodes
        System.out.println("====== ADD & SHOW NODES ======");
        System.out.printf("Nodes: %s\n", myGraphList.getNodes());

        // Add relationships
        myGraphList.addRelationship("Kim Dokja", "Yoo Joonghyuk");
        myGraphList.addRelationship("Kim Dokja", "Han Sooyoung");
        myGraphList.addRelationship("Kim Dokja", "Biyoo");
        myGraphList.addRelationship("Han Sooyoung", "Yoo Sangah");
        myGraphList.addRelationship("Yoo Joonghyuk", "Kim Dokja");
        myGraphList.addRelationship("Yoo Joonghyuk", "Han Sooyoung");

        // Add weight
        myGraphList.setWeight("Kim Dokja", "Yoo Joonghyuk", 10);

        // Print graph
        System.out.println("\n====== ADD RELATIONSHIPS & SHOW WHOLE GRAPH ======");
        System.out.printf("%s\n", myGraphList.toString());

        // Labels
        myGraphList.setLabel("Kim Dokja", "Constellation");
        myGraphList.setLabel("Yoo Joonghyuk", "Incarnation");
        myGraphList.setLabel("Han Sooyoung", "Incarnation");
        myGraphList.setLabel("Yoo Sangah", "Incarnation");

        System.out.println("\n====== ADD LABELS & SHOW WHOLE GRAPH ======");
        System.out.printf("%s\n", myGraphList.toString());

        // Centrality algorithms
        System.out.println("\n====== DEGREE CENTRALITY ======");
        System.out.printf("All Out Degree: %s", Centrality.allOutDegree(myGraphList));
        System.out.printf("\nOut Degree of Yoo Joonghyuk: %s\n", Centrality.outDegree(myGraphList, "Yoo Joonghyuk"));

        System.out.printf("\nAll In Degree: %s", Centrality.allInDegree(myGraphList));
        System.out.printf("\nIn Degree of Biyoo: %s\n", Centrality.inDegree(myGraphList, "Biyoo"));

        System.out.printf("\nAll Degree: %s", Centrality.allDegree(myGraphList));
        System.out.printf("\nDegree of Han Sooyoung: %s\n", Centrality.degree(myGraphList, "Han Sooyoung"));

        

        System.out.println("\n====== CLOSENESS CENTRALITY ======");


        System.out.println("\n====== BETWEENNESS CENTRALITY ======");

        // Pathing algorithms
        System.out.println("\n====== SHORTEST PATH (DIJKSTRA) ======");
        System.out.printf("Distances from Kim Dokja: %s\n", Traversal.dijkstra(myGraphList, "Kim Dokja"));
        Traversal.printRoute(myGraphList, "Kim Dokja", "Yoo Sangah");      
    } 
}