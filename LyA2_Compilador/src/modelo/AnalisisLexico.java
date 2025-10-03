package modelo;

import Utils.Token;
import Utils.TokensEnum;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AnalisisLexico {

    private final ArrayList<Token> listaTokens;
    private final ArrayList<String> erroresLexicos;

    public AnalisisLexico() {
        listaTokens = new ArrayList<>();
        erroresLexicos = new ArrayList<>();
    }

    public void analizar(String codigoFuente) {
        listaTokens.clear();
        erroresLexicos.clear();

        // 1. Creamos la regex global con TODOS los tokens válidos
        StringBuilder regexBuilder = new StringBuilder();
        for (TokensEnum token : TokensEnum.values()) {
            regexBuilder.append("(").append(token.getRegex()).append(")|");
        }
        String regex = regexBuilder.substring(0, regexBuilder.length() - 1);

        // 2. Compilamos el patrón
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(codigoFuente);

        int renglon = 1;
        int columna = 1;

        // 3. Escanear lexemas encontrados
        while (matcher.find()) {
            String lexema = matcher.group();

            TokensEnum tipoToken = getTipoToken(lexema);

            if (tipoToken != null) {
                // Ignorar comentarios (no se agregan como tokens)
                if (tipoToken == TokensEnum.CBL || tipoToken == TokensEnum.CLN) {
                    // Solo cuentan para mantener posición de línea
                    renglon += contarSaltos(lexema);
                    columna = 1;
                    continue;
                }

                listaTokens.add(new Token(lexema, renglon, columna, tipoToken.getCodigo()));
            } else {
                erroresLexicos.add("Error léxico en '" + lexema + "' (Línea " + renglon + ", Col " + columna + ")");
            }

            // Actualizar posición
            if (lexema.contains("\n")) {
                renglon += contarSaltos(lexema);
                columna = 1;
            } else {
                columna += lexema.length();
            }
        }
    }

    /**
     * Determina el tipo de token de un lexema usando el enum.
     */
    private TokensEnum getTipoToken(String lexema) {
        for (TokensEnum token : TokensEnum.values()) {
            if (lexema.matches(token.getRegex())) {
                return token;
            }
        }
        return null;
    }

    /**
     * Cuenta saltos de línea en un fragmento de texto.
     */
    private int contarSaltos(String texto) {
        int count = 0;
        for (char c : texto.toCharArray()) {
            if (c == '\n') count++;
        }
        return count;
    }

    public ArrayList<Token> getListaTokens() {
        return listaTokens;
    }

    public ArrayList<String> getErroresLexicos() {
        return erroresLexicos;
    }
}
