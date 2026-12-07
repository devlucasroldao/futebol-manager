package jogo;

import estruturas.Fila;
import estruturas.Tabuleiro;
import java.util.ArrayList;
import java.util.Random;
import modelo.Carta;
import modelo.Casa;
import modelo.Clube;
import modelo.Configuracao;
import modelo.EntradaHistorico;
import modelo.Jogador;
import modelo.TipoCasa;
import ui.Console;
import util.Dinheiro;

/**
 * Controla a partida: rodadas, turnos, movimento no tabuleiro, efeitos das casas,
 * cartas e pagamentos (com venda forçada e falência).
 */
public class Jogo {

    private static final double PERCENTUAL_FOLHA = 0.01;
    private static final double PERCENTUAL_PREMIACAO = 0.02;
    private static final double PERCENTUAL_VENDA_FORCADA = 0.50;
    private static final double LIMITE_COMPRA_AUTOMATICA = 0.10;

    private final Configuracao config;
    private final ArrayList<Jogador> jogadores; // ordem de cadastro
    private final ArrayList<Clube> clubes;
    private final Tabuleiro tabuleiro;
    private final Random random;
    private final Baralho baralho;
    private final Fila<EntradaHistorico> historico;
    private final Fila<Jogador> filaTurnos = new Fila<>();

    private int rodada = 0;
    private int turnosRestantesNaRodada = 0;
    private int entradasDescartadas = 0;
    private int totalEliminados = 0;
    private boolean decisoesAutomaticas = false;
    private boolean encerrado = false;
    private int[] dadosDeTeste = null;
    private StringBuilder resumoTurno = new StringBuilder(); // vira o "efeito" no histórico

    public Jogo(Configuracao config, ArrayList<Jogador> jogadores, ArrayList<Clube> clubes) {
        this.config = config;
        this.jogadores = jogadores;
        this.clubes = clubes;
        for (Clube c : clubes) {
            c.prepararNovaPartida();
        }
        random = new Random(config.getSemente());
        tabuleiro = Tabuleiro.montar(clubes);
        baralho = new Baralho(random);
        historico = new Fila<>(config.getCapacidadeHistorico());
        // a ordem de cadastro define a ordem dos turnos
        for (Jogador j : jogadores) {
            j.prepararNovaPartida(config.getSaldoInicial(), tabuleiro.getInicio());
            filaTurnos.enfileirar(j);
        }
    }

    // ===================== CONTROLE DE RODADAS E TURNOS =====================

    /**
     * Joga o próximo turno. O jogador da vez sai da frente da fila de turnos
     * e, se não foi eliminado, volta para o fim dela.
     */
    public void jogarProximoTurno() {
        if (encerrado) {
            System.out.println("A partida já foi encerrada.");
            return;
        }
        Jogador jogador = null;
        while (jogador == null) {
            if (turnosRestantesNaRodada == 0) {
                if (rodada >= config.getMaxRodadas()) {
                    encerrar("limite de " + config.getMaxRodadas() + " rodadas atingido");
                    return;
                }
                rodada++;
                turnosRestantesNaRodada = filaTurnos.tamanho();
                System.out.println();
                System.out.println("==================== RODADA " + rodada + " ====================");
            }
            Jogador candidato = filaTurnos.desenfileirar();
            turnosRestantesNaRodada--;
            if (!candidato.isEliminado()) {
                jogador = candidato;
            }
            // eliminado não volta para a fila
        }

        executarTurno(jogador);

        if (!jogador.isEliminado()) {
            filaTurnos.enfileirar(jogador);
        }
        verificarFimDeJogo();
    }

    private void executarTurno(Jogador j) {
        resumoTurno = new StringBuilder();
        double saldoAntes = j.getSaldo();
        System.out.println();
        System.out.println("---------------------------------------------------------------");
        System.out.println("RODADA " + rodada + " | Vez de: " + j.getNome());
        System.out.println("Posição atual: " + j.getPosicao().descricao() + " | Saldo: " + Dinheiro.formatar(saldoAntes));

        int d1;
        int d2;
        if (dadosDeTeste != null) {
            d1 = dadosDeTeste[0];
            d2 = dadosDeTeste[1];
            dadosDeTeste = null;
            System.out.println("(modo de teste: dados informados manualmente)");
        } else {
            d1 = random.nextInt(6) + 1;
            d2 = random.nextInt(6) + 1;
        }
        int soma = d1 + d2;
        System.out.println("Dados lançados: " + d1 + " + " + d2 + " = " + soma);

        mover(j, soma, true);
        String destino = j.getPosicao().descricao();
        aplicarEfeitoDaCasa(j, true, true);

        System.out.println("Saldo de " + j.getNome() + ": " + Dinheiro.formatar(saldoAntes)
                + " -> " + Dinheiro.formatar(j.getSaldo()));

        EntradaHistorico entrada = new EntradaHistorico(rodada, j.getNome(), d1 + " + " + d2 + " = " + soma,
                destino, resumoTurno.toString());
        if (historico.enfileirar(entrada) != null) {
            entradasDescartadas++;
        }
    }

    private void verificarFimDeJogo() {
        if (encerrado) {
            return;
        }
        if (contarNaoEliminados() <= 1) {
            encerrar("restou apenas um jogador não eliminado");
        } else if (rodada >= config.getMaxRodadas() && !restamTurnosNaRodada()) {
            encerrar("limite de " + config.getMaxRodadas() + " rodadas atingido");
        }
    }

    // confere se ainda falta alguém (não eliminado) jogar na rodada atual
    private boolean restamTurnosNaRodada() {
        int contados = 0;
        for (Jogador j : filaTurnos) {
            if (contados == turnosRestantesNaRodada) {
                break;
            }
            if (!j.isEliminado()) {
                return true;
            }
            contados++;
        }
        return false;
    }

    private int contarNaoEliminados() {
        int total = 0;
        for (Jogador j : jogadores) {
            if (!j.isEliminado()) {
                total++;
            }
        }
        return total;
    }

    public void jogarAteOFim() {
        decisoesAutomaticas = true;
        while (!encerrado) {
            jogarProximoTurno();
        }
    }

    public void encerrar(String motivo) {
        if (encerrado) {
            return;
        }
        encerrado = true;
        new Relatorio(this).imprimir(motivo);
    }

    // ===================== MOVIMENTO NO TABULEIRO =====================

    /**
     * Anda casa por casa usando next (para frente) ou prev (para trás).
     * Não usa índice nem aritmética de posição: só segue as ligações da lista.
     */
    private void mover(Jogador j, int passos, boolean paraFrente) {
        StringBuilder caminho = new StringBuilder(String.format("%02d", j.getPosicao().getIndice()));
        ArrayList<String> avisos = new ArrayList<>();

        for (int i = 0; i < passos; i++) {
            Casa atual = j.getPosicao();
            if (paraFrente) {
                Casa proxima = atual.getNext();
                j.setPosicao(proxima);
                if (proxima.getTipo() == TipoCasa.INICIO) {
                    avisos.add(chegarAoInicioPelaFrente(j));
                }
            } else {
                if (atual.getTipo() == TipoCasa.INICIO) {
                    avisos.add(sairDoInicioParaTras(j));
                }
                j.setPosicao(atual.getPrev());
            }
            caminho.append(String.format(" -> %02d", j.getPosicao().getIndice()));
        }

        String sentido = paraFrente ? "para frente (next)" : "para trás (prev)";
        System.out.println("Movimento " + sentido + ", casa a casa: " + caminho);
        for (String aviso : avisos) {
            System.out.println(aviso);
        }
        System.out.println("Casa de destino: " + j.getPosicao().descricao());
    }

    // usado pela carta "Avance até o Início": anda pelo next até chegar no Início
    private void moverAteOInicio(Jogador j) {
        int passos = 0;
        Casa c = j.getPosicao();
        do {
            c = c.getNext();
            passos++;
        } while (c.getTipo() != TipoCasa.INICIO);
        mover(j, passos, true);
    }

    private String chegarAoInicioPelaFrente(Jogador j) {
        if (j.getVoltasPendentes() > 0) {
            j.diminuirVoltasPendentes();
            anotar("reposição de volta no Início (sem patrocínio)");
            return ">> Passou pelo Início: REPOSIÇÃO DE VOLTA. " + j.getNome()
                    + " tinha uma volta pendente de um retrocesso, então NÃO recebe patrocínio."
                    + "\n   Voltas pendentes agora: " + j.getVoltasPendentes();
        }
        double antes = j.getSaldo();
        j.creditar(config.getPatrocinio());
        j.completarTemporada();
        anotar("patrocínio +" + Dinheiro.formatar(config.getPatrocinio()));
        return ">> Passou pelo Início andando para frente: PATROCÍNIO de " + Dinheiro.formatar(config.getPatrocinio())
                + " (saldo " + Dinheiro.formatar(antes) + " -> " + Dinheiro.formatar(j.getSaldo()) + ")"
                + "\n   Temporadas completas: " + j.getTemporadas();
    }

    private String sairDoInicioParaTras(Jogador j) {
        j.aumentarVoltasPendentes();
        anotar("cruzou o Início para trás (sem patrocínio)");
        return ">> Saiu do Início andando para trás: retrocesso NÃO paga patrocínio."
                + "\n   Voltas pendentes de " + j.getNome() + ": " + j.getVoltasPendentes()
                + " (a próxima chegada ao Início pela frente não paga)";
    }

    // ===================== EFEITOS DAS CASAS =====================

    private void aplicarEfeitoDaCasa(Jogador j, boolean podeTirarCarta, boolean chegouPelaFrente) {
        Casa casa = j.getPosicao();
        switch (casa.getTipo()) {
            case INICIO:
                if (chegouPelaFrente) {
                    System.out.println("Parou no Início (a passagem já foi tratada acima).");
                } else {
                    System.out.println("Parou no Início por retrocesso: isso não gera nenhum evento.");
                }
                break;
            case CLUBE:
                casaDeClube(j, casa.getClube());
                break;
            case FOLHA_SALARIAL:
                folhaSalarial(j);
                break;
            case PREMIACAO:
                premiacaoDeTitulos(j);
                break;
            case SORTE_REVES:
                if (podeTirarCarta) {
                    sorteReves(j);
                } else {
                    System.out.println("Parou em Sorte/Revés por causa de uma carta: nenhuma carta nova é sorteada.");
                }
                break;
            default:
                break;
        }
    }

    private void casaDeClube(Jogador j, Clube clube) {
        Jogador dono = clube.getDono();

        if (dono == null) {
            System.out.println("Clube sem proprietário: " + clube.getNome() + " | valor "
                    + Dinheiro.formatar(clube.getValorAquisicao()) + " | taxa base " + Dinheiro.formatar(clube.getTaxaBase()));
            if (j.getSaldo() >= clube.getValorAquisicao()) {
                boolean comprar;
                if (decisoesAutomaticas) {
                    double saldoDepois = j.getSaldo() - clube.getValorAquisicao();
                    comprar = saldoDepois > LIMITE_COMPRA_AUTOMATICA * config.getSaldoInicial();
                    System.out.println("(decisão automática) " + (comprar ? "comprar" : "não comprar"));
                } else {
                    comprar = Console.lerSimNao("Deseja comprar o " + clube.getNome() + " por "
                            + Dinheiro.formatar(clube.getValorAquisicao()) + "? (S/N): ");
                }
                if (comprar) {
                    double antes = j.getSaldo();
                    j.debitar(clube.getValorAquisicao());
                    clube.setDono(j);
                    j.adicionarClube(clube);
                    System.out.println("COMPRA CONFIRMADA: " + j.getNome() + " agora é dono do " + clube.getNome()
                            + ". Saldo: " + Dinheiro.formatar(antes) + " -> " + Dinheiro.formatar(j.getSaldo()));
                    anotar("comprou " + clube.getNome() + " por " + Dinheiro.formatar(clube.getValorAquisicao()));
                    return; // a visita da compra não conta para a valorização
                }
            } else {
                System.out.println("Saldo insuficiente para comprar o " + clube.getNome() + ".");
            }
            clube.registrarVisita();
            System.out.println("Visita sem compra: o multiplicador do " + clube.getNome() + " agora é "
                    + clube.getMultiplicadorTexto());
            anotar("não comprou " + clube.getNome() + " (mult. " + clube.getMultiplicadorTexto() + ")");

        } else if (dono == j) {
            System.out.println("O " + clube.getNome() + " é seu. Nada acontece.");
            anotar("clube próprio, nada acontece");

        } else {
            // visita de adversário: valoriza e cobra a taxa com o multiplicador atualizado
            clube.registrarVisita();
            double taxa = clube.getTaxaAtual();
            System.out.println("Taxa de mando de campo do " + clube.getNome() + " (dono: " + dono.getNome() + ")");
            System.out.println("  Cálculo: taxa base " + Dinheiro.formatar(clube.getTaxaBase()) + " x multiplicador "
                    + clube.getMultiplicadorTexto() + " = " + Dinheiro.formatar(taxa));
            double antesVisitante = j.getSaldo();
            double antesDono = dono.getSaldo();
            double pago = cobrar(j, dono, taxa);
            dono.somarTaxaRecebida(pago);
            clube.registrarTaxaCobrada(taxa);
            System.out.println("  Débito  " + j.getNome() + ": " + Dinheiro.formatar(antesVisitante) + " -> "
                    + Dinheiro.formatar(j.getSaldo()));
            System.out.println("  Crédito " + dono.getNome() + ": " + Dinheiro.formatar(antesDono) + " -> "
                    + Dinheiro.formatar(dono.getSaldo()));
            if (!j.isEliminado()) {
                anotar("pagou taxa de " + Dinheiro.formatar(pago) + " a " + dono.getNome()
                        + " (x" + clube.getMultiplicadorTexto() + ")");
            }
        }
    }

    private void folhaSalarial(Jogador j) {
        if (j.getClubes().isEmpty()) {
            System.out.println("Folha Salarial: " + j.getNome() + " não possui clubes, então não paga nada.");
            anotar("Folha Salarial: sem clubes, nada a pagar");
            return;
        }
        System.out.println("Folha Salarial: paga ao banco 1% do valor original de cada clube:");
        double total = 0;
        for (Clube c : j.getClubes()) {
            double parte = Dinheiro.arredondar(c.getValorAquisicao() * PERCENTUAL_FOLHA);
            total += parte;
            System.out.println("  " + c.getNome() + " (" + Dinheiro.formatar(c.getValorAquisicao()) + ") -> "
                    + Dinheiro.formatar(parte));
        }
        total = Dinheiro.arredondar(total);
        System.out.println("  Total da folha: " + Dinheiro.formatar(total));
        cobrar(j, null, total);
        if (!j.isEliminado()) {
            anotar("pagou folha salarial de " + Dinheiro.formatar(total));
        }
    }

    private void premiacaoDeTitulos(Jogador j) {
        if (j.getClubes().isEmpty()) {
            System.out.println("Premiação de Títulos: " + j.getNome() + " não possui clubes, então não recebe nada.");
            anotar("Premiação: sem clubes, nada a receber");
            return;
        }
        System.out.println("Premiação de Títulos: recebe do banco 2% do valor original de cada clube:");
        double total = 0;
        for (Clube c : j.getClubes()) {
            double parte = Dinheiro.arredondar(c.getValorAquisicao() * PERCENTUAL_PREMIACAO);
            total += parte;
            System.out.println("  " + c.getNome() + " (" + Dinheiro.formatar(c.getValorAquisicao()) + ") -> "
                    + Dinheiro.formatar(parte));
        }
        total = Dinheiro.arredondar(total);
        j.creditar(total);
        System.out.println("  Total recebido: " + Dinheiro.formatar(total));
        anotar("recebeu premiação de " + Dinheiro.formatar(total));
    }

    // ===================== CARTAS DE SORTE/REVÉS =====================

    private void sorteReves(Jogador j) {
        Carta carta = baralho.tirarDoTopo();
        System.out.println("Carta retirada do TOPO da pilha: " + carta);
        anotar("carta #" + carta.getNumero());

        switch (carta.getTipo()) {
            case RECEBER_DO_BANCO:
                j.creditar(carta.getValor());
                System.out.println("  " + j.getNome() + " recebeu " + Dinheiro.formatar(carta.getValor()) + " do banco.");
                anotar("recebeu " + Dinheiro.formatar(carta.getValor()));
                break;
            case AVANCAR:
                mover(j, (int) carta.getValor(), true);
                aplicarEfeitoDaCasa(j, false, true);
                break;
            case AVANCAR_ATE_INICIO:
                moverAteOInicio(j);
                aplicarEfeitoDaCasa(j, false, true);
                break;
            case VOLTAR:
                mover(j, (int) carta.getValor(), false);
                aplicarEfeitoDaCasa(j, false, false);
                break;
            case RECEBER_DE_TODOS:
                for (Jogador outro : jogadores) {
                    if (outro != j && !outro.isEliminado()) {
                        double antes = outro.getSaldo();
                        double pago = cobrar(outro, j, carta.getValor());
                        System.out.println("  " + outro.getNome() + " pagou " + Dinheiro.formatar(pago) + " a "
                                + j.getNome() + " (saldo " + Dinheiro.formatar(antes) + " -> "
                                + Dinheiro.formatar(outro.getSaldo()) + ")");
                    }
                }
                anotar("recebeu " + Dinheiro.formatar(carta.getValor()) + " de cada adversário");
                break;
            case PAGAR_AO_BANCO:
                cobrar(j, null, carta.getValor());
                if (!j.isEliminado()) {
                    System.out.println("  " + j.getNome() + " pagou " + Dinheiro.formatar(carta.getValor()) + " ao banco.");
                    anotar("pagou " + Dinheiro.formatar(carta.getValor()) + " ao banco");
                }
                break;
            case PAGAR_A_TODOS:
                for (Jogador outro : jogadores) {
                    if (j.isEliminado()) {
                        break;
                    }
                    if (outro != j && !outro.isEliminado()) {
                        double antes = outro.getSaldo();
                        double pago = cobrar(j, outro, carta.getValor());
                        System.out.println("  " + j.getNome() + " pagou " + Dinheiro.formatar(pago) + " a "
                                + outro.getNome() + " (saldo dele " + Dinheiro.formatar(antes) + " -> "
                                + Dinheiro.formatar(outro.getSaldo()) + ")");
                    }
                }
                if (!j.isEliminado()) {
                    anotar("pagou " + Dinheiro.formatar(carta.getValor()) + " a cada adversário");
                }
                break;
            case PERDER_PERCENTUAL_PATRIMONIO:
                double patrimonio = j.getPatrimonio();
                double perda = Dinheiro.arredondar(patrimonio * carta.getValor() / 100.0);
                System.out.println("  Patrimônio de " + j.getNome() + ": " + Dinheiro.formatar(patrimonio)
                        + " -> 5% = " + Dinheiro.formatar(perda));
                cobrar(j, null, perda);
                if (!j.isEliminado()) {
                    anotar("perdeu " + Dinheiro.formatar(perda) + " (5% do patrimônio)");
                }
                break;
            default:
                break;
        }

        baralho.descartar(carta);
        System.out.println("Carta enviada para a pilha de descarte. Monte: " + baralho.tamanhoMonte()
                + " carta(s) | Descarte: " + baralho.tamanhoDescarte() + " carta(s)");
    }

    // ===================== PAGAMENTOS, VENDA FORÇADA E FALÊNCIA =====================

    /**
     * Cobra um valor do devedor. Credor null = banco.
     * 1) se o saldo cobre, debita;
     * 2) senão, vende clubes ao banco (do menor para o maior valor) por 50% até cobrir;
     * 3) se nem assim cobrir, o jogador vai à falência: o credor recebe tudo o que ele tinha.
     * Devolve quanto foi efetivamente pago.
     */
    private double cobrar(Jogador devedor, Jogador credor, double valor) {
        valor = Dinheiro.arredondar(valor);
        if (devedor.getSaldo() >= valor) {
            devedor.debitar(valor);
            creditar(credor, valor);
            return valor;
        }

        System.out.println("  !! " + devedor.getNome() + " precisa pagar " + Dinheiro.formatar(valor)
                + ", mas tem só " + Dinheiro.formatar(devedor.getSaldo()) + " em saldo.");
        if (!devedor.getClubes().isEmpty()) {
            System.out.println("  !! VENDA FORÇADA: clubes vendidos ao banco por 50% do valor original, do menor para o maior:");
        }
        Clube[] ordem = Ordenacao.clubesPorValorCrescente(devedor.getClubes());
        for (Clube c : ordem) {
            if (devedor.getSaldo() >= valor) {
                break;
            }
            double valorVenda = Dinheiro.arredondar(c.getValorAquisicao() * PERCENTUAL_VENDA_FORCADA);
            devedor.removerClube(c);
            c.voltarAoBanco();
            devedor.creditar(valorVenda);
            System.out.println("     - " + c.getNome() + " vendido por " + Dinheiro.formatar(valorVenda)
                    + " -> voltou ao banco (sem proprietário, multiplicador 1,0). Saldo: "
                    + Dinheiro.formatar(devedor.getSaldo()));
            anotar("venda forçada de " + c.getNome());
        }

        if (devedor.getSaldo() >= valor) {
            devedor.debitar(valor);
            creditar(credor, valor);
            System.out.println("  Dívida paga depois da venda forçada. Saldo de " + devedor.getNome() + ": "
                    + Dinheiro.formatar(devedor.getSaldo()));
            return valor;
        }

        // falência
        double tudo = devedor.getSaldo();
        devedor.debitar(tudo);
        creditar(credor, tudo);
        for (Clube c : Ordenacao.clubesPorValorCrescente(devedor.getClubes())) {
            devedor.removerClube(c);
            c.voltarAoBanco();
        }
        totalEliminados++;
        devedor.eliminar(totalEliminados);
        String quemRecebe = credor == null ? "O banco" : credor.getNome();
        System.out.println("  XX FALÊNCIA! " + devedor.getNome() + " não conseguiu pagar " + Dinheiro.formatar(valor)
                + " nem vendendo todos os clubes.");
        System.out.println("  XX " + quemRecebe + " recebeu tudo o que ele tinha: " + Dinheiro.formatar(tudo) + ".");
        System.out.println("  XX " + devedor.getNome() + " foi ELIMINADO. Patrimônio final: " + Dinheiro.formatar(0)
                + ". Todos os clubes dele voltaram ao banco (sem proprietário).");
        anotar("FALÊNCIA: eliminado");
        return tudo;
    }

    private void creditar(Jogador credor, double valor) {
        if (credor != null) {
            credor.creditar(valor);
        }
    }

    private void anotar(String texto) {
        if (resumoTurno.length() > 0) {
            resumoTurno.append("; ");
        }
        resumoTurno.append(texto);
    }

    // ===================== TELAS DE CONSULTA =====================

    public void exibirHistorico() {
        System.out.println("HISTÓRICO DAS ÚLTIMAS RODADAS (fila: " + historico.tamanho() + "/" + historico.getCapacidade()
                + " entradas | descartadas automaticamente por lotação: " + entradasDescartadas + ")");
        if (historico.estaVazia()) {
            System.out.println("  Nenhum turno jogado ainda.");
            return;
        }
        System.out.println(" Rod | Jogador        | Dados      | Casa de destino            | Efeito aplicado");
        for (EntradaHistorico e : historico) {
            System.out.println(e);
        }
    }

    public void exibirEstado() {
        System.out.println("ESTADO DO JOGO | Rodada " + rodada + " de " + config.getMaxRodadas()
                + " | Próximo a jogar: " + getNomeDoProximo());
        System.out.println(String.format("%-14s | %-9s | %-26s | %16s | %6s | %16s | %5s | %6s | %15s",
                "Jogador", "Status", "Posição", "Saldo", "Clubes", "Patrimônio", "Temp.", "V.pend", "Taxas recebidas"));
        for (Jogador j : jogadores) {
            System.out.println(String.format("%-14s | %-9s | %-26s | %16s | %6d | %16s | %5d | %6d | %15s",
                    j.getNome(), j.getStatus().getDescricao(), j.getPosicao().descricao(),
                    Dinheiro.formatar(j.getSaldo()), j.getClubes().size(), Dinheiro.formatar(j.getPatrimonio()),
                    j.getTemporadas(), j.getVoltasPendentes(), Dinheiro.formatar(j.getTotalTaxasRecebidas())));
        }
        System.out.println("Clubes de cada jogador:");
        for (Jogador j : jogadores) {
            StringBuilder sb = new StringBuilder();
            for (Clube c : j.getClubes()) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(c.getNome()).append(" (x").append(c.getMultiplicadorTexto()).append(")");
            }
            System.out.println("  " + j.getNome() + ": " + (sb.length() == 0 ? "nenhum" : sb.toString()));
        }
        System.out.println("Baralho: " + baralho.tamanhoMonte() + " carta(s) no monte | "
                + baralho.tamanhoDescarte() + " no descarte | Decisões automáticas: "
                + (decisoesAutomaticas ? "ligadas" : "desligadas"));
    }

    public String getNomeDoProximo() {
        if (turnosRestantesNaRodada == 0 || encerrado) {
            for (Jogador j : filaTurnos) {
                if (!j.isEliminado()) {
                    return j.getNome() + " (início da rodada " + (rodada + 1) + ")";
                }
            }
        }
        for (Jogador j : filaTurnos) {
            if (!j.isEliminado()) {
                return j.getNome();
            }
        }
        return "-";
    }

    // ===================== MODO DE TESTE =====================

    public void definirDadosDeTeste(int d1, int d2) {
        dadosDeTeste = new int[] {d1, d2};
    }

    public boolean colocarCartaNoTopo(int numero) {
        return baralho.colocarNoTopo(numero);
    }

    public Carta getCartaDoTopo() {
        return baralho.espiarTopo();
    }

    public void alternarDecisoesAutomaticas() {
        decisoesAutomaticas = !decisoesAutomaticas;
    }

    // ===================== GETTERS =====================

    public boolean isEncerrado() {
        return encerrado;
    }

    public boolean isDecisoesAutomaticas() {
        return decisoesAutomaticas;
    }

    public int getRodada() {
        return rodada;
    }

    public Configuracao getConfig() {
        return config;
    }

    public ArrayList<Jogador> getJogadores() {
        return jogadores;
    }

    public ArrayList<Clube> getClubes() {
        return clubes;
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }
}
