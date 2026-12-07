package modelo;

import java.util.Locale;
import util.Dinheiro;

/**
 * Clube de futebol cadastrado.
 * O valor de aquisição é o "valor original" e nunca muda.
 * A valorização é guardada como número de visitas (0 a 10): multiplicador = 1,0 + 0,1 x visitas.
 */
public class Clube {

    private static final int MAX_VALORIZACOES = 10; // 10 visitas = multiplicador 2,0

    private String nome;
    private double valorAquisicao;
    private double taxaBase;
    private Jogador dono;
    private int valorizacoes;
    private double maiorTaxaCobrada;

    public Clube(String nome, double valorAquisicao, double taxaBase) {
        this.nome = nome;
        this.valorAquisicao = valorAquisicao;
        this.taxaBase = taxaBase;
    }

    public double getMultiplicador() {
        return (10 + valorizacoes) / 10.0;
    }

    public String getMultiplicadorTexto() {
        return String.format(Locale.ROOT, "%.1f", getMultiplicador()).replace('.', ',');
    }

    // visita de quem não é o dono: +0,1 até o limite de 2,0
    public void registrarVisita() {
        if (valorizacoes < MAX_VALORIZACOES) {
            valorizacoes++;
        }
    }

    // taxa cobrada = taxa base x multiplicador, em centavos
    public double getTaxaAtual() {
        return Dinheiro.arredondar(taxaBase * getMultiplicador());
    }

    // clube volta para o banco: sem dono e multiplicador 1,0
    public void voltarAoBanco() {
        dono = null;
        valorizacoes = 0;
    }

    public void prepararNovaPartida() {
        voltarAoBanco();
        maiorTaxaCobrada = 0;
    }

    public void registrarTaxaCobrada(double taxa) {
        if (taxa > maiorTaxaCobrada) {
            maiorTaxaCobrada = taxa;
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public double getValorAquisicao() {
        return valorAquisicao;
    }

    public void setValorAquisicao(double valorAquisicao) {
        this.valorAquisicao = valorAquisicao;
    }

    public double getTaxaBase() {
        return taxaBase;
    }

    public void setTaxaBase(double taxaBase) {
        this.taxaBase = taxaBase;
    }

    public Jogador getDono() {
        return dono;
    }

    public void setDono(Jogador dono) {
        this.dono = dono;
    }

    public double getMaiorTaxaCobrada() {
        return maiorTaxaCobrada;
    }
}
