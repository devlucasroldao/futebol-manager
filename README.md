# Futebol Manager

Projeto semestral de Algoritmos e Estruturas de Dados (ADS - ULBRA Torres).
Jogo de tabuleiro de console, em Java, inspirado no futebol.

Equipe: Lucas Roldão Cardoso (1 integrante, sem as casas Leilão e Série B).

## Requisitos

- Java 17 ou superior (JDK)
- Nenhuma biblioteca externa

## Como compilar e executar

Entre na pasta do projeto (onde está a pasta `src`).

**Windows (PowerShell):**

```
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out app.Main
```

Se os acentos aparecerem errados no terminal do Windows, rode antes `chcp 65001`.

**Linux / macOS:**

```
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out app.Main
```

**IntelliJ / Eclipse / VS Code:** abrir a pasta do projeto, marcar `src` como pasta de código-fonte
e executar a classe `app.Main`.

## Organização dos pacotes

| Pacote        | Conteúdo |
|---------------|----------|
| `app`         | `Main` (ponto de entrada) |
| `estruturas`  | `Tabuleiro` (lista duplamente ligada circular), `Pilha`, `Fila`, todas feitas à mão |
| `modelo`      | `Clube`, `Jogador`, `Casa`, `Carta`, `EntradaHistorico`, `Configuracao` e enums |
| `jogo`        | `Jogo` (regras e turnos), `Baralho`, `Relatorio`, `Ordenacao` (insertion sort) |
| `ui`          | `Menu` (menus do console) e `Console` (leitura com validação) |
| `util`        | `Dinheiro` (arredondamento e formato R$) |

## Uso rápido

1. Menu principal, opção **4**: carrega 14 clubes do Brasileirão e os jogadores de teste.
2. Opção **5**: inicia a partida (o tabuleiro criado é mostrado na tela).
3. No menu da partida:
   - **1** joga o próximo turno;
   - **2** mostra o histórico, **3** o estado do jogo e **4** o tabuleiro com donos;
   - **5** abre o modo de teste (informar os dados do próximo turno ou escolher a carta do topo);
   - **6** liga ou desliga as decisões automáticas;
   - **7** joga sozinho até o fim (modo automático);
   - **8** encerra e mostra o relatório final.

Configurações (opção 3 do menu principal): saldo inicial (padrão R$ 1.000.000,00),
patrocínio (R$ 100.000,00), máximo de rodadas (60), capacidade do histórico (10) e semente do
gerador aleatório (2026). Com a mesma semente e as mesmas entradas, a partida se repete igual.
