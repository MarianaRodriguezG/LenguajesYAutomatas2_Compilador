package modelo;

import Utils.Simbolo;
import Utils.Token;
import Utils.TokensEnum;

import java.util.ArrayList;

public class TablaSimbolos {

    private ArrayList<Simbolo> listaSimbolos;
    private final ArrayList<Token> tokensRC;

    public TablaSimbolos(ArrayList<Token> tokensRC) {
        this.listaSimbolos = new ArrayList<>();
        this.tokensRC = tokensRC;
        crearTablaSimbolos();
    }

    private void crearTablaSimbolos() {
        for (int i = 0; i < tokensRC.size(); i++) {
            Token tokenActual = tokensRC.get(i);

            if (tokenActual.getTipo() == TokensEnum.TD.getCodigo()) {
                if (i + 1 < tokensRC.size() && tokensRC.get(i + 1).getTipo() == TokensEnum.ID.getCodigo()) {
                    Token tokenTipo = tokenActual;
                    Token tokenID = tokensRC.get(i + 1);

                    Simbolo nuevoSimbolo = new Simbolo();
                    nuevoSimbolo.setIdentificador(tokenID.getLexema());
                    nuevoSimbolo.setTipoDato(tokenTipo.getLexema());
                    nuevoSimbolo.setPosicion(tokenID.getRenglon());

                    if (i + 2 < tokensRC.size() && tokensRC.get(i + 2).getTipo() == TokensEnum.ODA.getCodigo()) {
                        String valorOExpresion = extraerValorOExpresion(i + 3);
                        nuevoSimbolo.setValor(valorOExpresion.isEmpty() ? "-" : valorOExpresion);
                    } else {
                        nuevoSimbolo.setValor("null");
                    }

                    if (!existeIdentificador(nuevoSimbolo.getIdentificador())) {
                        listaSimbolos.add(nuevoSimbolo);
                    }
                }
            } else if (tokenActual.getTipo() == TokensEnum.ID.getCodigo()
                    && !existeIdentificador(tokenActual.getLexema())) {
                Simbolo usoIndefinido = new Simbolo(tokenActual.getLexema(),
                        "Indefinido",
                        tokenActual.getRenglon(),
                        "-");
                listaSimbolos.add(usoIndefinido);
            }
        }
    }

    private String extraerValorOExpresion(int inicio) {
        StringBuilder expresion = new StringBuilder();
        int k = inicio;

        while (k < tokensRC.size() && tokensRC.get(k).getTipo() != TokensEnum.FI.getCodigo()) {
            expresion.append(tokensRC.get(k).getLexema()).append(" ");
            k++;
        }
        return expresion.toString().trim();
    }

    private boolean existeIdentificador(String identificador) {
        for (Simbolo simbolo : listaSimbolos) {
            if (simbolo.getIdentificador().equals(identificador)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Simbolo> getListaSimbolos() {
        return listaSimbolos;
    }
}
