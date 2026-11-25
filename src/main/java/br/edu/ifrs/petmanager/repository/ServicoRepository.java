package br.edu.ifrs.petmanager.repository;

import br.edu.ifrs.petmanager.model.Servico;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class ServicoRepository {

    public void salvar(Servico servico) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.persist(servico);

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

    public List<Servico> listarTodos() {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT s FROM Servico s ORDER BY s.nome",
                    Servico.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public Servico buscarPorId(Long id) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Servico.class, id);

        } finally {
            em.close();
        }
    }

    public void atualizar(Servico servico) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.merge(servico);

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

            Servico servico = em.find(Servico.class, id);

            if (servico == null) {
                throw new IllegalArgumentException(
                        "Servico nao encontrado."
                );
            }

            Long quantidadeAgendamentos = em.createQuery(
                    "SELECT COUNT(a) FROM Agendamento a "
                    + "WHERE a.servico.id = :id",
                    Long.class
            ).setParameter("id", id).getSingleResult();

            if (quantidadeAgendamentos > 0) {
                throw new IllegalStateException(
                        "O servico possui agendamentos cadastrados."
                );
            }

            em.remove(servico);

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