package tests;

import algorithms.Centrality;
import algorithms.CentralityMetric;
import algorithms.Direction;
import algorithms.Weighting;
import exceptions.GraphException;
import io.GraphCsv;
import models.Graph;
import models.GraphList;
import models.GraphMatrix;
import visualization.GraphSchema;
import visualization.SchemaVisualizer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/*
Example: a school
    Labels (node types)  -> Student, Teacher, Course
    Relationship types   -> ENROLLED_IN, TEACHES, FRIENDS_WITH, ADVISES
    Weights              -> hours per week (classes) or 1 (people)
*/

public class FeaturesTest {

    public static void main(String[] args) throws Exception {
        Path out = Paths.get("output");
        Files.createDirectories(out);

        // ====== NODES WITH LABELS ======
        System.out.println("====== LABELS ======");
        Graph<String> school = new GraphList<>(true);

        // name, label
        school.addNode("Ana", "Student");
        school.addNode("Luis", "Student");
        school.addNode("Sofia", "Student");
        school.addNode("Diego", "Student");
        school.addNode("Prof. Garcia", "Teacher");
        school.addNode("Prof. Lopez", "Teacher");
        school.addNode("Math", "Course");
        school.addNode("Programming", "Course");
        school.addNode("History", "Course");
        school.addNode("Cafeteria"); // no label on purpose

        // ====== RELATIONSHIPS WITH TYPE ======
        // origin, destination, weight, type
        school.addRelationship("Prof. Garcia", "Math", 1, "TEACHES");
        school.addRelationship("Prof. Lopez", "Programming", 1, "TEACHES");
        school.addRelationship("Prof. Lopez", "History", 1, "TEACHES");

        school.addRelationship("Ana", "Math", 5, "ENROLLED_IN");
        school.addRelationship("Ana", "Programming", 4, "ENROLLED_IN");
        school.addRelationship("Luis", "Programming", 4, "ENROLLED_IN");
        school.addRelationship("Luis", "History", 3, "ENROLLED_IN");
        school.addRelationship("Sofia", "Math", 5, "ENROLLED_IN");
        school.addRelationship("Diego", "History", 3, "ENROLLED_IN");

        school.addRelationship("Ana", "Luis", 1, "FRIENDS_WITH");
        school.addRelationship("Luis", "Ana", 1, "FRIENDS_WITH");
        school.addRelationship("Sofia", "Diego", 1, "FRIENDS_WITH");
        school.addRelationship("Prof. Garcia", "Sofia", 1, "ADVISES");
        school.addRelationship("Diego", "Cafeteria", 1); // no type on purpose

        System.out.println("Label of Ana:         " + school.getLabel("Ana"));
        System.out.println("All students:         " + school.getNodesByLabel("Student"));
        System.out.println("All labels:           " + school.getAllLabels());
        System.out.println("Type Ana -> Math:     " + school.getRelationshipType("Ana", "Math"));

        school.setLabel("Cafeteria", "Place");      // put/replace the label
        school.removeLabel("Cafeteria");            // leaves it without one
        System.out.println("Cafeteria label:      " + school.getLabel("Cafeteria"));

        // ====== CENTRALITY ======
        // The enum lets us loop over every metric, with and without weights
        System.out.println("\n====== CENTRALITY ======");
        for (CentralityMetric metric : CentralityMetric.values()) {
            for (Weighting weighting : new Weighting[]{Weighting.UNWEIGHTED, Weighting.WEIGHTED}) {
                Map<String, Double> scores = metric.compute(school, weighting);
                System.out.printf("%-12s %-10s top 3: %s%n", metric, weighting, format(Centrality.top(scores, 3)));
            }
        }

        System.out.println("\nCloseness of Math, OUT vs IN: "
                + round(Centrality.closeness(school, "Math", Weighting.UNWEIGHTED, Direction.OUT)) + " vs "
                + round(Centrality.closeness(school, "Math", Weighting.UNWEIGHTED, Direction.IN)));
        System.out.println("Betweenness ignoring direction: "
                + Centrality.betweenness(school, Weighting.UNWEIGHTED, Direction.BOTH));

        // ====== SCHEMA ======
        System.out.println("\n====== SCHEMA ======");
        GraphSchema schema = GraphSchema.of(school);
        System.out.print(schema);
        SchemaVisualizer.saveImage(schema, "output/schema.png");
        System.out.println("-> output/schema.png");

        // ====== CSV (List -> file -> Matrix) ======
        System.out.println("\n====== CSV ======");
        GraphCsv.write(school, "output/school.csv");
        System.out.println("-> output/school.csv");

        // Read the same file into a MATRIX (you choose the representation when creating the graph)
        Graph<String> asMatrix = new GraphMatrix<>(true);
        GraphCsv.read("output/school.csv", asMatrix);

        System.out.println("Same nodes after reading?   " + asMatrix.getNodes().containsAll(school.getNodes()));
        System.out.println("Label of Ana:               " + asMatrix.getLabel("Ana"));
        System.out.println("Ana -> Math:                " + asMatrix.getRelationshipType("Ana", "Math")
                + ", weight " + asMatrix.getWeight("Ana", "Math"));
        System.out.println("Cafeteria (no relations):   " + asMatrix.existsNode("Cafeteria"));

        // A CSV written by hand, following the template, read into a LIST
        Files.write(Paths.get("output/rooms.csv"), (GraphCsv.HEADER + "\n"
                + "101,Classroom,102,Classroom,10,HALLWAY\n"
                + "102,Classroom,Lab,Laboratory,15,HALLWAY\n"
                + "\"Library\",\"Room\",,,,\n").getBytes("UTF-8"));
        Graph<String> rooms = new GraphList<>(false);
        GraphCsv.read("output/rooms.csv", rooms);
        System.out.println("Rooms read:                 " + rooms.toString().replace("\n", " | "));

        // ====== ERRORS ======
        System.out.println("\n====== ERRORS ======");

        // Weight that isn't a number
        Files.write(Paths.get("output/bad.csv"), (GraphCsv.HEADER + "\n101,,102,,abc,\n").getBytes("UTF-8"));
        try {
            GraphCsv.read("output/bad.csv", new GraphList<>(true));
        } catch (GraphException e) {
            System.out.println(e.getMessage());
        }

        // Empty label
        try {
            school.setLabel("Ana", "  ");
        } catch (GraphException e) {
            System.out.println(e.getMessage());
        }

        // Negative weight can't be used as a distance
        try {
            Graph<String> negative = new GraphList<>(true);
            negative.addRelationship("A", "B", -3);
            Centrality.allCloseness(negative, Weighting.WEIGHTED, Direction.OUT);
        } catch (GraphException e) {
            System.out.println(e.getMessage());
        }
    }

    // "Ana=0.5  Luis=0.3  ..." for printing
    private static <T> String format(java.util.List<Map.Entry<T, Double>> entries) {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<T, Double> e : entries) {
            text.append(e.getKey()).append('=').append(round(e.getValue())).append("  ");
        }
        return text.toString();
    }

    // 3 decimals
    private static double round(double value) {
        return Math.round(value * 1000) / 1000.0;
    }


}