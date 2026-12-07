package modelo;

/** Carta de Sorte/Revés. O campo valor é dinheiro, número de casas ou percentual, conforme o tipo. */
public class Carta {

    private final int numero;
    private final String descricao;
    private final TipoCarta tipo;
    private final double valor;

    public Carta(int numero, String descricao, TipoCarta tipo, double valor) {
        this.numero = numero;
        this.descricao = descricao;
        this.tipo = tipo;
        this.valor = valor;
    }

    public int getNumero() {
        return numero;
    }

    public String getDescricao() {
        return descricao;
    }

    public TipoCarta getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return "#" + numero + " - " + descricao;
    }
}
