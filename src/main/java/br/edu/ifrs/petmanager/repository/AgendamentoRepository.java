package br.edu.ifrs.petmanager.repository;

import br.edu.ifrs.petmanager.model.Agendamento;
import br.edu.ifrs.petmanager.model.StatusAgendamento;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.List;

public class AgendamentoRepository {

    public void salvar(Agendamento agendamento) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.persist(agendamento);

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

    public List<Agendamento> listarTodos() {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT a FROM Agendamento a "
                    + "ORDER BY a.dataHora",
                    Agendamento.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public Agendamento buscarPorId(Long id) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Agendamento.class, id);

        } finally {
            em.close();
        }
    }

    public List<Agendamento> buscarPorData(LocalDate data) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT a FROM Agendamento a "
                    + "WHERE a.dataHora >= :inicio "
                    + "AND a.dataHora < :fim "
                    + "ORDER BY a.dataHora",
                    Agendamento.class
            ).setParameter("inicio", data.atStartOfDay())
             .setParameter("fim", data.plusDays(1).atStartOfDay())
             .getResultList();

        } finally {
            em.close();
        }
    }

    public List<Agendamento> buscarPorStatus(
            StatusAgendamento status) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT a FROM Agendamento a "
                    + "WHERE a.status = :status "
                    + "ORDER BY a.dataHora",
                    Agendamento.class
            ).setParameter("status", status)
             .getResultList();

        } finally {
            em.close();
        }
    }

    public void atualizar(Agendamento agendamento) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.merge(agendamento);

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

            Agendamento agendamento =
                    em.find(Agendamento.class, id);

            if (agendamento == null) {
                throw new IllegalArgumentException(
                        "Agendamento nao encontrado."
                );
            }

            em.remove(agendamento);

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