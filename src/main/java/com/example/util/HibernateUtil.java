package com.example.util;


import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {

    private static final Logger log = LoggerFactory.getLogger(HibernateUtil.class);

    public static final String JDBC_URL      = "jdbc:h2:mem:spacetravel;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";
    public static final String JDBC_USER     = "sa";
    public static final String JDBC_PASSWORD = "";

    private static final EntityManagerFactory FACTORY;

    static {
        log.info("Running Flyway migrations …");
        Flyway flyway = Flyway.configure()
                .dataSource(JDBC_URL, JDBC_USER, JDBC_PASSWORD)
                .locations("classpath:db/migration")
                .load();
        flyway.migrate();
        log.info("Flyway migrations complete.");

        log.info("Initialising Hibernate EntityManagerFactory …");
        FACTORY = Persistence.createEntityManagerFactory("spacetravel");
        log.info("Hibernate ready.");
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return FACTORY;
    }

    public static void close() {
        if (FACTORY != null && FACTORY.isOpen()) {
            FACTORY.close();
        }
    }
}