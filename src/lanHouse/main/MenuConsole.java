package lanHouse.main;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import lanHouse.comando.Comando;
import lanHouse.dto.ComputadorDTO;
import lanHouse.dto.SessaoAbertaDTO;
import lanHouse.dto.SessaoDTO;
import lanHouse.dto.UsuarioDTO;
import lanHouse.excessoes.LanHouseException;
import lanHouse.fachada.LanHouseFacade;

/**
 * Interface de console. Usa o padrão Command: cada opção do menu é um Comando,
 * guardado num Map com o número da opção (chave Integer: wrapper class).
 * Só conhece a fachada e os DTOs, nunca as entidades nem os DAOs.
 */
public class MenuConsole {
    private final LanHouseFacade fachada;
    private final Scanner scanner;
    // LinkedHashMap mantém a ordem em que as opções foram cadastradas
    private final Map<Integer, OpcaoMenu> opcoes = new LinkedHashMap<>();
    private boolean executando = true;

    /**
     * Classe aninhada estática (record): junta o texto da opção com o comando que ela executa.
     */
    private record OpcaoMenu(String descricao, Comando comando) { }

    public MenuConsole(LanHouseFacade fachada, Scanner scanner) {
        this.fachada = fachada;
        this.scanner = scanner;

        // Os comandos são criados de três formas: referência a método, classe interna e lambda
        opcoes.put(1, new OpcaoMenu("Cadastrar Cliente", this::cadastrarCliente));
        opcoes.put(2, new OpcaoMenu("Recarregar Credito (Minutos)", this::recarregar));
        opcoes.put(3, new OpcaoMenu("Status das Estacoes e Clientes", this::mostrarStatus));
        opcoes.put(4, new OpcaoMenu("Iniciar Sessao (Login no PC)", this::iniciarSessao));
        opcoes.put(5, new OpcaoMenu("Finalizar Sessao (Liberar PC)", this::finalizarSessao));
        opcoes.put(6, new OpcaoMenu("Deletar Cliente", this::deletarCliente));
        opcoes.put(7, new OpcaoMenu("Manutencao de PC", new ComandoManutencao()));
        opcoes.put(8, new OpcaoMenu("Alterar Senha", this::alterarSenha));
        opcoes.put(9, new OpcaoMenu("Historico de Sessoes", this::mostrarHistorico));
        opcoes.put(0, new OpcaoMenu("Sair", () -> sair()));
    }

    /** Laço principal: mostra o menu, lê a opção e executa o comando correspondente. */
    public void iniciar() {
        System.out.println("====== GERENCIADOR DE LAN HOUSE ======");
        while (executando) {
            try {
                System.out.println();
                // Lambda com dois parâmetros (BiConsumer): número e opção
                opcoes.forEach((numero, opcao) -> System.out.println(numero + " - " + opcao.descricao()));
                int escolha = lerInteiro("Escolha uma opcao: ");

                OpcaoMenu opcao = opcoes.get(escolha); // Autoboxing: int -> Integer
                if (opcao == null) {
                    System.out.println("Aviso: Opcao invalida.");
                } else {
                    opcao.comando().executar();
                }
            } catch (NumberFormatException e) {
                System.out.println("Erro: A entrada de dados para menus, minutos e numeros de PC deve ser numerica.");
            } catch (LanHouseException e) {
                System.out.println(e.getMessage()); // Mensagem controlada da regra de negócio ou do banco
            } catch (NoSuchElementException e) {
                // A entrada do console acabou (Ctrl+D / Ctrl+Z): encerra as sessões e sai
                System.out.println("\nEntrada encerrada.");
                try {
                    sair();
                } catch (LanHouseException erro) {
                    System.out.println(erro.getMessage());
                    executando = false;
                }
            } catch (Exception e) {
                System.out.println("Erro inesperado: " + e.getMessage());
            }
        }
    }

    // ===================== COMANDOS DO MENU =====================

    private void cadastrarCliente() throws LanHouseException {
        String login = lerTexto("Login: ");
        String senha = lerTexto("Senha: ");
        fachada.cadastrarUsuario(login, senha);
        System.out.println("Cliente cadastrado com sucesso!");
    }

    private void recarregar() throws LanHouseException {
        String login = lerTexto("Login do cliente: ");
        int minutos = lerInteiro("Quantidade de minutos: ");
        fachada.recarregarMinutos(login, minutos);
        System.out.println("Creditos adicionados.");
    }

    private void mostrarStatus() throws LanHouseException {
        System.out.println("\n--- ESTACOES ---");
        List<ComputadorDTO> computadores = fachada.listarComputadores();
        computadores.forEach(System.out::println); // Referência a método

        System.out.println("\n--- CLIENTES ---");
        List<UsuarioDTO> clientes = fachada.listarUsuarios();
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
        }
        clientes.forEach(System.out::println);
    }

    private void iniciarSessao() throws LanHouseException {
        String login = lerTexto("Login do Usuario: ");
        String senha = lerTexto("Senha: ");
        int numeroPc = lerInteiro("Numero do Computador: ");
        SessaoAbertaDTO aberta = fachada.iniciarSessao(login, senha, numeroPc);
        System.out.println("Sessao aberta! O computador esta ocupado.");
        // Mostra saldo e tempo separados: no PC gamer eles são diferentes
        System.out.println("PC " + aberta.tipoPc()
                + " | Saldo: " + aberta.saldoMinutos()
                + " min | Tempo de uso neste PC: " + aberta.tempoMaximoMinutos() + " min.");
        if (aberta.tempoMaximoMinutos() < aberta.saldoMinutos()) {
            System.out.println("Aviso: o PC GAMER consome 1,5 minuto de saldo por minuto de uso.");
        }
    }

    private void finalizarSessao() throws LanHouseException {
        int numeroPc = lerInteiro("Numero do PC a ser liberado: ");
        SessaoDTO encerrada = fachada.encerrarSessaoComputador(numeroPc);
        System.out.println("Sessao encerrada e computador liberado!");
        System.out.println(encerrada);
    }

    private void deletarCliente() throws LanHouseException {
        String login = lerTexto("Digite o Login do cliente a ser deletado: ");
        String senha = lerTexto("Senha do cliente: ");
        fachada.deletarUsuario(login, senha);
        System.out.println("Cliente removido com sucesso! (o historico dele tambem foi apagado)");
    }

    private void alterarSenha() throws LanHouseException {
        String login = lerTexto("Login: ");
        String senhaAtual = lerTexto("Senha atual: ");
        String novaSenha = lerTexto("Nova senha: ");
        fachada.alterarSenha(login, senhaAtual, novaSenha);
        System.out.println("Senha alterada com sucesso!");
    }

    private void mostrarHistorico() throws LanHouseException {
        String login = lerTexto("Login do cliente: ");
        String senha = lerTexto("Senha do cliente: ");
        List<SessaoDTO> historico = fachada.consultarHistorico(login, senha);

        System.out.println("\n--- HISTORICO DE " + login.toUpperCase() + " ---");
        if (historico.isEmpty()) {
            System.out.println("Nenhuma sessao registrada.");
            return;
        }
        historico.forEach(System.out::println);

        // Streams: resumo calculado a partir da lista de DTOs
        int totalDebitado = historico.stream().mapToInt(SessaoDTO::minutosDebitados).sum();
        long sessoesGamer = historico.stream().filter(s -> "GAMER".equals(s.tipoPc())).count();
        System.out.println("Sessoes: " + historico.size()
                + " (" + sessoesGamer + " em PC gamer) | Total debitado: " + totalDebitado + " min");
    }

    private void sair() throws LanHouseException {
        executando = false; // Sai do laço mesmo que o banco falhe abaixo
        List<SessaoDTO> encerradas = fachada.encerrarTodasSessoes();
        if (!encerradas.isEmpty()) {
            System.out.println("Sessoes em andamento foram encerradas e cobradas:");
            encerradas.forEach(System.out::println);
        }
        System.out.println("Desligando o sistema da Lan House...");
    }

    /**
     * Classe interna (membro): acessa diretamente o scanner e a fachada do MenuConsole.
     * É o comando da opção 7, que tem mais passos que os outros.
     */
    private class ComandoManutencao implements Comando {
        @Override
        public void executar() throws LanHouseException {
            String senhaAdmin = lerTexto("Senha Administrador: ");
            fachada.autenticarAdministrador(senhaAdmin); // Barra antes de continuar
            int numeroPc = lerInteiro("Numero do Computador: ");
            int acao = lerInteiro("1 - Colocar em manutencao | 2 - Retirar da manutencao: ");
            if (acao == 1) {
                fachada.colocarEmManutencao(numeroPc, senhaAdmin);
                System.out.println("Computador em manutencao.");
            } else if (acao == 2) {
                fachada.retirarDeManutencao(numeroPc, senhaAdmin);
                System.out.println("Computador liberado da manutencao.");
            } else {
                System.out.println("Aviso: Opcao invalida.");
            }
        }
    }

    // ===================== LEITURA DO TECLADO =====================

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    /** Converte o texto digitado com a wrapper class Integer (lança NumberFormatException). */
    private int lerInteiro(String mensagem) {
        return Integer.parseInt(lerTexto(mensagem).trim());
    }
}
