package jogo;

import estruturas.Pilha;
import java.util.Random;
import modelo.Carta;
import modelo.TipoCarta;

/**
 * Baralho de Sorte/Revés.
 * O monte e o descarte são duas pilhas. A carta sai do topo do monte e, depois de aplicada,
 * vai para o descarte. Quando o monte acaba, o descarte é embaralhado (Fisher-Yates)
 * e empilhado de novo no monte.
 */
public class Baralho {

    private final Pilha<Carta> monte = new Pilha<>();
    private final Pilha<Carta> descarte = new Pilha<>();
    private final Random random;

    public Baralho(Random random) {
        this.random = random;
        Carta[] cartas = cartasPadrao();
        embaralhar(cartas);
        for (Carta c : cartas) {
            monte.empilhar(c);
        }
    }

    /**
     * As 12 cartas do jogo (6 de ganho/avanço e 6 de perda/retrocesso).
     * Os valores podem ser alterados aqui.
     * A carta 9 original (rebaixamento) foi trocada por "Volte 6 casas", já que a equipe tem
     * 1 integrante e não existe a casa Série B.
     */
    public static Carta[] cartasPadrao() {
        return new Carta[] {
            new Carta(1, "Receba R$ 50.000 do banco por nova negociação de patrocínio", TipoCarta.RECEBER_DO_BANCO, 50_000),
            new Carta(2, "Avance 3 casas após uma vitória importante", TipoCarta.AVANCAR, 3),
            new Carta(3, "Avance até o Início e receba o patrocínio", TipoCarta.AVANCAR_ATE_INICIO, 0),
            new Carta(4, "Todos os outros jogadores não eliminados pagam R$ 10.000 a você", TipoCarta.RECEBER_DE_TODOS, 10_000),
            new Carta(5, "Receba R$ 75.000 de bônus por conquistar um título", TipoCarta.RECEBER_DO_BANCO, 75_000),
            new Carta(6, "Receba R$ 30.000 por direitos de transmissão", TipoCarta.RECEBER_DO_BANCO, 30_000),
            new Carta(7, "Pague R$ 30.000 ao banco por multa da federação", TipoCarta.PAGAR_AO_BANCO, 30_000),
            new Carta(8, "Pague R$ 10.000 a cada um dos outros jogadores não eliminados", TipoCarta.PAGAR_A_TODOS, 10_000),
            new Carta(9, "Goleada sofrida no clássico! Volte 6 casas", TipoCarta.VOLTAR, 6),
            new Carta(10, "Volte 3 casas após uma derrota inesperada", TipoCarta.VOLTAR, 3),
            new Carta(11, "Pague R$ 40.000 por uma contratação malsucedida", TipoCarta.PAGAR_AO_BANCO, 40_000),
            new Carta(12, "Perca 5% do seu patrimônio por problemas financeiros", TipoCarta.PERDER_PERCENTUAL_PATRIMONIO, 5)
        };
    }

    // tira a carta do topo; se o monte estiver vazio, reabastece antes
    public Carta tirarDoTopo() {
        if (monte.estaVazia()) {
            reabastecer();
        }
        return monte.desempilhar();
    }

    public void descartar(Carta carta) {
        descarte.empilhar(carta);
    }

    // junta o descarte, embaralha e empilha de novo no monte
    private void reabastecer() {
        int n = descarte.tamanho();
        Carta[] cartas = new Carta[n];
        for (int i = 0; i < n; i++) {
            cartas[i] = descarte.desempilhar();
        }
        embaralhar(cartas);
        for (Carta c : cartas) {
            monte.empilhar(c);
        }
        System.out.println(">> A pilha do baralho acabou! As " + n + " cartas do descarte foram reunidas,");
        System.out.println(">> embaralhadas (Fisher-Yates) e empilhadas novamente. Monte: " + monte.tamanho()
                + " | Descarte: " + descarte.tamanho());
    }

    // Fisher-Yates: de trás para frente, troca cada posição i com uma posição sorteada entre 0 e i
    private void embaralhar(Carta[] cartas) {
        for (int i = cartas.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Carta temp = cartas[i];
            cartas[i] = cartas[j];
            cartas[j] = temp;
        }
    }

    /** Modo de teste: procura a carta no monte (ou no descarte) e coloca no topo do monte. */
    public boolean colocarNoTopo(int numero) {
        Carta carta = retirar(monte, numero);
        if (carta == null) {
            carta = retirar(descarte, numero);
        }
        if (carta == null) {
            return false;
        }
        monte.empilhar(carta);
        return true;
    }

    // tira uma carta específica usando uma pilha auxiliar, sem mudar a ordem das outras
    private Carta retirar(Pilha<Carta> pilha, int numero) {
        Pilha<Carta> auxiliar = new Pilha<>();
        Carta encontrada = null;
        while (!pilha.estaVazia()) {
            Carta c = pilha.desempilhar();
            if (c.getNumero() == numero) {
                encontrada = c;
                break;
            }
            auxiliar.empilhar(c);
        }
        while (!auxiliar.estaVazia()) {
            pilha.empilhar(auxiliar.desempilhar());
        }
        return encontrada;
    }

    public Carta espiarTopo() {
        return monte.espiar();
    }

    public int tamanhoMonte() {
        return monte.tamanho();
    }

    public int tamanhoDescarte() {
        return descarte.tamanho();
    }
}
