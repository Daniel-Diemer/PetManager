package br.edu.ifrs.petmanager.repository;

import br.edu.ifrs.petmanager.model.Pet;
import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class PetRepository {

    public void salvar(Pet pet) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.persist(pet);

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

    public List<Pet> listarTodos() {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT p FROM Pet p ORDER BY p.nome",
                    Pet.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public Pet buscarPorId(Long id) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Pet.class, id);

        } finally {
            em.close();
        }
    }

    public List<Pet> buscarPorCliente(Long clienteId) {

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT p FROM Pet p "
                    + "WHERE p.cliente.id = :clienteId "
                    + "ORDER BY p.nome",
                    Pet.class
            ).setParameter("clienteId", clienteId)
             .getResultList();

        } finally {
            em.close();
        }
    }

    public void atualizar(Pet pet) {

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transacao = em.getTransaction();

        try {
            transacao.begin();

            em.merge(pet);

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

            Pet pet = em.find(Pet.class, id);

            if (pet == null) {
                throw new IllegalArgumentException(
                        "Pet não encontrado."
                );
            }

            Long quantidadeAgendamentos = em.createQuery(
                    "SELECT COUNT(a) FROM Agendamento a "
                    + "WHERE a.pet.id = :id",
                    Long.class
            ).setParameter("id", id).getSingleResult();

            if (quantidadeAgendamentos > 0) {
                throw new IllegalStateException(
                        "O pet possui agendamentos cadastrados."
                );
            }

            em.remove(pet);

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