package io;

import exceptions.CsvException;
import models.Graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/*
Save a graph to CSV, or build a graph from a CSV.

The CSV only has text, so when READING you tell it how to turn text into a node:
    s -> s               (String nodes)
    Integer::parseInt    (Integer nodes)

And you choose the graph type with a "factory" (a lambda that creates an empty graph):
    Graph<String> g = GraphCsv.read(Path.of("edges.csv"), CsvFormat.EDGE_LIST,
                                    s -> s, () -> new GraphMatrix<>(true));
*/

public class GraphCsv {

    // ====================
    // Write
    // ====================

    /*
    Every line of the file is built as a String and stored in a List, and then the whole List is saved into the file.

    EDGE_LIST: each line represents one relationship
        origin,destination,weight,type
        Kim Dokja,Bruno,1.0,OWNS
        Kim Dokja,Han Sooyoung,4.0,          <- no type, the last cell stays empty

    ADJACENCY_MATRIX: each line represents one node (the origin), each column
    is a destination and the cell has the weight. Empty cell = no relationship
        ,A,B,C                               <- header: the corner is empty, then every node
        A,,5.0,2.0                           <- A -> B (5.0), A -> C (2.0)
    */
    public static <T> void write(Graph<T> graph, Path file, CsvFormat format) {
        List<String> lines = new ArrayList<>();

        if (format == CsvFormat.EDGE_LIST) {
            lines.add("origin,destination,weight,type");

            // forEachRelationship gives us every relationship once (origin, destination, weight)
            graph.forEachRelationship((origin, destination, weight) -> {
                String type = graph.getRelationshipType(origin, destination);
                lines.add(origin + "," + destination + "," + weight + "," + (type == null ? "" : type));
            });
        } else {
            // Rows and columns use the same node order, so the matrix stays square
            List<T> nodes = new ArrayList<>(graph.getNodes());

            String header = "";
            for (T node : nodes) header += "," + node;
            lines.add(header);

            for (T row : nodes) {
                String line = row.toString();
                for (T col : nodes) {
                    line += "," + (graph.existsRelationship(row, col) ? graph.getWeight(row, col) : "");
                }
                lines.add(line);
            }
        }
        save(file, lines);
    }

    /*
    Nodes file: each line represents one node and its label
        node,label
        Bruno,Animal
        Star Stream,                         <- node without label

    It exists because the relationships file has no labels,
    and it doesn't include nodes that have no relationships.
    */
    public static <T> void writeNodes(Graph<T> graph, Path file) {
        List<String> lines = new ArrayList<>();
        lines.add("node,label");
        for (T node : graph.getNodes()) {
            String label = graph.getLabel(node);
            lines.add(node + "," + (label == null ? "" : label));
        }
        save(file, lines);
    }

    // ====================
    // Read
    // ====================

    /*
    Builds a graph from a relationships file.
    The factory creates the empty graph (List or Matrix) and the format decides how the file is read.
    The nodes are created automatically by addRelationship.
    */
    public static <T> Graph<T> read(Path file, CsvFormat format, Function<String, T> parser,
                                    Supplier<Graph<T>> factory) {
        Graph<T> graph = factory.get();

        if (format == CsvFormat.EDGE_LIST) {
            readEdgeList(graph, file, parser);
        } else {
            readMatrix(graph, file, parser);
        }
        return graph;
    }

    /*
    Same as above, plus the nodes file: it brings back the labels
    and the nodes that have no relationships.
    */
    public static <T> Graph<T> read(Path edgesFile, Path nodesFile, CsvFormat format,
                                    Function<String, T> parser, Supplier<Graph<T>> factory) {
        Graph<T> graph = read(edgesFile, format, parser, factory);

        List<String> lines = load(nodesFile);
        for (int i = 1; i < lines.size(); i++) { // line 0 is the header
            String[] cells = lines.get(i).split(",", -1);
            T node = parser.apply(clean(cells[0]));
            graph.addNode(node); // if it already exists, nothing happens
            if (cells.length > 1 && !clean(cells[1]).isEmpty()) {
                graph.setLabel(node, clean(cells[1]));
            }
        }
        return graph;
    }

    /*
    EDGE_LIST: each line is one relationship -> one addRelationship.
    Weight and type are optional: no weight = 1.0, no type = relationship without name.
    */
    private static <T> void readEdgeList(Graph<T> graph, Path file, Function<String, T> parser) {
        List<String> lines = load(file);
        for (int i = 1; i < lines.size(); i++) { // line 0 is the header
            if (lines.get(i).trim().isEmpty()) continue;

            // "Kim Dokja,Bruno,1.0,OWNS" -> ["Kim Dokja", "Bruno", "1.0", "OWNS"]
            String[] cells = lines.get(i).split(",", -1); // -1 keeps empty cells at the end
            if (cells.length < 2) throw CsvException.malformed(i + 1, "needs at least origin,destination");

            T origin = parser.apply(clean(cells[0]));
            T destination = parser.apply(clean(cells[1]));

            double weight = 1.0;
            if (cells.length > 2 && !clean(cells[2]).isEmpty()) {
                weight = toNumber(cells[2], i + 1); // i + 1 = line number as you see it in the file
            }
            graph.addRelationship(origin, destination, weight);

            if (cells.length > 3 && !clean(cells[3]).isEmpty()) {
                graph.setRelationshipType(origin, destination, clean(cells[3]));
            }
        }
    }

    /*
    ADJACENCY_MATRIX: the header says which node is in each column,
    and each line is one origin node. Every cell with a number is one relationship
    origin -> node of that column.
    */
    private static <T> void readMatrix(Graph<T> graph, Path file, Function<String, T> parser) {
        List<String> lines = load(file);

        // Header ",A,B,C": column 0 is the empty corner, the rest are the nodes
        String[] header = lines.get(0).split(",", -1);
        List<T> columns = new ArrayList<>();
        for (int c = 1; c < header.length; c++) {
            T node = parser.apply(clean(header[c]));
            columns.add(node);
            graph.addNode(node);
        }

        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).trim().isEmpty()) continue;
            String[] cells = lines.get(i).split(",", -1);

            // Every line must have the same number of columns as the header
            if (cells.length != header.length) {
                throw CsvException.malformed(i + 1, "expected " + header.length + " columns");
            }

            T origin = parser.apply(clean(cells[0]));
            for (int c = 1; c < cells.length; c++) {
                if (!clean(cells[c]).isEmpty()) {
                    // cell c is column c - 1 of the list, because column 0 has the origin's name
                    graph.addRelationship(origin, columns.get(c - 1), toNumber(cells[c], i + 1));
                }
            }
        }
    }

    // ====================
    // Helpers
    // ====================

    // A cell without the spaces and the quotes around it: "\"Kim Dokja\"" -> "Kim Dokja"
    private static String clean(String cell) {
        String text = cell.trim();
        if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1);
        }
        return text;
    }

    // Text -> number. If it isn't a number ("abc"), the error says in which line it was
    private static double toNumber(String text, int lineNumber) {
        try {
            return Double.parseDouble(clean(text));
        } catch (NumberFormatException e) {
            throw CsvException.invalidValue(lineNumber, text, e);
        }
    }

    // The whole file as a List, one String per line
    private static List<String> load(Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            // IOException forces try/catch everywhere, so it's turned into our own exception
            throw CsvException.io(file, e);
        }
    }

    // Writes the List into the file, one String per line (creates or overwrites it)
    private static void save(Path file, List<String> lines) {
        try {
            Files.write(file, lines);
        } catch (IOException e) {
            throw CsvException.io(file, e);
        }
    }
}