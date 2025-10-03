package Utils;

/**
 * Representa una unidad léxica (token) reconocida por el Analizador Léxico.
 */
public class Token {

    private String lexema;   // La cadena de texto real (ej: "while", "suma", "10")
    private int renglon;     // Número de línea donde se encuentra
    private int columna;     // Posición en la línea
    private int tipo;        // Código numérico del token (según TokensEnum)

    // --- Constructor ---
    public Token(String lexema, int renglon, int columna, int tipo) {
        this.lexema = lexema;
        this.renglon = renglon;
        this.columna = columna;
        this.tipo = tipo;
    }

    // --- Getters ---
    public String getLexema() {
        return lexema;
    }

    public int getRenglon() {
        return renglon;
    }

    public int getColumna() {
        return columna;
    }

    public int getTipo() {
        return tipo;
    }

    // --- Setters (opcionales) ---
    public void setLexema(String lexema) {
        this.lexema = lexema;
    }

    public void setRenglon(int renglon) {
        this.renglon = renglon;
    }

    public void setColumna(int columna) {
        this.columna = columna;
    }

    public void setTipo(int tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return "Token{" +
                "lexema='" + lexema + '\'' +
                ", tipo=" + tipo +
                ", linea=" + renglon +
                ", columna=" + columna +
                '}';
    }
}
