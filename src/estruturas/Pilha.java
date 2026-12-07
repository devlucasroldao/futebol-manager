package estruturas;

/**
 * Pilha genérica implementada com nós encadeados (LIFO: o último a entrar é o primeiro a sair).
 * É usada no baralho de Sorte/Revés e na pilha de descarte.
 */
public class Pilha<T> {

    private class No {
        T valor;
        No abaixo;

        No(T valor, No abaixo) {
            this.valor = valor;
            this.abaixo = abaixo;
        }
    }

    private No topo;
    private int tamanho;

    // coloca um elemento no topo
    public void empilhar(T valor) {
        topo = new No(valor, topo);
        tamanho++;
    }

    // remove e devolve o elemento do topo
    public T desempilhar() {
        if (estaVazia()) {
            throw new IllegalStateException("Pilha vazia");
        }
        T valor = topo.valor;
        topo = topo.abaixo;
        tamanho--;
        return valor;
    }

    // só consulta o topo, sem remover
    public T espiar() {
        return estaVazia() ? null : topo.valor;
    }

    public boolean estaVazia() {
        return topo == null;
    }

    public int tamanho() {
        return tamanho;
    }
}
