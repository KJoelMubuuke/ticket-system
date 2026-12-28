package com.joel.tickets.infrastructure;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/** Connects using DB_URL, DB_USER and DB_PASSWORD, so no credentials are committed. */
public final class Database {

    private Database() {
    }

    public static SessionFactory connect() {
        Configuration configuration = new Configuration().configure();
        override(configuration, "hibernate.connection.url", "DB_URL");
        override(configuration, "hibernate.connection.username", "DB_USER");
        override(configuration, "hibernate.connection.password", "DB_PASSWORD");
        return configuration.buildSessionFactory();
    }

    private static void override(Configuration configuration, String property, String variable) {
        String value = System.getenv(variable);
        if (value != null && !value.isBlank()) {
            configuration.setProperty(property, value);
        }
    }
}
