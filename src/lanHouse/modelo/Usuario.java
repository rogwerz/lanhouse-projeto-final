/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author a
 */
package lanHouse.modelo;

import java.util.Locale;
import java.util.Objects;
import lanHouse.excessoes.LanHouseException;

/**
 * Classe concreta que representa o Usuário/Cliente da Lan House.
 * Demonstra Encapsulamento de código e Sobrescrita de HashCode/Equals.
 */
public class Usuario {
    // Encapsulamento: atributos privados
    private String login;
    private String senha;
    private int saldoMinutos;

    /**
     * Construtor completo da classe Usuario.
     * @param login Identificador único do cliente.
     * @param senha Senha de acesso.
     * @param saldoMinutos Saldo inicial de créditos.
     * @throws LanHouseException se o login ou a senha forem vazios, ou se o saldo for negativo.
     */
    public Usuario(String login, String senha, int saldoMinutos) throws LanHouseException {
        if (login == null || login.trim().isEmpty()) {
            throw new LanHouseException("Erro: O login nao pode ser vazio.");
        }
        validarSenha(senha);
        if (saldoMinutos < 0) {
            throw new LanHouseException("Erro: O saldo inicial nao pode ser negativo.");
        }
        this.login = login;
        this.senha = senha;
        this.saldoMinutos = saldoMinutos;
    }

    // Métodos Getters e Setters para o Encapsulamento
    public String getLogin() { return login; }
    public int getSaldoMinutos() { return saldoMinutos; }

    /**
     * Usado SOMENTE pelo UsuarioDAO para gravar a senha no banco.
     * A senha nunca chega à tela: a fachada entrega à interface apenas o UsuarioDTO, que não tem senha.
     */
    public String getSenha() { return senha; }

    /** @return true se a senha informada for igual à cadastrada (diferencia maiúsculas). */
    public boolean senhaConfere(String senhaInformada) {
        return senha.equals(senhaInformada);
    }

    /**
     * Troca a senha, exigindo a senha atual.
     * @throws LanHouseException se a senha atual estiver errada ou a nova for vazia.
     */
    public void alterarSenha(String senhaAtual, String novaSenha) throws LanHouseException {
        if (!senhaConfere(senhaAtual)) {
            throw new LanHouseException("Erro: Senha incorreta.");
        }
        validarSenha(novaSenha);
        this.senha = novaSenha;
    }

    // Regra usada tanto no cadastro quanto na troca de senha
    private static void validarSenha(String senha) throws LanHouseException {
        if (senha == null || senha.trim().isEmpty()) {
            throw new LanHouseException("Erro: A senha nao pode ser vazia.");
        }
    }

    /**
     * Adiciona créditos ao saldo.
     * @param minutos Quantidade maior que zero.
     * @throws LanHouseException se o valor for inválido ou ultrapassar o limite de um int.
     */
    public void adicionarMinutos(int minutos) throws LanHouseException {
        if (minutos <= 0) {
            throw new LanHouseException("Erro: Insira um valor maior que zero.");
        }
        // Impede que a soma "estoure" o int e deixe o saldo negativo
        if (minutos > Integer.MAX_VALUE - this.saldoMinutos) {
            throw new LanHouseException("Erro: A recarga ultrapassa o saldo maximo permitido.");
        }
        this.saldoMinutos += minutos;
    }

    /**
     * Debita minutos do saldo. Zero é aceito (sessão sem tempo de uso).
     * @param minutos Quantidade entre zero e o saldo disponível.
     * @throws LanHouseException se o valor for negativo ou maior que o saldo.
     */
    public void deduzirMinutos(int minutos) throws LanHouseException {
        if (minutos < 0) {
            throw new LanHouseException("Erro: Nao e possivel debitar um valor negativo.");
        }
        if (minutos > this.saldoMinutos) {
            throw new LanHouseException("Erro: Saldo insuficiente.");
        }
        this.saldoMinutos -= minutos;
    }

    /**
     * Sobrescrita do método HashCode baseando-se no login único do usuário.
     * Obrigatório para o funcionamento correto dentro da estrutura Set/HashSet.
     * @return Valor inteiro do hash do objeto.
     */
    @Override
    public int hashCode() {
        int hash = 5;
        // Mesma regra do equals: maiúsculas e minúsculas não diferenciam logins
        hash = 89 * hash + Objects.hashCode(this.login.toUpperCase(Locale.ROOT).toLowerCase(Locale.ROOT));
        return hash;
    }

    /**
     * Sobrescrita do método Equals para comparar se dois usuários são iguais pelo login,
     * sem diferenciar maiúsculas de minúsculas (mesma regra da busca no UsuarioDAO).
     * @param obj Objeto a ser comparado.
     * @return true se os logins forem iguais, false caso contrário.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Usuario other = (Usuario) obj;
        return this.login.equalsIgnoreCase(other.login);
    }

    /**
     * Representação textual do usuário. A senha não é exibida.
     */
    @Override
    public String toString() {
        return String.format("Usuario [login=%s, saldo=%d min]", login, saldoMinutos);
    }
}