package tests;

import algorithms.Centrality;
import algorithms.Direction;
import algorithms.Traversal;
import algorithms.Weighting;
import exceptions.GraphException;
import io.GraphCsv;
import models.Graph;
import models.GraphList;
import models.GraphMatrix;
import visualization.GraphSchema;
import visualization.SchemaVisualizer;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class DemoEscuela {

    private static final Scanner in = new Scanner(System.in);
    private static Graph<String> grafo;

    public static void main(String[] args) {
        menuInicio();
        if (grafo == null) return; // eligió salir sin crear grafo

        menuPrincipal();
        System.out.println("¡Gracias! Fin de la demo.");
    }

    // Menú 1: ¿de dónde sale el grafo?

    private static void menuInicio() {
        while (grafo == null) {
            System.out.println("\n¿Cómo quieres empezar?");
            System.out.println("  1. Crear un grafo vacío (manual)");
            System.out.println("  2. Cargar un grafo desde un CSV");
            System.out.println("  3. Cargar el ejemplo de la clase (Viviana, Diana, ...)");
            System.out.println("  0. Salir");

            switch (leerTexto("Opción: ")) {
                case "1":
                    grafo = crearGrafoVacio();
                    System.out.println("Grafo vacío creado, hay que llenarlo.");
                    break;
                case "2":
                    Graph<String> g = crearGrafoVacio();
                    String archivo = leerTexto("Archivo CSV (Enter = escuela.csv): ");
                    if (archivo.isEmpty()) archivo = "escuela.csv";
                    try {
                        GraphCsv.read(archivo, g);
                        grafo = g;
                        System.out.println("Listo: " + grafo.getNodes().size() + " nodos cargados desde " + archivo);
                    } catch (GraphException e) {
                        System.out.println("No se pudo cargar el CSV -> " + e.getMessage());
                    }
                    break;
                case "3":
                    grafo = crearGrafoVacio();
                    cargarEjemplo(grafo);
                    System.out.println("Ejemplo cargado: " + grafo.getNodes().size() + " nodos.");
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    // Función para crear grafos sin nada aún
    private static Graph<String> crearGrafoVacio() {
        System.out.println("Representación:  1. Lista   2. Matriz");
        boolean matriz = leerTexto("Opción: ").equals("2");
        boolean dirigido = !leerTexto("¿Dirigido? (s/n, Enter = s): ").equalsIgnoreCase("n");

        Graph<String> g = matriz ? new GraphMatrix<>(dirigido) : new GraphList<>(dirigido);
        System.out.println("-> " + (matriz ? "GraphMatrix" : "GraphList") + (dirigido ? " dirigido" : " no dirigido"));
        return g;
    }

    // Menú 2: qué hacer con el grafo

    private static void menuPrincipal() {
        while (true) {
            System.out.println("\n----------------- MENÚ -----------------");
            System.out.println("  1. Ver el grafo");
            System.out.println("  2. Agregar nodo (nombre + etiqueta)");
            System.out.println("  3. Agregar relación (origen, destino, peso, tipo)");
            System.out.println("  4. Modificar el peso de una relación");
            System.out.println("  5. Cambiar la etiqueta de un nodo");
            System.out.println("  6. Borrar una relación");
            System.out.println("  7. Borrar un nodo");
            System.out.println("  8. Ruta más corta entre dos nodos");
            System.out.println("  9. Centralidad (degree, closeness, betweenness)");
            System.out.println(" 10. Ver esquema y guardar schema.png");
            System.out.println(" 11. Exportar a CSV");
            System.out.println("  0. Salir");

            String opcion = leerTexto("Opción: ");
            if (opcion.equals("0")) return;

            try {
                switch (opcion) {
                    case "1": verGrafo(); break;
                    case "2": agregarNodo(); break;
                    case "3": agregarRelacion(); break;
                    case "4": modificarPeso(); break;
                    case "5": cambiarEtiqueta(); break;
                    case "6": borrarRelacion(); break;
                    case "7": borrarNodo(); break;
                    case "8": rutaMasCorta(); break;
                    case "9": centralidad(); break;
                    case "10": esquema(); break;
                    case "11": exportar(); break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (GraphException e) {
                // MSG + clase de error
                System.out.println("ERROR (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            }
        }
    }

    // Acciones
    private static void verGrafo() {
        // Polimorfismo: cada clase usa su propio toString
        System.out.println("\n" + grafo.getClass().getSimpleName() + ":");
        System.out.println(grafo);

        // Lo que toString no muestra: etiquetas y tipos de relación
        System.out.println("\nNodos por etiqueta:");
        for (String etiqueta : grafo.getAllLabels()) {
            System.out.println("  :" + etiqueta + " -> " + grafo.getNodesByLabel(etiqueta));
        }
        System.out.println("\nRelaciones:");
        grafo.forEachRelationship((origen, destino, peso) -> {
            String tipo = grafo.getRelationshipType(origen, destino);
            System.out.println("  " + origen + " -[" + (tipo == null ? "?" : tipo) + ", " + peso + "]-> " + destino);
        });
    }

    private static void agregarNodo() {
        String nombre = leerTexto("Nombre del nodo: ");
        String etiqueta = leerTexto("Etiqueta (Alumno, Profesor, Materia, Proyecto...): ");
        grafo.addNode(nombre, etiqueta);
        System.out.println("Nodo agregado: " + nombre + " (:" + etiqueta + ")");
    }

    private static void agregarRelacion() {
        String origen = leerTexto("Origen: ");
        String destino = leerTexto("Destino: ");
        double peso = leerNumero("Peso (horas por semana, Enter = 1): ", 1.0);
        String tipo = leerTexto("Tipo (CURSA, IMPARTE, ASESORA..., Enter = sin tipo): ");

        if (tipo.isEmpty()) grafo.addRelationship(origen, destino, peso);
        else grafo.addRelationship(origen, destino, peso, tipo);
        System.out.println("Relación agregada: " + origen + " -> " + destino);
    }

    private static void modificarPeso() {
        String origen = leerTexto("Origen: ");
        String destino = leerTexto("Destino: ");
        System.out.println("Peso actual: " + grafo.getWeight(origen, destino));
        grafo.setWeight(origen, destino, leerNumero("Nuevo peso: ", 1.0));
        System.out.println("Peso actualizado.");
    }

    private static void cambiarEtiqueta() {
        String nodo = leerTexto("Nodo: ");
        System.out.println("Etiqueta actual: " + grafo.getLabel(nodo));
        grafo.setLabel(nodo, leerTexto("Nueva etiqueta: "));
        System.out.println("Etiqueta actualizada.");
    }

    private static void borrarRelacion() {
        grafo.removeRelationship(leerTexto("Origen: "), leerTexto("Destino: "));
        System.out.println("Relación borrada (si existía).");
    }

    private static void borrarNodo() {
        grafo.removeNode(leerTexto("Nodo: "));
        System.out.println("Nodo borrado junto con sus relaciones (si existía).");
    }

    private static void rutaMasCorta() {
        String origen = leerTexto("Desde: ");
        String destino = leerTexto("Hasta: ");
        // Dijkstra usando los pesos como distancia
        List<String> ruta = Traversal.shortestPath(grafo, origen, destino);

        if (ruta.isEmpty()) {
            System.out.println("No hay forma de llegar de " + origen + " a " + destino + ".");
            return;
        }
        System.out.println("Ruta: " + String.join(" -> ", ruta));
        System.out.println("Distancia total: " + Traversal.dijkstra(grafo, origen).get(destino));
    }

    // usar los enums de centralidad
    private static void centralidad() {
        Weighting w = elegir("¿Cómo medir?", Weighting.values());
        Direction d = elegir("¿En qué dirección?", Direction.values());

        System.out.println("\nDegree (cuántas relaciones tiene cada nodo):");
        imprimirTop(Centrality.allDegree(grafo));
        System.out.println("\nCloseness (qué tan cerca está de los demás):");
        imprimirTop(Centrality.allCloseness(grafo, w, d));
        System.out.println("\nBetweenness (qué tanto funciona como puente):");
        imprimirTop(Centrality.betweenness(grafo, w, d));
    }

    private static void esquema() {
        GraphSchema schema = GraphSchema.of(grafo);
        System.out.print(schema);
        String archivo = leerTexto("Nombre del PNG (Enter = schema.png): ");
        if (archivo.isEmpty()) archivo = "schema.png";
        SchemaVisualizer.saveImage(schema, archivo);
        System.out.println("Imagen guardada en " + archivo);
    }

    private static void exportar() {
        String archivo = leerTexto("Nombre del CSV (Enter = grafo_exportado.csv): ");
        if (archivo.isEmpty()) archivo = "grafo_exportado.csv";
        GraphCsv.write(grafo, archivo);
        System.out.println("Grafo exportado a " + archivo);
    }

    // Ejemplo de la clase

    private static void cargarEjemplo(Graph<String> g) {
        g.addNode("Viviana", "Alumno");
        g.addNode("Diana", "Alumno");
        g.addNode("Mateo", "Alumno");
        g.addNode("Sofía", "Alumno");
        g.addNode("Iván Piza", "Profesor");
        g.addNode("Laura", "Profesor");
        g.addNode("POO", "Materia");
        g.addNode("Machine Learning", "Materia");
        g.addNode("Estadística", "Materia");
        g.addNode("Clasificador de Spam", "Proyecto");

        // Peso = horas por semana
        g.addRelationship("Iván Piza", "POO", 4, "IMPARTE");
        g.addRelationship("Laura", "Machine Learning", 4, "IMPARTE");
        g.addRelationship("Laura", "Estadística", 3, "IMPARTE");

        g.addRelationship("Viviana", "POO", 5, "CURSA");
        g.addRelationship("Viviana", "Machine Learning", 4, "CURSA");
        g.addRelationship("Diana", "POO", 5, "CURSA");
        g.addRelationship("Diana", "Estadística", 3, "CURSA");
        g.addRelationship("Mateo", "Machine Learning", 4, "CURSA");
        g.addRelationship("Mateo", "Estadística", 3, "CURSA");
        g.addRelationship("Sofía", "POO", 5, "CURSA");

        g.addRelationship("Viviana", "Diana", 1, "AMISTAD");
        g.addRelationship("Diana", "Viviana", 1, "AMISTAD");
        g.addRelationship("Mateo", "Sofía", 1, "AMISTAD");

        g.addRelationship("Iván Piza", "Viviana", 1, "ASESORA");
        g.addRelationship("Viviana", "Clasificador de Spam", 6, "TRABAJA_EN");
        g.addRelationship("Mateo", "Clasificador de Spam", 6, "TRABAJA_EN");
        g.addRelationship("Clasificador de Spam", "Machine Learning", 1, "APLICA");
        g.addRelationship("Machine Learning", "Estadística", 1, "REQUIERE");
    }

    // Utilidades de entrada

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static double leerNumero(String mensaje, double porDefecto) {
        while (true) {
            String texto = leerTexto(mensaje);
            if (texto.isEmpty()) return porDefecto;
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("Eso no es un número, intenta otra vez.");
            }
        }
    }

    // Método para elegir de cualquier enum (Weighting, Direction...)
    private static <E extends Enum<E>> E elegir(String titulo, E[] opciones) {
        System.out.println(titulo);
        for (int i = 0; i < opciones.length; i++) {
            System.out.println("  " + (i + 1) + ". " + opciones[i]);
        }
        while (true) {
            String texto = leerTexto("Opción (Enter = 1): ");
            if (texto.isEmpty()) return opciones[0];
            try {
                int i = Integer.parseInt(texto);
                if (i >= 1 && i <= opciones.length) return opciones[i - 1];
            } catch (NumberFormatException ignored) {
                // se vuelve a preguntar
            }
            System.out.println("Opción no válida.");
        }
    }

    // Top 5 de una métrica, del más alto al más bajo
    private static <N extends Number> void imprimirTop(Map<String, N> puntajes) {
        for (Map.Entry<String, N> e : Centrality.top(puntajes, 5)) {
            System.out.printf("  %-22s %.3f%n", e.getKey(), e.getValue().doubleValue());
        }
    }
}