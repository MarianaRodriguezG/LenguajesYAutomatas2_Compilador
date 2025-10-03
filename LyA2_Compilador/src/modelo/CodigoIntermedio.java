package modelo;

import Utils.Cuadruplo;
import Utils.Simbolo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CodigoIntermedio {

    private final ArrayList<Simbolo> listaSimbolos;
    private final ArrayList<Cuadruplo> listaCuadruplos;
    private int contadorTmp = 1;

    // Precedencias
    private static final List<String> OPERADORES_ALTA = Arrays.asList("*", "/");
    private static final List<String> OPERADORES_BAJA = Arrays.asList("+", "-");

    public CodigoIntermedio(ArrayList<Simbolo> listaSimbolos) {
        this.listaSimbolos = listaSimbolos;
        this.listaCuadruplos = new ArrayList<>();
        generarCuadruplos();
    }

    /**
     * Itera sobre los símbolos y genera cuádruplos para expresiones.
     */
    private void generarCuadruplos() {
        contadorTmp = 1;

        for (Simbolo simbolo : listaSimbolos) {
            String expresion = simbolo.getValor();

            if (expresion != null && expresion.trim().contains(" ")) {
                ArrayList<String> elementos = new ArrayList<>(Arrays.asList(expresion.trim().split("\\s+")));

                procesarExpresiones(elementos, OPERADORES_ALTA);
                procesarExpresiones(elementos, OPERADORES_BAJA);

                if (elementos.size() == 1) {
                    generarCuadruploAsignacion(simbolo.getIdentificador(), elementos.get(0));
                }
            }
        }
    }

    private void procesarExpresiones(ArrayList<String> elementos, List<String> operadores) {
        boolean seModifico;
        do {
            seModifico = false;
            for (int i = 0; i < elementos.size(); i++) {
                String elemento = elementos.get(i);
                if (operadores.contains(elemento)) {
                    if (i > 0 && i < elementos.size() - 1) {
                        generarCuadruploOperacion(
                                elemento,
                                elementos.get(i - 1),
                                elementos.get(i + 1),
                                elementos,
                                i
                        );
                        seModifico = true;
                        break;
                    }
                }
            }
        } while (seModifico);
    }

    private void generarCuadruploOperacion(String operador, String op1, String op2,
                                           ArrayList<String> elementos, int i) {
        String temporal = generarTemporal();
        listaCuadruplos.add(new Cuadruplo(operador, op1, op2, temporal));

        elementos.set(i, temporal); // reemplazo del operador
        elementos.remove(i + 1);    // quitar operando derecho
        elementos.remove(i - 1);    // quitar operando izquierdo
    }

    private void generarCuadruploAsignacion(String id, String resultadoFinal) {
        listaCuadruplos.add(new Cuadruplo(":=", resultadoFinal, "", id));
    }

    private String generarTemporal() {
        return "t" + (contadorTmp++);
    }

    public ArrayList<Cuadruplo> getListaCuadruplos() {
        return listaCuadruplos;
    }
}
