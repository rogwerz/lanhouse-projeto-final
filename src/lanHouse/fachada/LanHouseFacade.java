package lanHouse.fachada;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.LongSupplier;
import lanHouse.dao.ComputadorDAO;
import lanHouse.dao.SessaoDAO;
import lanHouse.dao.UsuarioDAO;
import lanHouse.dto.ComputadorDTO;
import lanHouse.dto.SessaoAbertaDTO;
import lanHouse.dto.SessaoDTO;
import lanHouse.dto.UsuarioDTO;
import lanHouse.excessoes.LanHouseException;
import lanHouse.modelo.Computador;
import lanHouse.modelo.Sessao;
import lanHouse.modelo.Usuario;

/**
 * PADRÃO ESTRUTURAL - Facade.
 * Única classe que a interface (menu) conhece. Esconde os DAOs, as entidades e as
 * regras de negócio atrás de métodos simples.
 * Também faz o papel de "serviço" do padrão DTO: recebe dados simples da tela,
 * trabalha com as entidades e devolve DTOs (sem senha) para a tela.
 * Os métodos públicos são synchronized porque o menu e o temporizador
 * acessam as mesmas listas ao mesmo tempo.
 */
public class LanHouseFacade {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final ComputadorDAO computadorDAO = new ComputadorDAO();
    private final SessaoDAO sessaoDAO = new SessaoDAO();

    // Computadores carregados do banco. Ficam na memória porque o estado OCUPADO não vai para o banco.
    private final List<Computador> listaComputadores = new ArrayList<>();
    // Sessões em andamento. Só vão para o banco (histórico) quando terminam.
    private final List<Sessao> sessoesAtivas = new ArrayList<>();

    private final LongSupplier relogio;

    // Senha do administrador: constante (final) e sem método para alterar ou consultar
    private static final String SENHA_ADMINISTRADOR = "AdmAltera007";

    /**
     * Conecta ao banco e carrega os computadores.
     * @throws LanHouseException se o banco não responder ou não houver computadores cadastrados.
     */
    public LanHouseFacade() throws LanHouseException {
        this(() -> System.nanoTime() / 1_000_000);
    }

    /** Permite informar outro relógio, para testar o tempo sem precisar esperar. */
    public LanHouseFacade(LongSupplier relogio) throws LanHouseException {
        this.relogio = relogio;
        listaComputadores.addAll(computadorDAO.listarTodos());
        if (listaComputadores.isEmpty()) {
            throw new LanHouseException("Erro: Nenhum computador cadastrado. Rode o script banco.sql.");
        }
    }

    // ===================== CLIENTES =====================

    public synchronized void cadastrarUsuario(String login, String senha) throws LanHouseException {
        if (usuarioDAO.buscarPorId(login).isPresent()) {
            throw new LanHouseException("Erro: O login '" + login + "' ja esta cadastrado.");
        }
        usuarioDAO.inserir(new Usuario(login, senha, 0));
    }

    public synchronized void recarregarMinutos(String login, int minutos) throws LanHouseException {
        Usuario u = buscarUsuario(login);
        u.adicionarMinutos(minutos); // A própria entidade valida o valor
        atualizarUsuario(u);
    }

    public synchronized void alterarSenha(String login, String senhaAtual, String novaSenha) throws LanHouseException {
        Usuario u = buscarUsuario(login);
        u.alterarSenha(senhaAtual, novaSenha);
        atualizarUsuario(u);
    }

    public synchronized void deletarUsuario(String login, String senha) throws LanHouseException {
        Usuario u = buscarUsuario(login);
        if (!u.senhaConfere(senha)) {
            throw new LanHouseException("Erro: Senha incorreta.");
        }
        // Regra de negócio: impede deletar se estiver usando um PC
        if (possuiSessaoAtiva(u)) {
            throw new LanHouseException("Erro: Nao e possivel deletar um usuario com sessao ativa!");
        }
        usuarioDAO.deletar(u.getLogin()); // O histórico é apagado junto (ON DELETE CASCADE)
    }

    /** @return Clientes em ordem alfabética, como DTOs (sem senha). */
    public synchronized List<UsuarioDTO> listarUsuarios() throws LanHouseException {
        return usuarioDAO.listarTodos().stream()
                .map(u -> new UsuarioDTO(u.getLogin(), u.getSaldoMinutos()))
                .sorted(Comparator.comparing(UsuarioDTO::login, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Histórico de sessões do cliente (exige a senha dele).
     * @return Sessões encerradas, da mais antiga para a mais recente.
     */
    public synchronized List<SessaoDTO> consultarHistorico(String login, String senha) throws LanHouseException {
        Usuario u = buscarUsuario(login);
        if (!u.senhaConfere(senha)) {
            throw new LanHouseException("Erro: Senha incorreta.");
        }
        return sessaoDAO.listarPorLogin(u.getLogin());
    }

    // ===================== SESSÕES =====================

    public synchronized SessaoAbertaDTO iniciarSessao(String login, String senha, int numPc) throws LanHouseException {
        Usuario u = buscarUsuario(login);
        if (!u.senhaConfere(senha)) throw new LanHouseException("Erro: Senha incorreta.");
        // Sem esta regra, o mesmo saldo poderia ser usado em vários PCs ao mesmo tempo
        if (possuiSessaoAtiva(u)) {
            throw new LanHouseException("Erro: Este cliente ja possui uma sessao ativa.");
        }

        // Saldo e disponibilidade da máquina são validados pelas entidades
        Sessao sessao = new Sessao(u, buscarComputador(numPc), relogio);
        sessoesAtivas.add(sessao);
        return new SessaoAbertaDTO(numPc, sessao.getComputador().getTipo(),
                u.getSaldoMinutos(), sessao.getTempoMaximo());
    }

    public synchronized SessaoDTO encerrarSessaoComputador(int numPc) throws LanHouseException {
        Sessao alvo = sessoesAtivas.stream()
                .filter(s -> s.getComputador().getNumero() == numPc)
                .findFirst()
                .orElseThrow(() -> new LanHouseException("Erro: Nao ha sessao ativa rodando no PC " + numPc));
        finalizar(alvo);
        return paraDTO(alvo);
    }

    /**
     * Encerra todas as sessões cujo tempo contratado terminou (chamado pelo temporizador).
     * @return As sessões encerradas, para a interface avisar o atendente.
     */
    public synchronized List<SessaoDTO> encerrarSessoesExpiradas() throws LanHouseException {
        // toList() cria uma lista nova: finalizar() pode remover itens de sessoesAtivas sem problema
        List<Sessao> expiradas = sessoesAtivas.stream()
                .filter(Sessao::isTempoEsgotado)
                .toList();
        return finalizarTodas(expiradas);
    }

    /**
     * Usado ao sair do sistema: encerra e cobra todas as sessões em andamento.
     * @return As sessões encerradas.
     */
    public synchronized List<SessaoDTO> encerrarTodasSessoes() throws LanHouseException {
        return finalizarTodas(new ArrayList<>(sessoesAtivas));
    }

    // ===================== COMPUTADORES =====================

    /** @return Status das estações como DTOs. */
    public synchronized List<ComputadorDTO> listarComputadores() {
        return listaComputadores.stream()
                .map(pc -> new ComputadorDTO(pc.getNumero(), pc.getTipo(), pc.getStatus().name(),
                        List.of(pc.getEspecificacoesHardware())))
                .toList();
    }

    /** @throws LanHouseException se a senha do administrador estiver errada. */
    public void autenticarAdministrador(String senha) throws LanHouseException {
        if (!SENHA_ADMINISTRADOR.equals(senha)) {
            throw new LanHouseException("Erro: Senha de administrador incorreta.");
        }
    }

    public synchronized void colocarEmManutencao(int numPc, String senhaAdmin) throws LanHouseException {
        autenticarAdministrador(senhaAdmin);
        Computador pc = buscarComputador(numPc);
        pc.iniciarManutencao();
        computadorDAO.atualizar(pc);
    }

    public synchronized void retirarDeManutencao(int numPc, String senhaAdmin) throws LanHouseException {
        autenticarAdministrador(senhaAdmin);
        Computador pc = buscarComputador(numPc);
        pc.finalizarManutencao();
        computadorDAO.atualizar(pc);
    }

    // ===================== MÉTODOS AUXILIARES =====================

    /**
     * Se o cliente está jogando, devolve o MESMO objeto da sessão ativa; senão busca no banco.
     * Assim uma recarga feita durante a sessão aumenta o tempo dela e não se perde
     * quando a sessão terminar e o saldo for gravado.
     */
    private Usuario buscarUsuario(String login) throws LanHouseException {
        Optional<Usuario> emSessao = sessoesAtivas.stream()
                .map(Sessao::getUsuario)
                .filter(u -> u.getLogin().equalsIgnoreCase(login))
                .findFirst();
        if (emSessao.isPresent()) {
            return emSessao.get();
        }
        return usuarioDAO.buscarPorId(login)
                .orElseThrow(() -> new LanHouseException("Erro: Cliente nao foi localizado."));
    }

    private Computador buscarComputador(int numPc) throws LanHouseException {
        return listaComputadores.stream()
                .filter(pc -> pc.getNumero() == numPc)
                .findFirst()
                .orElseThrow(() -> new LanHouseException("Erro: Computador nao existe."));
    }

    private boolean possuiSessaoAtiva(Usuario usuario) {
        // equals do Usuario: compara o login sem diferenciar maiúsculas
        return sessoesAtivas.stream().anyMatch(s -> s.getUsuario().equals(usuario));
    }

    private List<SessaoDTO> finalizarTodas(List<Sessao> sessoes) throws LanHouseException {
        // for comum: finalizar() lança exceção verificada, que não pode sair de dentro de um lambda
        for (Sessao s : sessoes) {
            finalizar(s);
        }
        return sessoes.stream().map(this::paraDTO).toList();
    }

    // Caminho único para o encerramento manual, o automático e o da saída do sistema
    private void finalizar(Sessao sessao) throws LanHouseException {
        sessao.encerrarSessao();
        sessoesAtivas.remove(sessao);
        atualizarUsuario(sessao.getUsuario()); // Grava no banco o saldo após o consumo
        sessaoDAO.inserir(sessao);             // Grava a sessão no histórico
    }

    private void atualizarUsuario(Usuario usuario) throws LanHouseException {
        if (!usuarioDAO.atualizar(usuario)) {
            throw new LanHouseException("Erro: Cliente nao foi localizado.");
        }
    }

    // Conversão Entidade -> DTO
    private SessaoDTO paraDTO(Sessao s) {
        return new SessaoDTO(s.getUsuario().getLogin(), s.getComputador().getNumero(),
                s.getComputador().getTipo(), s.getDataHoraInicio(), s.getDataHoraFim(),
                s.getMinutosConsumidos());
    }
}
