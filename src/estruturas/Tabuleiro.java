package estruturas;

import java.util.ArrayList;
import modelo.Casa;
import modelo.Clube;
import modelo.TipoCasa;
import util.Dinheiro;

/**
 * Tabuleiro do jogo: Lista Duplamente Ligada Circular.
 * Cada nó é uma Casa com next (próxima) e prev (anterior).
 * A última casa aponta para o Início e o Início aponta de volta para a última,
 * então o jogador nunca "cai para fora" do tabuleiro.
 */
public class Tabuleiro {

    // casas especiais na ordem do enunciado (sem Série B e Leilão, pois a equipe tem 1 integrante)
    private static final TipoCasa[] ESPECIAIS = {
        TipoCasa.INICIO, TipoCasa.SORTE_REVES, TipoCasa.FOLHA_SALARIAL, TipoCasa.PREMIACAO
    };

    private Casa inicio;
    private int tamanho;

    // insere uma casa no fim, mantendo a ligação circular
    public void inserirNoFim(Casa nova) {
        if (inicio == null) {
            inicio = nova;
            nova.setNext(nova);
            nova.setPrev(nova);
        } else {
            Casa ultima = inicio.getPrev();
            ultima.setNext(nova);
            nova.setPrev(ultima);
            nova.setNext(inicio);
            inicio.setPrev(nova);
        }
        tamanho++;
    }

    /**
     * Monta o tabuleiro com T = N + E casas.
     * A k-ésima casa especial fica em round(k * T / E) e os clubes ocupam as posições livres,
     * na ordem de cadastro.
     */
    public static Tabuleiro montar(ArrayList<Clube> clubes) {
        int e = ESPECIAIS.length;
        int n = clubes.size();
        int t = n + e;

        // vetor auxiliar usado só aqui, para calcular as posições;
        // depois de montado, o jogo anda apenas por next/prev
        Casa[] posicoes = new Casa[t];
        for (int k = 0; k < e; k++) {
            int pos = (int) Math.round(k * (double) t / e);
            posicoes[pos] = new Casa(pos, ESPECIAIS[k], null);
        }
        int proximoClube = 0;
        for (int i = 0; i < t; i++) {
            if (posicoes[i] == null) {
                posicoes[i] = new Casa(i, TipoCasa.CLUBE, clubes.get(proximoClube));
                proximoClube++;
            }
        }

        Tabuleiro tabuleiro = new Tabuleiro();
        for (Casa casa : posicoes) {
            tabuleiro.inserirNoFim(casa);
        }
        return tabuleiro;
    }

    public Casa getInicio() {
        return inicio;
    }

    public Casa getUltima() {
        return inicio.getPrev();
    }

    public int getTamanho() {
        return tamanho;
    }

    // mostra todas as casas percorrendo pelo next, e depois o caminho de volta pelo prev
    public void imprimir(boolean mostrarDonos) {
        System.out.println("TABULEIRO - Lista Duplamente Ligada Circular (" + tamanho + " casas)");
        System.out.println(String.format("%-5s %-21s %-58s %s", "Casa", "Nome", "Informações", "Ligações"));
        Casa atual = inicio;
        do {
            String info;
            if (atual.getTipo() == TipoCasa.CLUBE) {
                Clube c = atual.getClube();
                info = Dinheiro.formatar(c.getValorAquisicao()) + " | taxa " + Dinheiro.formatar(c.getTaxaBase());
                if (mostrarDonos) {
                    String dono = c.getDono() == null ? "sem dono" : c.getDono().getNome();
                    info += " | " + dono + " (x" + c.getMultiplicadorTexto() + ")";
                }
            } else {
                info = "casa especial";
            }
            System.out.println(String.format("[%02d]  %-21s %-58s prev:[%02d] next:[%02d]",
                    atual.getIndice(), atual.getNome(), info,
                    atual.getPrev().getIndice(), atual.getNext().getIndice()));
            atual = atual.getNext();
        } while (atual != inicio);

        Casa ultima = getUltima();
        System.out.println("Ligação circular: última casa " + ultima.descricao() + " --next--> " + ultima.getNext().descricao());
        System.out.println("                  primeira casa " + inicio.descricao() + " --prev--> " + inicio.getPrev().descricao());

        StringBuilder volta = new StringBuilder(String.format("%02d", inicio.getIndice()));
        Casa c = inicio.getPrev();
        while (c != inicio) {
            volta.append(String.format(" -> %02d", c.getIndice()));
            c = c.getPrev();
        }
        volta.append(String.format(" -> %02d", inicio.getIndice()));
        System.out.println("Percorrendo para trás pelo prev, a partir do Início: " + volta);
    }
}
