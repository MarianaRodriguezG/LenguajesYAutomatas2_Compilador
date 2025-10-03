/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Test;

/**
 *
 * @author Mari
 */


import modelo.AnalisisLexico;
import Utils.Token;
import java.util.ArrayList;

public class TestLexico {
   public static void main(String[] args) {
    AnalisisLexico lexico = new AnalisisLexico();
    String codigo = "int x = 10;\nif(x > 5) { x = x + 1; }";
    lexico.analizar(codigo);

    for (Token t : lexico.getListaTokens()) {
        System.out.println("[" + t.getLexema() + "] -> " + t.getTipo());
    }

    for (String e : lexico.getErroresLexicos()) {
        System.out.println("ERROR: " + e);
    }
}

}
