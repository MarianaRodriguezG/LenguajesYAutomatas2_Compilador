package modelo;

import Utils.ASTNode;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.atomic.AtomicInteger;

public class GraphvizGenerator {

    private final ASTNode root;
    private final String dotFileName = "ast_output.dot";
    private final String imageFileName = "ast_output.png";

    public GraphvizGenerator(ASTNode root) {
        this.root = root;
    }

    public boolean generateGraph() {
        if (root == null) {
            System.err.println("Error: El nodo raíz del AST es nulo.");
            return false;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(dotFileName))) {
            writer.println("digraph AST {");
            writer.println("    rankdir=TB;");
            writer.println("    node [shape=box, style=\"filled\", color=\"#B8DFE6\"];");

            AtomicInteger nodeIdCounter = new AtomicInteger(0);
            generarNodosYAristas(writer, root, nodeIdCounter);

            writer.println("}");
            System.out.println("Archivo DOT generado: " + dotFileName);
        } catch (IOException e) {
            System.err.println("Error al escribir archivo DOT: " + e.getMessage());
            return false;
        }

        return ejecutarGraphviz();
    }

    private String generarNodosYAristas(PrintWriter writer, ASTNode nodoActual, AtomicInteger nodeIdCounter) {
        int currentNodeId = nodeIdCounter.getAndIncrement();
        String currentId = "N" + currentNodeId;

        String label = nodoActual.getEtiqueta()
                .replace("\"", "\\\"")
                .replace("\n", "\\n");

        writer.printf("    %s [label=\"%s\"];\n", currentId, label);

        for (ASTNode hijo : nodoActual.getHijos()) {
            String childId = generarNodosYAristas(writer, hijo, nodeIdCounter);
            writer.printf("    %s -> %s;\n", currentId, childId);
        }

        return currentId;
    }

    private boolean ejecutarGraphviz() {
        String[] command = {"dot", "-Tpng", dotFileName, "-o", imageFileName};

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                System.out.println("AST generado con éxito: " + imageFileName);
                return true;
            } else {
                System.err.println("Error al ejecutar Graphviz (exit=" + exitCode + ")");
                return false;
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Error ejecutando Graphviz: " + e.getMessage());
            return false;
        }
    }
}
