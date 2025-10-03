package Utils;

/**
 * Representa un identificador (variable, clase, función) en la Tabla de Símbolos.
 */
public class Simbolo {

    private String identificador;   // Nombre (ej: "miVariable")
    private String tipoDato;        // Tipo de dato declarado (ej: "int", "boolean", "String")
    private int posicion;           // Línea de declaración o uso
    private String valor;           // Valor asignado o expresión (ej: "5", "a + 3", "null")

    // --- Constructores ---
    public Simbolo(String identificador, String tipoDato, int posicion, String valor) {
        this.identificador = identificador;
        this.tipoDato = tipoDato;
        this.posicion = posicion;
        this.valor = valor;
    }

    public Simbolo() {
        this("", "", 0, "");
    }

    // --- Getters y Setters ---
    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getTipoDato() {
        return tipoDato;
    }

    public void setTipoDato(String tipoDato) {
        this.tipoDato = tipoDato;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "Simbolo{" +
                "id='" + identificador + '\'' +
                ", tipo='" + tipoDato + '\'' +
                ", linea=" + posicion +
                ", valor='" + valor + '\'' +
                '}';
    }
}
