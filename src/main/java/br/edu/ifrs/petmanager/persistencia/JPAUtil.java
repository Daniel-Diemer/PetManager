package br.edu.ifrs.petmanager.persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JPAUtil {

    private static EntityManagerFactory factory;

    private JPAUtil() {
    }

    public static synchronized EntityManager getEntityManager() {

        if (factory == null || !factory.isOpen()) {

            factory = Persistence.createEntityManagerFactory(
                    "PetManagerPU"
            );
        }

        return factory.createEntityManager();
    }

    public static synchronized void fechar() {

        if (factory != null && factory.isOpen()) {

            factory.close();
        }
    }
}