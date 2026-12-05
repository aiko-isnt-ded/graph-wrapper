package io;

import exceptions.CsvException;
import models.Graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/*
Save a graph to a CSV file, or load a graph from one.
Template (always these 6 columns):

    origin,origin_label,destination,destination_label,weight,type

    Ana,Student,Math,Course,5.0,ENROLLED_IN
    Ana,Student,Luis,Student,1.0,FRIENDS_WITH
    Cafeteria,,,,,

  - Each line represents one relationship: origin -> destination
  - The labels go next to each node (empty = node without label)
  - weight is optional (empty = 1.0), type is optional (empty = relationship without name)
  - A line with only origin (and its label) is a node with no relationships

Usage:
    GraphCsv.write(graph, "school.csv");

    Graph<String> graph = new GraphMatrix<>(true);   // or new GraphList<>(true)
    GraphCsv.read("school.csv", graph);
*/

public class GraphCsv {

    public static final String HEADER = "origin,origin_label,destination,destination_label,weight,type";

    // ====================
    // Write
    // ====================

    /*
    Every line of the file is built as a String inside a List, then the whole List is saved into the file.
    */
    public static void write(Graph<String> graph, String fileName) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);

        // One line per relationship
        graph.forEachRelationship((origin, destination, weight) -> {
            String type = graph.getRelationshipType(origin, destination);
            lines.add(origin + "," + text(graph.getLabel(origin)) + ","
                    + destination + "," + text(graph.getLabel(destination)) + ","
                    + weight + "," + text(type));
        });

        // Nodes without relationships: only origin and its label
        for (String node : graph.getNodes()) {
            if (graph.getTargets(node).isEmpty() && graph.getOrigins(node).isEmpty()) {
                lines.add(node + "," + text(graph.getLabel(node)) + ",,,,");
            }
        }

        try {
            Files.write(Paths.get(fileName), lines);
        } catch (IOException e) {
            throw CsvException.io(fileName, e);
        }
    }

    // ====================
    // Read
    // ====================

    /*
    Each line: create the origin, create the destination (if there is one),
    then the relationship between them.
    */
    public static void read(String fileName, Graph<String> graph) {
        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(fileName));
        } catch (IOException e) {
            throw CsvException.io(fileName, e);
        }

        for (int i = 1; i < lines.size(); i++) { // line 0 is the header
            if (lines.get(i).trim().isEmpty()) continue;

            // Template -> 6 cells
            String[] cells = lines.get(i).split(",", -1); // -1 keeps empty cells at the end
            if (cells.length != 6) {
                throw CsvException.malformed(i + 1, "expected 6 columns but got " + cells.length);
            }

            String origin = clean(cells[0]);
            String originLabel = clean(cells[1]);
            String destination = clean(cells[2]);
            String destinationLabel = clean(cells[3]);
            String weight = clean(cells[4]);
            String type = clean(cells[5]);

            if (origin.isEmpty()) throw CsvException.malformed(i + 1, "origin can't be empty");
            addNode(graph, origin, originLabel);

            // Only origin -> it was a node without relationships
            if (destination.isEmpty()) continue;
            addNode(graph, destination, destinationLabel);

            // i + 1 = line number as you see it in the file
            double w = weight.isEmpty() ? 1.0 : toNumber(weight, i + 1);
            graph.addRelationship(origin, destination, w);
            if (!type.isEmpty()) graph.setRelationshipType(origin, destination, type);
        }
    }

    // ====================
    // Helpers
    // ====================

    // Creates the node and sets label
    private static void addNode(Graph<String> graph, String node, String label) {
        graph.addNode(node);
        if (!label.isEmpty()) graph.setLabel(node, label);
    }

    // null -> "" so empty values become empty cells instead of the word "null"
    private static String text(String value) {
        return value == null ? "" : value;
    }

    // A cell without spaces and without the quotes around it: "\"Ana\"" -> "Ana"
    private static String clean(String cell) {
        String text = cell.trim();
        if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1);
        }
        return text;
    }

    // "5.0" -> 5.0. If it isn't a number ("abc"), the error says in which line it was
    private static double toNumber(String text, int lineNumber) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw CsvException.invalidValue(lineNumber, text, e);
        }
    }
}