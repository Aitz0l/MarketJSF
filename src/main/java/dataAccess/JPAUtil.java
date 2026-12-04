package dataAccess;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * EntityManagerFactory bakarra sortzen du (kostu handia du) eta EntityManager
 * berriak ematen ditu. "market" izena persistence.xml fitxategiko
 * persistence-unit-aren izena da.
 */
public class JPAUtil {

	private static final EntityManagerFactory entityManagerFactory = buildEntityManagerFactory();

	private static EntityManagerFactory buildEntityManagerFactory() {
		try {
			return Persistence.createEntityManagerFactory("market");
		} catch (Throwable ex) {
			System.err.println("EntityManagerFactory creation failed. " + ex);
			throw new ExceptionInInitializerError(ex);
		}
	}

	public static EntityManager getEntityManager() {
		return entityManagerFactory.createEntityManager();
	}
}
