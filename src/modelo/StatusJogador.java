package modelo;

/** Situação do jogador na partida. SERIE_B existe pelo enunciado, mas não é usado na versão de 1 integrante. */
public enum StatusJogador {
    ATIVO("Ativo"),
    SERIE_B("Série B"),
    ELIMINADO("Eliminado");

    private final String descricao;

    StatusJogador(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
