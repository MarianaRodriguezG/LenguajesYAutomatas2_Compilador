package modelo;

import Utils.TokensEnum;
import Utils.Token;
import Utils.ASTNode;
import java.util.ArrayList;

public class AnalisisSintactico {

    private final ArrayList<Token> tokens;
    private final ArrayList<String> erroresSintacticos;
    private int puntero;
    private Token tokenActual;
    private ASTNode rootNode;

    public AnalisisSintactico(ArrayList<Token> tokens) {
        this.tokens = tokens;
        this.erroresSintacticos = new ArrayList<>();
        this.puntero = 0;
        this.rootNode = null;

        if (!tokens.isEmpty()) {
            tokenActual = tokens.get(puntero);
            this.rootNode = analizar();
        } else {
            erroresSintacticos.add("Error Sintáctico: Código vacío después del análisis léxico.");
        }
    }

    private ASTNode analizar() {
        ASTNode programaNode = programa();
        if (tokenActual != null) {
            error("Fin de Archivo", "Se esperaban fin de archivo.");
        }
        return programaNode;
    }

    private void error(String esperado, String mensaje) {
        String lexema = (tokenActual != null) ? tokenActual.getLexema() : "EOF";
        int renglon = (tokenActual != null) ? tokenActual.getRenglon() : -1;
        int columna = (tokenActual != null) ? tokenActual.getColumna() : -1;
        erroresSintacticos.add(String.format("Error Sintáctico en línea %d, col %d: Se esperaba %s, encontrado: %s. %s",
                renglon, columna, esperado, lexema, mensaje));
        avanzar();
    }

    private void avanzar() {
        puntero++;
        tokenActual = (puntero < tokens.size()) ? tokens.get(puntero) : null;
    }

    private ASTNode consumir(TokensEnum esperado) {
        if (tokenActual != null && tokenActual.getTipo() == esperado.getCodigo()) {
            ASTNode nodo = new ASTNode(tokenActual.getLexema() + " (" + esperado.name() + ")");
            avanzar();
            return nodo;
        } else {
            error(esperado.name(), "Token inesperado.");
            return new ASTNode("Error: " + esperado.name());
        }
    }

    private boolean coincide(TokensEnum... tipos) {
        if (tokenActual == null) return false;
        for (TokensEnum tipo : tipos) {
            if (tokenActual.getTipo() == tipo.getCodigo()) return true;
        }
        return false;
    }

    // --- GRAMÁTICA ---
    private ASTNode programa() {
        ASTNode nodo = new ASTNode("PROGRAMA");
        if (coincide(TokensEnum.MA)) nodo.addChild(consumir(TokensEnum.MA));
        nodo.addChild(consumir(TokensEnum.CL));
        nodo.addChild(consumir(TokensEnum.ID));
        nodo.addChild(consumir(TokensEnum.LLA));
        nodo.addChild(sentencias());
        nodo.addChild(consumir(TokensEnum.LLC));
        return nodo;
    }

    private ASTNode sentencias() {
        ASTNode nodo = new ASTNode("SENTENCIAS");
        while (coincide(TokensEnum.TD, TokensEnum.ID, TokensEnum.PRIF, TokensEnum.PRW)) {
            if (coincide(TokensEnum.TD)) nodo.addChild(declaracion());
            else if (coincide(TokensEnum.ID)) nodo.addChild(asignacion());
            else if (coincide(TokensEnum.PRIF, TokensEnum.PRW)) nodo.addChild(estructuraControl());
            else break;
        }
        return nodo;
    }

    private ASTNode declaracion() {
        ASTNode nodo = new ASTNode("DECLARACION");
        nodo.addChild(consumir(TokensEnum.TD));
        nodo.addChild(consumir(TokensEnum.ID));
        if (coincide(TokensEnum.ODA)) {
            nodo.addChild(consumir(TokensEnum.ODA));
            nodo.addChild(expresion());
        }
        nodo.addChild(consumir(TokensEnum.FI));
        return nodo;
    }

    private ASTNode asignacion() {
        ASTNode nodo = new ASTNode("ASIGNACION");
        nodo.addChild(consumir(TokensEnum.ID));
        nodo.addChild(consumir(TokensEnum.ODA));
        nodo.addChild(expresion());
        nodo.addChild(consumir(TokensEnum.FI));
        return nodo;
    }

    private ASTNode estructuraControl() {
        return coincide(TokensEnum.PRIF) ? ifStatement() : whileLoop();
    }

    private ASTNode ifStatement() {
        ASTNode nodo = new ASTNode("IF");
        nodo.addChild(consumir(TokensEnum.PRIF));
        nodo.addChild(consumir(TokensEnum.PA));
        nodo.addChild(expresion());
        nodo.addChild(consumir(TokensEnum.PC));
        nodo.addChild(consumir(TokensEnum.LLA));
        nodo.addChild(sentencias());
        nodo.addChild(consumir(TokensEnum.LLC));
        if (coincide(TokensEnum.PRE)) {
            nodo.addChild(consumir(TokensEnum.PRE));
            nodo.addChild(consumir(TokensEnum.LLA));
            nodo.addChild(sentencias());
            nodo.addChild(consumir(TokensEnum.LLC));
        }
        return nodo;
    }

    private ASTNode whileLoop() {
        ASTNode nodo = new ASTNode("WHILE");
        nodo.addChild(consumir(TokensEnum.PRW));
        nodo.addChild(consumir(TokensEnum.PA));
        nodo.addChild(expresion());
        nodo.addChild(consumir(TokensEnum.PC));
        nodo.addChild(consumir(TokensEnum.LLA));
        nodo.addChild(sentencias());
        nodo.addChild(consumir(TokensEnum.LLC));
        return nodo;
    }

    private ASTNode expresion() {
        ASTNode nodo = new ASTNode("EXPRESION");
        nodo.addChild(factor());
        return nodo;
    }

    private ASTNode factor() {
        if (coincide(TokensEnum.ID, TokensEnum.VTE, TokensEnum.VTF, TokensEnum.VTC, TokensEnum.VTS, TokensEnum.VTB)) {
            ASTNode nodo = new ASTNode("FACTOR");
            nodo.addChild(new ASTNode(tokenActual.getLexema()));
            avanzar();
            return nodo;
        } else {
            error("FACTOR", "Token inesperado.");
            return new ASTNode("FACTOR_INVALIDO");
        }
    }

    public ArrayList<String> getErroresSintacticos() {
        return erroresSintacticos;
    }

    public ASTNode getRootNode() {
        return rootNode;
    }
}
