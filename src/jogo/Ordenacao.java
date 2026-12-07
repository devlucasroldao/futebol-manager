package jogo;

import java.util.ArrayList;
import modelo.Clube;
import modelo.Jogador;

/**
 * Ordenações feitas à mão (Insertion Sort), sem Collections.sort nem Arrays.sort.
 * Com no máximo 6 jogadores e 40 clubes, o insertion sort é simples e mais que suficiente,
 * além de ser estável (empates mantêm a ordem de cadastro).
 */
public final class Ordenacao {

    private Ordenacao() {
    }

    /**
     * Classificação final: não eliminados primeiro, por patrimônio (desempate pelo saldo).
     * Eliminados ficam abaixo, na ordem inversa de eliminação.
     */
    public static Jogador[] classificar(ArrayList<Jogador> jogadores) {
        Jogador[] v = new Jogador[jogadores.size()];
        for (int i = 0; i < v.length; i++) {
            v[i] = jogadores.get(i);
        }
        for (int i = 1; i < v.length; i++) {
            Jogador atual = v[i];
            int k = i - 1;
            while (k >= 0 && vemAntes(atual, v[k])) {
                v[k + 1] = v[k];
                k--;
            }
            v[k + 1] = atual;
        }
        return v;
    }

    private static boolean vemAntes(Jogador a, Jogador b) {
        if (a.isEliminado() != b.isEliminado()) {
            return !a.isEliminado();
        }
        if (a.isEliminado()) {
            return a.getOrdemEliminacao() > b.getOrdemEliminacao();
        }
        if (a.getPatrimonio() != b.getPatrimonio()) {
            return a.getPatrimonio() > b.getPatrimonio();
        }
        return a.getSaldo() > b.getSaldo();
    }

    // clubes do menor para o maior valor original (ordem da venda forçada)
    public static Clube[] clubesPorValorCrescente(ArrayList<Clube> clubes) {
        Clube[] v = new Clube[clubes.size()];
        for (int i = 0; i < v.length; i++) {
            v[i] = clubes.get(i);
        }
        for (int i = 1; i < v.length; i++) {
            Clube atual = v[i];
            int k = i - 1;
            while (k >= 0 && v[k].getValorAquisicao() > atual.getValorAquisicao()) {
                v[k + 1] = v[k];
                k--;
            }
            v[k + 1] = atual;
        }
        return v;
    }
}
