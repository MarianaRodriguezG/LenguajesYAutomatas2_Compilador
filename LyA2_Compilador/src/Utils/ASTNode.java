package Utils;

import java.util.ArrayList;

public class ASTNode {

    private final String etiqueta;
    private final ArrayList<ASTNode> hijos;

    public ASTNode(String etiqueta) {
        this.etiqueta = etiqueta;
        this.hijos = new ArrayList<>();
    }

    public void addChild(ASTNode child) {
        this.hijos.add(child);
    }

    public ASTNode addChild(String etiqueta) {
        ASTNode nuevoHijo = new ASTNode(etiqueta);
        this.hijos.add(nuevoHijo);
        return nuevoHijo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public ArrayList<ASTNode> getHijos() {
        return hijos;
    }

    @Override
    public String toString() {
        return toString(0);
    }

    private String toString(int nivel) {
        StringBuilder sb = new StringBuilder();
        // sangría
        sb.append("  ".repeat(Math.max(0, nivel)));
        sb.append(etiqueta).append("\n");
        for (ASTNode hijo : hijos) {
            sb.append(hijo.toString(nivel + 1));
        }
        return sb.toString();
    }
}
