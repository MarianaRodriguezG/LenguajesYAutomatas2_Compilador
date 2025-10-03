package controlador;

import Utils.ASTNode;
import Utils.Cuadruplo;
import Utils.Token;
import modelo.*;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Controlador {

    private final AnalisisLexico analizadorLexico;
    private TablaSimbolos tablaSimbolos;
    private AnalisisSemantico analizadorSemantico;
    private CodigoIntermedio codigoIntermedio;
    private AnalisisSintactico analizadorSintactico;
    private ArrayList<Token> tokensGenerados;
    private ArrayList<String> erroresGlobales;
    private String codigoDepurado;
    private String astStatus;

    public Controlador() {
        this.analizadorLexico = new AnalisisLexico();
        this.tokensGenerados = new ArrayList<>();
        this.erroresGlobales = new ArrayList<>();
        this.astStatus = "AST: No generado";
    }

    public void iniciarCompilacion(String codigoCompleto) {
        erroresGlobales.clear();
        this.codigoIntermedio = null;
        this.analizadorSintactico = null;
        this.astStatus = "AST: No generado";

        // --- 1. PRE-PROCESAMIENTO ---
        this.codigoDepurado = depurarCodigo(codigoCompleto);

        // --- 2. FASE LÉXICA ---
        try {
            analizadorLexico.analizar(codigoDepurado);
            tokensGenerados = analizadorLexico.getListaTokens();
            erroresGlobales.addAll(analizadorLexico.getErroresLexicos());
        } catch (Exception e) {
            erroresGlobales.add("ERROR FATAL en Analizador Léxico: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        if (!analizadorLexico.getErroresLexicos().isEmpty()) {
            return; // si hay errores léxicos, paramos
        }

        // --- 3. FASE SINTÁCTICA + AST ---
        analizadorSintactico = new AnalisisSintactico(tokensGenerados);
        erroresGlobales.addAll(analizadorSintactico.getErroresSintacticos());
        generarAST(analizadorSintactico.getRootNode());

        if (!analizadorSintactico.getErroresSintacticos().isEmpty()) {
            return; // si hay errores sintácticos, paramos
        }

        // --- 4. TABLA DE SÍMBOLOS ---
        tablaSimbolos = new TablaSimbolos(tokensGenerados);

        // --- 5. FASE SEMÁNTICA ---
        analizadorSemantico = new AnalisisSemantico(tablaSimbolos);
        erroresGlobales.addAll(analizadorSemantico.getErroresSemanticos());

        // --- 6. GENERACIÓN DE CÓDIGO INTERMEDIO ---
        if (analizadorSemantico.getErroresSemanticos().isEmpty()) {
            this.codigoIntermedio = new CodigoIntermedio(tablaSimbolos.getListaSimbolos());
        }
    }

    // ----------------- PRE/POST-PROCESAMIENTO -----------------

    public int contarComentarios(String codigo) {
        int conteo = 0;

        // Comentarios de bloque
        Pattern patronBloque = Pattern.compile("/\\*(.|[\\r\\n])*?\\*/", Pattern.DOTALL);
        Matcher matcherBloque = patronBloque.matcher(codigo);
        while (matcherBloque.find()) {
            conteo++;
        }

        // Comentarios de línea
        Pattern patronLinea = Pattern.compile("//.*");
        Matcher matcherLinea = patronLinea.matcher(codigo);
        while (matcherLinea.find()) {
            conteo++;
        }

        return conteo;
    }

    private String depurarCodigo(String codigo) {
        // Eliminar comentarios de bloque
        codigo = codigo.replaceAll("/\\*(.|[\\r\\n])*?\\*/", "");

        // Eliminar comentarios de línea
        codigo = codigo.replaceAll("//.*[\\r\\n]+", "");

        // Compactar espacios y saltos de línea
        codigo = codigo.replaceAll("^[ \t]*\\r?\\n", "");
        codigo = codigo.replaceAll("\\r?\\n[ \t]*\\r?\\n", "\n");
        codigo = codigo.replaceAll("(?<=\\r?\\n)[ \t]*", "");
        codigo = codigo.replaceAll("[ \t]+", " ");

        return codigo.trim();
    }

    private void generarAST(ASTNode rootNode) {
        if (rootNode != null) {
            GraphvizGenerator generator = new GraphvizGenerator(rootNode);
            boolean ok = generator.generateGraph();
            this.astStatus = ok ? "AST generado correctamente" : "Error al generar AST";
        } else {
            this.astStatus = "AST: no generado (árbol vacío)";
        }
    }

    // ----------------- GETTERS -----------------

    public ArrayList<Token> getTokensGenerados() {
        return tokensGenerados;
    }

    public ArrayList<String> getErroresGlobales() {
        return erroresGlobales;
    }

    public String getCodigoDepurado() {
        return codigoDepurado;
    }

    public TablaSimbolos getTablaSimbolos() {
        return tablaSimbolos;
    }

    public ArrayList<Cuadruplo> getCuadruplosGenerados() {
        return (codigoIntermedio != null) ? codigoIntermedio.getListaCuadruplos() : new ArrayList<>();
    }

    public String getASTStatus() {
        return astStatus;
    }
}
