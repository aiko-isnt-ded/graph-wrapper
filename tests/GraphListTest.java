package tests;
import algorithms.*;
import models.*;

import java.util.List;

public class GraphListTest {
    
    public static void main(String[] args) {
        // Create a graph
        GraphList<String> myGraphList = new GraphList<>(true);

        // Add nodes
        myGraphList.addNode("Kim Dokja");
        myGraphList.addNode("Yoo Joonghyuk");
        myGraphList.addNode("Han Sooyoung");
        myGraphList.addNode("Yoo Sangah");
        myGraphList.addNode("Biyoo");

        // Print nodes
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
        System.out.printf("\n%s\n", myGraphList.toString());

        // Centrality algorithms
        System.out.printf("\nAll Out Degree: %s", Centrality.allOutDegree(myGraphList));
        System.out.printf("\nOut Degree of Yoo Joonghyuk: %s\n", Centrality.outDegree(myGraphList, "Yoo Joonghyuk"));

        System.out.printf("\nAll In Degree: %s", Centrality.allInDegree(myGraphList));
        System.out.printf("\nIn Degree of Biyoo: %s\n", Centrality.inDegree(myGraphList, "Biyoo"));

        System.out.printf("\nAll Degree: %s", Centrality.allDegree(myGraphList));
        System.out.printf("\nDegree of Han Sooyoung: %s\n", Centrality.degree(myGraphList, "Han Sooyoung"));

        // Pathing algorithms
        System.out.printf("\nDistances from Kim Dokja: %s\n", Traversal.dijkstra(myGraphList, "Kim Dokja"));
        Traversal.printRoute(myGraphList, "Kim Dokja", "Yoo Sangah");      
    } 
}