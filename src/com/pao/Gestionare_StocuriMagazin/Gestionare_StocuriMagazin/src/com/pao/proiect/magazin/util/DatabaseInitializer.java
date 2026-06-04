package com.pao.proiect.magazin.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// ruleaza schema.sql la pornirea aplicatiei
public class DatabaseInitializer {

    public static void initSchema() {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader br = null;

            InputStream is = DatabaseInitializer.class.getClassLoader().getResourceAsStream("schema.sql");
            if (is != null) {
                br = new BufferedReader(new InputStreamReader(is));
            } else {
                // incearca mai multe locatii
                String[] paths = {
                    "resources/schema.sql",
                    "Gestionare_StocuriMagazin/resources/schema.sql",
                    "../resources/schema.sql"
                };
                for (String path : paths) {
                    File f = new File(path);
                    if (f.exists()) {
                        br = new BufferedReader(new FileReader(f));
                        break;
                    }
                }
            }

            if (br == null) {
                throw new IOException("nu s-a gasit schema.sql");
            }

            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            br.close();

            // executa fiecare statement separat
            String[] statements = sb.toString().split(";");
            try (Statement stmt = conn.createStatement()) {
                for (String s : statements) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("eroare la initializarea schemei: " + e.getMessage(), e);
        }
    }
}
