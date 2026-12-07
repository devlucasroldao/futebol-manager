package modelo;

/** Uma linha do histórico: rodada, jogador, dados, casa de destino e efeito aplicado. */
public class EntradaHistorico {

    private final int rodada;
    private final String jogador;
    private final String dados;
    private final String destino;
    private final String efeito;

    public EntradaHistorico(int rodada, String jogador, String dados, String destino, String efeito) {
        this.rodada = rodada;
        this.jogador = jogador;
        this.dados = dados;
        this.destino = destino;
        this.efeito = efeito;
    }

    @Override
    public String toString() {
        return String.format(" %3d | %-14s | %-10s | %-26s | %s", rodada, jogador, dados, destino, efeito);
    }
}
