package modelo;

/** Tipos de casa do tabuleiro (equipe de 1 integrante: sem Série B e sem Leilão). */
public enum TipoCasa {
    INICIO("Início"),
    SORTE_REVES("Sorte/Revés"),
    FOLHA_SALARIAL("Folha Salarial"),
    PREMIACAO("Premiação de Títulos"),
    CLUBE("Clube");

    private final String descricao;

    TipoCasa(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
