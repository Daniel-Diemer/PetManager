package br.edu.ifrs.petmanager.repository;

import br.edu.ifrs.petmanager.model.Cliente;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class ClienteRepository {

    public void salvar(Cliente cliente) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.persist(cliente);

            transacao.commit();

        } catch (Exception e) {

            if (transacao.isActive()) {
                transacao.rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    public List<Cliente> listarTodos() {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM Cliente c ORDER BY c.nome",
                    Cliente.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public Cliente buscarPorId(Long id) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Cliente.class, id);

        } finally {
            em.close();
        }
    }

    public void atualizar(Cliente cliente) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.merge(cliente);

            transacao.commit();

        } catch (Exception e) {

            if (transacao.isActive()) {
                transacao.rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    public void excluir(Long id) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            Cliente cliente = em.find(Cliente.class, id);

            if (cliente == null) {
                throw new IllegalArgumentException(
                        "Cliente não encontrado."
                );
            }

            Long quantidadePets = em.createQuery(
                    "SELECT COUNT(p) FROM Pet p "
                    + "WHERE p.cliente.id = :id",
                    Long.class
            ).setParameter("id", id).getSingleResult();

            if (quantidadePets > 0) {
                throw new IllegalStateException(
                        "O cliente possui pets cadastrados."
                );
            }

            em.remove(cliente);

            transacao.commit();

        } catch (Exception e) {

            if (transacao.isActive()) {
                transacao.rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }
}