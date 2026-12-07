package modelo;

/**
 * Nó da lista duplamente ligada circular (o tabuleiro).
 * Guarda o tipo da casa, o clube (quando é casa de clube) e as ligações next e prev.
 */
public class Casa {

    private final int indice;
    private final TipoCasa tipo;
    private final Clube clube;
    private Casa next;
    private Casa prev;

    public Casa(int indice, TipoCasa tipo, Clube clube) {
        this.indice = indice;
        this.tipo = tipo;
        this.clube = clube;
    }

    public String getNome() {
        return tipo == TipoCasa.CLUBE ? clube.getNome() : tipo.getDescricao();
    }

    // ex.: [05] Sorte/Revés
    public String descricao() {
        return String.format("[%02d] %s", indice, getNome());
    }

    public int getIndice() {
        return indice;
    }

    public TipoCasa getTipo() {
        return tipo;
    }

    public Clube getClube() {
        return clube;
    }

    public Casa getNext() {
        return next;
    }

    public void setNext(Casa next) {
        this.next = next;
    }

    public Casa getPrev() {
        return prev;
    }

    public void setPrev(Casa prev) {
        this.prev = prev;
    }
}
