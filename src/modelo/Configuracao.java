package modelo;

/** Configurações da partida. Todas podem ser alteradas pelo menu antes de iniciar. */
public class Configuracao {

    private double saldoInicial = 1_000_000.00;
    private double patrocinio = 100_000.00;
    private int maxRodadas = 60;
    private int capacidadeHistorico = 10;
    private long semente = 2026;

    public double getSaldoInicial() {
        return saldoInicial;
    }

    public void setSaldoInicial(double saldoInicial) {
        this.saldoInicial = saldoInicial;
    }

    public double getPatrocinio() {
        return patrocinio;
    }

    public void setPatrocinio(double patrocinio) {
        this.patrocinio = patrocinio;
    }

    public int getMaxRodadas() {
        return maxRodadas;
    }

    public void setMaxRodadas(int maxRodadas) {
        this.maxRodadas = maxRodadas;
    }

    public int getCapacidadeHistorico() {
        return capacidadeHistorico;
    }

    public void setCapacidadeHistorico(int capacidadeHistorico) {
        this.capacidadeHistorico = capacidadeHistorico;
    }

    public long getSemente() {
        return semente;
    }

    public void setSemente(long semente) {
        this.semente = semente;
    }
}
