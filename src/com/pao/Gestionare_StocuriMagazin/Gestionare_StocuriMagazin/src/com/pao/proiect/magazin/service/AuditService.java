package com.pao.proiect.magazin.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.locks.ReentrantLock;

// singleton thread-safe care logheaza actiunile in audit.csv
public class AuditService {
    private static AuditService instance;
    private static final String FISIER = "audit.csv";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private final ReentrantLock lock = new ReentrantLock();

    private AuditService() {}

    public static AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    // scrie o actiune in fisierul audit.csv, thread-safe
    public void logAction(String numeActiune) {
        lock.lock();
        try (PrintWriter pw = new PrintWriter(new FileWriter(FISIER, true))) {
            pw.println(numeActiune + "," + LocalDateTime.now().format(FORMAT));
        } catch (IOException e) {
            System.out.println("eroare la scriere in audit.csv: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
}
