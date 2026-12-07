package ui;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Leitura de dados do teclado com validação.
 * Texto no lugar de número ou opção inválida só gera uma mensagem e pede de novo,
 * nunca derruba o programa.
 */
public final class Console {

    private static final Scanner ENTRADA = new Scanner(System.in, StandardCharsets.UTF_8);

    private Console() {
    }

    public static String lerLinha(String mensagem) {
        System.out.print(mensagem);
        if (!ENTRADA.hasNextLine()) {
            System.out.println();
            System.out.println("Entrada encerrada. Saindo do programa.");
            System.exit(0);
        }
        return ENTRADA.nextLine().trim();
    }

    public static String lerTextoObrigatorio(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("O campo não pode ficar vazio.");
        }
    }

    public static int lerInteiro(String mensagem, int minimo, int maximo) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // cai na mensagem abaixo
            }
            System.out.println("Entrada inválida! Digite um número inteiro entre " + minimo + " e " + maximo + ".");
        }
    }

    public static long lerLong(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                return Long.parseLong(texto);
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida! Digite um número inteiro.");
            }
        }
    }

    // valor em reais maior que zero; aceita 280000, 280000.50, 280.000 ou 280.000,50
    public static double lerValorPositivo(String mensagem) {
        while (true) {
            Double valor = converterValor(lerLinha(mensagem));
            if (valor != null && valor > 0) {
                return valor;
            }
            System.out.println("Valor inválido! Digite um número maior que zero (ex.: 280000 ou 280.000,00).");
        }
    }

    // igual ao anterior, mas Enter vazio devolve null (usado no "atualizar" para manter o valor atual)
    public static Double lerValorPositivoOuVazio(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            if (texto.isEmpty()) {
                return null;
            }
            Double valor = converterValor(texto);
            if (valor != null && valor > 0) {
                return valor;
            }
            System.out.println("Valor inválido! Digite um número maior que zero ou só Enter para manter.");
        }
    }

    public static boolean lerSimNao(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem).toUpperCase();
            if (texto.equals("S") || texto.equals("SIM")) {
                return true;
            }
            if (texto.equals("N") || texto.equals("NAO") || texto.equals("NÃO")) {
                return false;
            }
            System.out.println("Responda apenas S ou N.");
        }
    }

    private static Double converterValor(String texto) {
        String limpo = texto.replace("R$", "").replace(" ", "");
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        } else if (limpo.matches("\\d{1,3}(\\.\\d{3})+")) {
            limpo = limpo.replace(".", "");
        }
        try {
            return Double.parseDouble(limpo);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
