package util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Funções de apoio para valores em reais.
 * Todo valor de dinheiro do jogo passa pelo arredondar() para ficar sempre em centavos.
 */
public final class Dinheiro {

    private static final NumberFormat FORMATO = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private Dinheiro() {
    }

    // formata no padrão brasileiro, ex.: R$ 1.000.000,00
    public static String formatar(double valor) {
        return FORMATO.format(valor).replace(' ', ' ');
    }

    // arredonda para centavos
    public static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
