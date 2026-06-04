package com.pao.proiect.magazin.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// singleton care gestioneaza conexiunea la baza de date
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        try {
            Properties props = new Properties();
            InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties");

            // incearca mai multe locatii daca nu e in classpath
            if (is == null) {
                String[] paths = {
                    "resources/db.properties",
                    "Gestionare_StocuriMagazin/resources/db.properties",
                    "../resources/db.properties"
                };
                for (String path : paths) {
                    File f = new File(path);
                    if (f.exists()) {
                        is = new FileInputStream(f);
                        break;
                    }
                }
            }

            if (is == null) {
                throw new IOException("nu s-a gasit db.properties");
            }

            props.load(is);
            is.close();

            // incarca explicit driverul sqlite
            Class.forName("org.sqlite.JDBC");

            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String password = props.getProperty("db.password");

            if (user != null && !user.isEmpty()) {
                connection = DriverManager.getConnection(url, user, password);
            } else {
                connection = DriverManager.getConnection(url);
            }
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new RuntimeException("eroare la conectarea la baza de date: " + e.getMessage(), e);
        }
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
