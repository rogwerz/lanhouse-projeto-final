package lanHouse.dao;

import java.util.Collection;
import java.util.Optional;
import lanHouse.excessoes.LanHouseException;

/**
 * Interface genérica do padrão DAO (Data Access Object).
 * Define o contrato de persistência do sistema.
 * @param <T> Tipo da entidade (ex.: Usuario, Computador).
 * @param <K> Tipo da chave primária. Generics só aceitam objetos, por isso a chave
 *            é uma classe: String ou a wrapper class Integer (não pode ser int).
 */
public interface GenericDAO<T, K> {

    void inserir(T objeto) throws LanHouseException;

    /**
     * Busca pela chave primária.
     * @return Optional com a entidade, ou Optional vazio se não existir (em vez de null).
     */
    Optional<T> buscarPorId(K id) throws LanHouseException;

    Collection<T> listarTodos() throws LanHouseException;

    /**
     * Atualiza um registro já existente, localizado pela chave da entidade.
     * @return true se atualizou; false se o objeto for nulo ou não estiver cadastrado.
     */
    boolean atualizar(T objeto) throws LanHouseException;

    boolean deletar(K id) throws LanHouseException;
}
