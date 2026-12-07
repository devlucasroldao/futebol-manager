package ui;

import java.util.ArrayList;
import jogo.Baralho;
import jogo.Jogo;
import modelo.Carta;
import modelo.Clube;
import modelo.Configuracao;
import modelo.Jogador;
import util.Dinheiro;

/**
 * Menus do console: configuração (CRUD de clubes e jogadores, configurações, dados de teste)
 * e controle da partida em andamento.
 */
public class Menu {

    private static final String NOME_EQUIPE = "Lucas Roldão Cardoso";
    private static final int MAX_CLUBES = 40;
    private static final int MIN_CLUBES = 10;
    private static final int MAX_JOGADORES = 6;
    private static final int MIN_JOGADORES = 2;

    // ArrayList só na fase de configuração: acesso pela posição na listagem e N pequeno
    private final ArrayList<Clube> clubes = new ArrayList<>();
    private final ArrayList<Jogador> jogadores = new ArrayList<>();
    private final Configuracao config = new Configuracao();

    public void executar() {
        System.out.println("==============================================================");
        System.out.println("                 FUTEBOL MANAGER - JOGO DE TABULEIRO");
        System.out.println("            Equipe: " + NOME_EQUIPE + " (1 integrante)");
        System.out.println("      Algoritmos e Estruturas de Dados - ADS - ULBRA Torres");
        System.out.println("==============================================================");

        int opcao;
        do {
            System.out.println();
            System.out.println("=============== MENU PRINCIPAL | Equipe: " + NOME_EQUIPE + " ===============");
            System.out.println("Clubes cadastrados: " + clubes.size() + " | Jogadores cadastrados: " + jogadores.size());
            System.out.println(" 1 - Clubes (cadastrar, listar, atualizar, remover)");
            System.out.println(" 2 - Jogadores (cadastrar, listar, atualizar, remover)");
            System.out.println(" 3 - Configurações da partida");
            System.out.println(" 4 - Carregar dados de teste (clubes e jogadores)");
            System.out.println(" 5 - Iniciar partida");
            System.out.println(" 0 - Sair");
            opcao = Console.lerInteiro("Opção: ", 0, 5);
            switch (opcao) {
                case 1:
                    menuClubes();
                    break;
                case 2:
                    menuJogadores();
                    break;
                case 3:
                    menuConfiguracoes();
                    break;
                case 4:
                    carregarDadosDeTeste();
                    break;
                case 5:
                    iniciarPartida();
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
        System.out.println("Programa encerrado. Até a próxima!");
    }

    // ===================== CLUBES =====================

    private void menuClubes() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- CLUBES (" + clubes.size() + "/" + MAX_CLUBES + ") ---");
            System.out.println(" 1 - Cadastrar | 2 - Listar | 3 - Atualizar | 4 - Remover | 0 - Voltar");
            opcao = Console.lerInteiro("Opção: ", 0, 4);
            switch (opcao) {
                case 1:
                    cadastrarClube();
                    break;
                case 2:
                    listarClubes();
                    break;
                case 3:
                    atualizarClube();
                    break;
                case 4:
                    removerClube();
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void cadastrarClube() {
        if (clubes.size() >= MAX_CLUBES) {
            System.out.println("Limite de " + MAX_CLUBES + " clubes atingido.");
            return;
        }
        String nome = lerNomeClube(null);
        double valor = Console.lerValorPositivo("Valor de aquisição (R$): ");
        double taxa = Console.lerValorPositivo("Taxa de mando de campo base (R$): ");
        clubes.add(new Clube(nome, valor, taxa));
        System.out.println("Clube " + nome + " cadastrado com sucesso!");
    }

    private void listarClubes() {
        if (clubes.isEmpty()) {
            System.out.println("Nenhum clube cadastrado.");
            return;
        }
        System.out.println(String.format(" %-3s | %-20s | %18s | %18s", "Nº", "Clube", "Valor de aquisição", "Taxa de mando base"));
        for (int i = 0; i < clubes.size(); i++) {
            Clube c = clubes.get(i);
            System.out.println(String.format(" %-3d | %-20s | %18s | %18s", i + 1, c.getNome(),
                    Dinheiro.formatar(c.getValorAquisicao()), Dinheiro.formatar(c.getTaxaBase())));
        }
        System.out.println("Total: " + clubes.size() + " clube(s). Mínimo para iniciar: " + MIN_CLUBES + ".");
    }

    private void atualizarClube() {
        if (clubes.isEmpty()) {
            System.out.println("Nenhum clube cadastrado.");
            return;
        }
        listarClubes();
        int n = Console.lerInteiro("Número do clube a atualizar (0 cancela): ", 0, clubes.size());
        if (n == 0) {
            return;
        }
        Clube c = clubes.get(n - 1);
        System.out.println("Deixe em branco e aperte Enter para manter o valor atual.");
        String nome = Console.lerLinha("Novo nome [" + c.getNome() + "]: ");
        if (!nome.isEmpty()) {
            if (nomeDeClubeExiste(nome, c)) {
                System.out.println("Já existe um clube com esse nome. Nome mantido.");
            } else {
                c.setNome(nome);
            }
        }
        Double valor = Console.lerValorPositivoOuVazio("Novo valor de aquisição [" + Dinheiro.formatar(c.getValorAquisicao()) + "]: ");
        if (valor != null) {
            c.setValorAquisicao(valor);
        }
        Double taxa = Console.lerValorPositivoOuVazio("Nova taxa base [" + Dinheiro.formatar(c.getTaxaBase()) + "]: ");
        if (taxa != null) {
            c.setTaxaBase(taxa);
        }
        System.out.println("Clube atualizado.");
    }

    private void removerClube() {
        if (clubes.isEmpty()) {
            System.out.println("Nenhum clube cadastrado.");
            return;
        }
        listarClubes();
        int n = Console.lerInteiro("Número do clube a remover (0 cancela): ", 0, clubes.size());
        if (n == 0) {
            return;
        }
        Clube c = clubes.get(n - 1);
        if (Console.lerSimNao("Confirma a remoção do " + c.getNome() + "? (S/N): ")) {
            clubes.remove(n - 1);
            System.out.println("Clube removido.");
        }
    }

    private String lerNomeClube(Clube ignorar) {
        while (true) {
            String nome = Console.lerTextoObrigatorio("Nome do clube: ");
            if (!nomeDeClubeExiste(nome, ignorar)) {
                return nome;
            }
            System.out.println("Já existe um clube chamado " + nome + ". Escolha outro nome.");
        }
    }

    private boolean nomeDeClubeExiste(String nome, Clube ignorar) {
        for (Clube c : clubes) {
            if (c != ignorar && c.getNome().equalsIgnoreCase(nome)) {
                return true;
            }
        }
        return false;
    }

    // ===================== JOGADORES =====================

    private void menuJogadores() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- JOGADORES (" + jogadores.size() + "/" + MAX_JOGADORES + ") ---");
            System.out.println(" 1 - Cadastrar | 2 - Listar | 3 - Atualizar | 4 - Remover | 0 - Voltar");
            opcao = Console.lerInteiro("Opção: ", 0, 4);
            switch (opcao) {
                case 1:
                    cadastrarJogador();
                    break;
                case 2:
                    listarJogadores();
                    break;
                case 3:
                    atualizarJogador();
                    break;
                case 4:
                    removerJogador();
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void cadastrarJogador() {
        if (jogadores.size() >= MAX_JOGADORES) {
            System.out.println("Limite de " + MAX_JOGADORES + " jogadores atingido.");
            return;
        }
        String nome = lerNomeJogador(null);
        jogadores.add(new Jogador(nome));
        System.out.println("Jogador " + nome + " cadastrado! Ordem no turno: " + jogadores.size() + "º.");
    }

    private void listarJogadores() {
        if (jogadores.isEmpty()) {
            System.out.println("Nenhum jogador cadastrado.");
            return;
        }
        System.out.println(" Ordem do turno | Nome");
        for (int i = 0; i < jogadores.size(); i++) {
            System.out.println(String.format(" %-14s | %s", (i + 1) + "º", jogadores.get(i).getNome()));
        }
        System.out.println("Total: " + jogadores.size() + " jogador(es). Mínimo para iniciar: " + MIN_JOGADORES
                + " | saldo inicial configurado: " + Dinheiro.formatar(config.getSaldoInicial()));
    }

    private void atualizarJogador() {
        if (jogadores.isEmpty()) {
            System.out.println("Nenhum jogador cadastrado.");
            return;
        }
        listarJogadores();
        int n = Console.lerInteiro("Número do jogador a atualizar (0 cancela): ", 0, jogadores.size());
        if (n == 0) {
            return;
        }
        Jogador j = jogadores.get(n - 1);
        j.setNome(lerNomeJogador(j));
        System.out.println("Jogador atualizado.");
    }

    private void removerJogador() {
        if (jogadores.isEmpty()) {
            System.out.println("Nenhum jogador cadastrado.");
            return;
        }
        listarJogadores();
        int n = Console.lerInteiro("Número do jogador a remover (0 cancela): ", 0, jogadores.size());
        if (n == 0) {
            return;
        }
        Jogador j = jogadores.get(n - 1);
        if (Console.lerSimNao("Confirma a remoção de " + j.getNome() + "? (S/N): ")) {
            jogadores.remove(n - 1);
            System.out.println("Jogador removido.");
        }
    }

    private String lerNomeJogador(Jogador ignorar) {
        while (true) {
            String nome = Console.lerTextoObrigatorio("Nome do jogador: ");
            boolean repetido = false;
            for (Jogador j : jogadores) {
                if (j != ignorar && j.getNome().equalsIgnoreCase(nome)) {
                    repetido = true;
                }
            }
            if (!repetido) {
                return nome;
            }
            System.out.println("Já existe um jogador chamado " + nome + ". Escolha outro nome.");
        }
    }

    // ===================== CONFIGURAÇÕES E DADOS DE TESTE =====================

    private void menuConfiguracoes() {
        int opcao;
        do {
            System.out.println();
            System.out.println("--- CONFIGURAÇÕES DA PARTIDA ---");
            System.out.println(" 1 - Saldo inicial dos jogadores ........ " + Dinheiro.formatar(config.getSaldoInicial()));
            System.out.println(" 2 - Patrocínio por volta completa ...... " + Dinheiro.formatar(config.getPatrocinio()));
            System.out.println(" 3 - Número máximo de rodadas ........... " + config.getMaxRodadas());
            System.out.println(" 4 - Capacidade do histórico (N) ........ " + config.getCapacidadeHistorico());
            System.out.println(" 5 - Semente do gerador aleatório ....... " + config.getSemente());
            System.out.println(" 0 - Voltar");
            opcao = Console.lerInteiro("Alterar qual? ", 0, 5);
            switch (opcao) {
                case 1:
                    config.setSaldoInicial(Console.lerValorPositivo("Novo saldo inicial (R$): "));
                    break;
                case 2:
                    config.setPatrocinio(Console.lerValorPositivo("Novo patrocínio (R$): "));
                    break;
                case 3:
                    config.setMaxRodadas(Console.lerInteiro("Novo máximo de rodadas (1 a 1000): ", 1, 1000));
                    break;
                case 4:
                    config.setCapacidadeHistorico(Console.lerInteiro("Nova capacidade do histórico (1 a 100): ", 1, 100));
                    break;
                case 5:
                    config.setSemente(Console.lerLong("Nova semente: "));
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    // substitui os cadastros atuais pelos clubes do Brasileirão (anexo 7.1) e pelos jogadores de teste
    private void carregarDadosDeTeste() {
        clubes.clear();
        jogadores.clear();
        clubes.add(new Clube("Santos", 200_000, 20_000));
        clubes.add(new Clube("Bahia", 280_000, 28_000));
        clubes.add(new Clube("Fortaleza", 310_000, 31_000));
        clubes.add(new Clube("Vasco da Gama", 350_000, 35_000));
        clubes.add(new Clube("Fluminense", 400_000, 40_000));
        clubes.add(new Clube("Botafogo", 450_000, 45_000));
        clubes.add(new Clube("Cruzeiro", 500_000, 50_000));
        clubes.add(new Clube("Atlético Mineiro", 550_000, 55_000));
        clubes.add(new Clube("Grêmio", 600_000, 60_000));
        clubes.add(new Clube("Internacional", 650_000, 65_000));
        clubes.add(new Clube("Corinthians", 850_000, 85_000));
        clubes.add(new Clube("São Paulo", 900_000, 90_000));
        clubes.add(new Clube("Palmeiras", 950_000, 95_000));
        clubes.add(new Clube("Flamengo", 1_000_000, 100_000));
        jogadores.add(new Jogador("Lucas Roldão"));
        jogadores.add(new Jogador("Lucas Cardoso"));
        System.out.println("Dados de teste carregados: " + clubes.size() + " clubes do Campeonato Brasileiro e "
                + jogadores.size() + " jogadores (Lucas Roldão e Lucas Cardoso).");
    }

    // ===================== PARTIDA =====================

    private void iniciarPartida() {
        if (clubes.size() < MIN_CLUBES) {
            System.out.println("É preciso ter pelo menos " + MIN_CLUBES + " clubes cadastrados (hoje: " + clubes.size() + ").");
            return;
        }
        if (jogadores.size() < MIN_JOGADORES) {
            System.out.println("É preciso ter pelo menos " + MIN_JOGADORES + " jogadores cadastrados (hoje: " + jogadores.size() + ").");
            return;
        }
        Jogo jogo = new Jogo(config, jogadores, clubes);
        System.out.println();
        System.out.println("PARTIDA INICIADA! Saldo inicial: " + Dinheiro.formatar(config.getSaldoInicial())
                + " | Patrocínio: " + Dinheiro.formatar(config.getPatrocinio()) + " | Semente: " + config.getSemente());
        jogo.getTabuleiro().imprimir(false);
        menuPartida(jogo);
    }

    private void menuPartida(Jogo jogo) {
        while (!jogo.isEncerrado()) {
            System.out.println();
            System.out.println("=== PARTIDA | Rodada atual: " + jogo.getRodada() + " de " + jogo.getConfig().getMaxRodadas()
                    + " | Próximo: " + jogo.getNomeDoProximo() + " ===");
            System.out.println(" 1 - Jogar próximo turno");
            System.out.println(" 2 - Exibir histórico");
            System.out.println(" 3 - Exibir estado do jogo");
            System.out.println(" 4 - Exibir tabuleiro (com donos e multiplicadores)");
            System.out.println(" 5 - Modo de teste (informar dados / escolher carta do topo)");
            System.out.println(" 6 - Decisões automáticas: " + (jogo.isDecisoesAutomaticas() ? "LIGADAS" : "DESLIGADAS") + " (alternar)");
            System.out.println(" 7 - Modo automático: jogar até o fim da partida");
            System.out.println(" 8 - Encerrar a partida agora");
            int opcao = Console.lerInteiro("Opção: ", 1, 8);
            switch (opcao) {
                case 1:
                    jogo.jogarProximoTurno();
                    break;
                case 2:
                    jogo.exibirHistorico();
                    break;
                case 3:
                    jogo.exibirEstado();
                    break;
                case 4:
                    jogo.getTabuleiro().imprimir(true);
                    break;
                case 5:
                    menuModoTeste(jogo);
                    break;
                case 6:
                    jogo.alternarDecisoesAutomaticas();
                    System.out.println("Decisões automáticas " + (jogo.isDecisoesAutomaticas() ? "ligadas" : "desligadas") + ".");
                    break;
                case 7:
                    jogo.jogarAteOFim();
                    break;
                case 8:
                    if (Console.lerSimNao("Encerrar a partida agora e ver o relatório final? (S/N): ")) {
                        jogo.encerrar("encerrada pelo usuário");
                    }
                    break;
                default:
                    break;
            }
        }
    }

    private void menuModoTeste(Jogo jogo) {
        System.out.println();
        System.out.println("--- MODO DE TESTE ---");
        System.out.println(" 1 - Informar os dados do próximo turno");
        System.out.println(" 2 - Escolher a carta do topo da pilha");
        System.out.println(" 0 - Voltar");
        int opcao = Console.lerInteiro("Opção: ", 0, 2);
        if (opcao == 1) {
            int d1 = Console.lerInteiro("Dado 1 (1 a 6): ", 1, 6);
            int d2 = Console.lerInteiro("Dado 2 (1 a 6): ", 1, 6);
            jogo.definirDadosDeTeste(d1, d2);
            System.out.println("Dados do próximo turno definidos: " + d1 + " e " + d2 + ".");
        } else if (opcao == 2) {
            for (Carta c : Baralho.cartasPadrao()) {
                System.out.println("  " + c);
            }
            int n = Console.lerInteiro("Número da carta que deve ficar no topo: ", 1, 12);
            if (jogo.colocarCartaNoTopo(n)) {
                System.out.println("Carta colocada no topo da pilha: " + jogo.getCartaDoTopo());
            } else {
                System.out.println("Carta não encontrada no baralho.");
            }
        }
    }
}
