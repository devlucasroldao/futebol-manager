package estruturas;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Fila genérica implementada com nós encadeados (FIFO: o primeiro a entrar é o primeiro a sair).
 *
 * Criada com capacidade maior que zero, ela guarda só os N últimos elementos:
 * quando lota, o mais antigo é descartado automaticamente (histórico de rodadas).
 * Com capacidade zero ela não tem limite (fila de turnos dos jogadores).
 *
 * Implementa Iterable apenas para poder ser percorrida sem remover nada.
 */
public class Fila<T> implements Iterable<T> {

    private class No {
        T valor;
        No proximo;

        No(T valor) {
            this.valor = valor;
        }
    }

    private No inicio;
    private No fim;
    private int tamanho;
    private final int capacidade;

    public Fila() {
        this(0);
    }

    public Fila(int capacidade) {
        this.capacidade = capacidade;
    }

    /**
     * Insere no fim da fila.
     * Se a fila já estava cheia, remove o mais antigo e devolve ele; senão devolve null.
     */
    public T enfileirar(T valor) {
        T descartado = null;
        if (capacidade > 0 && tamanho == capacidade) {
            descartado = desenfileirar();
        }
        No novo = new No(valor);
        if (fim == null) {
            inicio = novo;
        } else {
            fim.proximo = novo;
        }
        fim = novo;
        tamanho++;
        return descartado;
    }

    // remove e devolve o primeiro da fila
    public T desenfileirar() {
        if (estaVazia()) {
            throw new IllegalStateException("Fila vazia");
        }
        T valor = inicio.valor;
        inicio = inicio.proximo;
        if (inicio == null) {
            fim = null;
        }
        tamanho--;
        return valor;
    }

    public T espiar() {
        return estaVazia() ? null : inicio.valor;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public int tamanho() {
        return tamanho;
    }

    public int getCapacidade() {
        return capacidade;
    }

    // percorre do mais antigo para o mais novo, sem alterar a fila
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private No atual = inicio;

            @Override
            public boolean hasNext() {
                return atual != null;
            }

            @Override
            public T next() {
                if (atual == null) {
                    throw new NoSuchElementException();
                }
                T valor = atual.valor;
                atual = atual.proximo;
                return valor;
            }
        };
    }
}
