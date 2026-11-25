package br.edu.ifrs.petmanager.persistencia;

import br.edu.ifrs.petmanager.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;

public class TesteConexao {

    public static void main(String[] args) {

        try {
            EntityManager em = JPAUtil.getEntityManager();

            try {
                Object resultado = em.createNativeQuery("SELECT 1")
                        .getSingleResult();

                System.out.println("Conexao realizada com sucesso!");

            } finally {
                em.close();
            }

        } catch (Exception | ExceptionInInitializerError e) {

            System.out.println("Erro ao conectar ao banco de dados.");
            e.printStackTrace();

        } finally {
            // A fábrica será encerrada ao finalizar este teste.
        }
    }
}