package jogo;

import modelo.Clube;
import modelo.Jogador;
import util.Dinheiro;

/** Relatório final da partida. */
public class Relatorio {

    private final Jogo jogo;

    public Relatorio(Jogo jogo) {
        this.jogo = jogo;
    }

    public void imprimir(String motivo) {
        System.out.println();
        System.out.println("========================= RELATÓRIO FINAL =========================");
        System.out.println("Partida encerrada: " + motivo + " | Rodadas jogadas: " + jogo.getRodada());

        Jogador[] ranking = Ordenacao.classificar(jogo.getJogadores());

        System.out.println();
        System.out.println("1) CLASSIFICAÇÃO POR PATRIMÔNIO TOTAL (ordenação por inserção feita à mão)");
        System.out.println(String.format(" %-3s | %-14s | %-9s | %16s | %16s | %16s",
                "Pos", "Jogador", "Status", "Saldo", "Valor clubes", "Patrimônio"));
        for (int i = 0; i < ranking.length; i++) {
            Jogador j = ranking[i];
            System.out.println(String.format(" %-3s | %-14s | %-9s | %16s | %16s | %16s",
                    (i + 1) + "º", j.getNome(), j.getStatus().getDescricao(), Dinheiro.formatar(j.getSaldo()),
                    Dinheiro.formatar(j.getValorDosClubes()), Dinheiro.formatar(j.getPatrimonio())));
        }

        System.out.println();
        System.out.println("2) TEMPORADAS COMPLETAS");
        for (Jogador j : jogo.getJogadores()) {
            System.out.println("   " + j.getNome() + ": " + j.getTemporadas());
        }

        System.out.println("3) QUANTIDADE DE CLUBES");
        for (Jogador j : jogo.getJogadores()) {
            System.out.println("   " + j.getNome() + ": " + j.getClubes().size());
        }

        Clube maiorTaxa = null;
        for (Clube c : jogo.getClubes()) {
            if (c.getMaiorTaxaCobrada() > 0 && (maiorTaxa == null || c.getMaiorTaxaCobrada() > maiorTaxa.getMaiorTaxaCobrada())) {
                maiorTaxa = c;
            }
        }
        System.out.println("4) CLUBE COM A MAIOR TAXA DE MANDO COBRADA: " + (maiorTaxa == null
                ? "nenhuma taxa foi cobrada"
                : maiorTaxa.getNome() + " (" + Dinheiro.formatar(maiorTaxa.getMaiorTaxaCobrada()) + ")"));

        Jogador maisArrecadou = null;
        for (Jogador j : jogo.getJogadores()) {
            if (maisArrecadou == null || j.getTotalTaxasRecebidas() > maisArrecadou.getTotalTaxasRecebidas()) {
                maisArrecadou = j;
            }
        }
        System.out.println("5) JOGADOR QUE MAIS ARRECADOU EM TAXAS DE MANDO: " + (maisArrecadou.getTotalTaxasRecebidas() == 0
                ? "nenhum jogador recebeu taxas"
                : maisArrecadou.getNome() + " (" + Dinheiro.formatar(maisArrecadou.getTotalTaxasRecebidas()) + ")"));

        System.out.println();
        System.out.println("6) HISTÓRICO DAS ÚLTIMAS " + jogo.getConfig().getCapacidadeHistorico() + " ENTRADAS");
        jogo.exibirHistorico();

        Jogador campeao = ranking[0];
        System.out.println();
        System.out.println("*******************************************************************");
        System.out.println("  CAMPEÃO: " + campeao.getNome() + " | patrimônio total " + Dinheiro.formatar(campeao.getPatrimonio()));
        System.out.println("*******************************************************************");
    }
}
