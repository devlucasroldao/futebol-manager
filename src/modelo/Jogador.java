package modelo;

import java.util.ArrayList;
import util.Dinheiro;

/**
 * Gestor que participa da partida.
 * Os atributos seguem a lista mínima do enunciado. Tentativas de Série B e rebaixamentos
 * ficam sempre em 0 na versão de 1 integrante (não existe a casa Série B).
 */
public class Jogador {

    private String nome;
    private double saldo;
    private Casa posicao;
    private final ArrayList<Clube> clubes = new ArrayList<>();
    private int temporadas;
    private int tentativasSerieB;
    private StatusJogador status = StatusJogador.ATIVO;
    private int voltasPendentes;
    private int rebaixamentos;
    private double totalTaxasRecebidas;
    private int ordemEliminacao; // 1 = primeiro eliminado, 2 = segundo...

    public Jogador(String nome) {
        this.nome = nome;
    }

    // zera tudo para começar uma partida nova
    public void prepararNovaPartida(double saldoInicial, Casa inicio) {
        saldo = saldoInicial;
        posicao = inicio;
        clubes.clear();
        temporadas = 0;
        tentativasSerieB = 0;
        status = StatusJogador.ATIVO;
        voltasPendentes = 0;
        rebaixamentos = 0;
        totalTaxasRecebidas = 0;
        ordemEliminacao = 0;
    }

    public void creditar(double valor) {
        saldo = Dinheiro.arredondar(saldo + valor);
    }

    public void debitar(double valor) {
        saldo = Dinheiro.arredondar(saldo - valor);
    }

    // soma dos valores originais dos clubes
    public double getValorDosClubes() {
        double total = 0;
        for (Clube c : clubes) {
            total += c.getValorAquisicao();
        }
        return Dinheiro.arredondar(total);
    }

    // patrimônio total = saldo + valores originais dos clubes
    public double getPatrimonio() {
        return Dinheiro.arredondar(saldo + getValorDosClubes());
    }

    public boolean isEliminado() {
        return status == StatusJogador.ELIMINADO;
    }

    public void adicionarClube(Clube c) {
        clubes.add(c);
    }

    public void removerClube(Clube c) {
        clubes.remove(c);
    }

    public void somarTaxaRecebida(double valor) {
        totalTaxasRecebidas = Dinheiro.arredondar(totalTaxasRecebidas + valor);
    }

    public void completarTemporada() {
        temporadas++;
    }

    public void aumentarVoltasPendentes() {
        voltasPendentes++;
    }

    public void diminuirVoltasPendentes() {
        voltasPendentes--;
    }

    public void eliminar(int ordem) {
        status = StatusJogador.ELIMINADO;
        ordemEliminacao = ordem;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getSaldo() {
        return saldo;
    }

    public Casa getPosicao() {
        return posicao;
    }

    public void setPosicao(Casa posicao) {
        this.posicao = posicao;
    }

    public ArrayList<Clube> getClubes() {
        return clubes;
    }

    public int getTemporadas() {
        return temporadas;
    }

    public int getTentativasSerieB() {
        return tentativasSerieB;
    }

    public StatusJogador getStatus() {
        return status;
    }

    public int getVoltasPendentes() {
        return voltasPendentes;
    }

    public int getRebaixamentos() {
        return rebaixamentos;
    }

    public double getTotalTaxasRecebidas() {
        return totalTaxasRecebidas;
    }

    public int getOrdemEliminacao() {
        return ordemEliminacao;
    }
}
