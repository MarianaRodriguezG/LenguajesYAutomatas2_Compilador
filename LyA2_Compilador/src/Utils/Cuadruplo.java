package Utils;

/**
 * Representa una operación atómica de tres direcciones (cuádruplo) 
 * en el Código Intermedio.
 */
public class Cuadruplo {

    private String operador;    // Ej: "+", "*", ":=", "if_false"
    private String operando1;   // Primer operando/argumento (ej: "a", "5", "t1")
    private String operando2;   // Segundo operando/argumento (ej: "b", "")
    private String resultado;   // Destino o variable temporal (ej: "t1", "x")

    /**
     * Constructor para inicializar los cuatro campos del cuádruplo.
     */
    public Cuadruplo(String operador, String operando1, String operando2, String resultado) {
        this.operador = operador;
        this.operando1 = operando1;
        this.operando2 = operando2;
        this.resultado = resultado;
    }

    // --- Getters ---
    public String getOperador() {
        return operador;
    }

    public String getOperando1() {
        return operando1;
    }

    public String getOperando2() {
        return operando2;
    }

    public String getResultado() {
        return resultado;
    }

    // --- Setters ---
    public void setOperador(String operador) {
        this.operador = operador;
    }

    public void setOperando1(String operando1) {
        this.operando1 = operando1;
    }

    public void setOperando2(String operando2) {
        this.operando2 = operando2;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    @Override
    public String toString() {
        // Ejemplo de impresión: (+: a, b -> t1)
        return "(" + operador + ": " + operando1 + ", " + operando2 + " -> " + resultado + ")";
    }
}
