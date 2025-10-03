/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Mari
 */


import Utils.Simbolo;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class AnalisisSemantico {

    private final ArrayList<String> erroresSemanticos;

    public AnalisisSemantico(TablaSimbolos tablaSimbolos) {
        this.erroresSemanticos = new ArrayList<>();
        validarSimbolos(tablaSimbolos.getListaSimbolos());
    }

    /**
     * Recorre los símbolos de la tabla y valida reglas semánticas.
     */
    private void validarSimbolos(ArrayList<Simbolo> simbolos) {
        Set<String> declarados = new HashSet<>();

        for (int i = 0; i < simbolos.size(); i++) {
            Simbolo s = simbolos.get(i);

            // 1. Identificadores indefinidos
            if (s.getTipoDato().equals("Indefinido")) {
                erroresSemanticos.add("Error semántico (línea " + s.getPosicion() + "): "
                        + "Identificador '" + s.getIdentificador() + "' usado sin declarar.");
                continue; // no tiene sentido validar más sobre algo indefinido
            }

            // 2. Redefinición de variables
            if (declarados.contains(s.getIdentificador())) {
                erroresSemanticos.add("Error semántico (línea " + s.getPosicion() + "): "
                        + "La variable '" + s.getIdentificador() + "' ya fue declarada previamente.");
            } else {
                declarados.add(s.getIdentificador());
            }

            // 3. Tipos incompatibles en asignación
            if (s.getValor() != null && !s.getValor().equals("null") && !s.getValor().equals("-")) {
                validarAsignacion(s);
            }
        }
    }

    /**
     * Valida si el valor o expresión asignada es compatible con el tipo de dato.
     */
    private void validarAsignacion(Simbolo s) {
        String tipo = s.getTipoDato();
        String valor = s.getValor();

        // int no acepta String ni boolean
        if (tipo.equals("int")) {
            if (valor.matches("\".*\"")) {
                erroresSemanticos.add("Error semántico (línea " + s.getPosicion() + "): "
                        + "No se puede asignar un String a un int en '" + s.getIdentificador() + "'.");
            }
            if (valor.equals("true") || valor.equals("false")) {
                erroresSemanticos.add("Error semántico (línea " + s.getPosicion() + "): "
                        + "No se puede asignar un boolean a un int en '" + s.getIdentificador() + "'.");
            }
        }

        // boolean no acepta números
        if (tipo.equals("boolean")) {
            if (valor.matches("\\d+")) {
                erroresSemanticos.add("Error semántico (línea " + s.getPosicion() + "): "
                        + "No se puede asignar un número a un boolean en '" + s.getIdentificador() + "'.");
            }
        }

        // String solo acepta valores entre comillas
        if (tipo.equals("String")) {
            if (!valor.matches("\".*\"")) {
                erroresSemanticos.add("Error semántico (línea " + s.getPosicion() + "): "
                        + "El valor asignado a '" + s.getIdentificador() + "' debe ser una cadena (\"...\").");
            }
        }
    }

    public ArrayList<String> getErroresSemanticos() {
        return erroresSemanticos;
    }
}
