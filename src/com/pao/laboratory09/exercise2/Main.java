package com.pao.laboratory09.exercise2;

import com.pao.laboratory09.exercise1.TipTranzactie;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

public class Main {
    private static final String OUTPUT_FILE = "output/lab09_ex2.bin";
    private static final int RECORD_SIZE = 32;

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        int n = Integer.parseInt(scanner.nextLine().trim());

        int[] ids = new int[n];
        double[] sume = new double[n];
        String[] date = new String[n];
        TipTranzactie[] tipuri = new TipTranzactie[n];

        for (int i = 0; i < n; i++) {
            String[] parts = scanner.nextLine().trim().split("\\s+");
            ids[i] = Integer.parseInt(parts[0]);
            sume[i] = Double.parseDouble(parts[1]);
            date[i] = parts[2];
            tipuri[i] = TipTranzactie.valueOf(parts[3]);
        }

        // scriere binara cu DataOutputStream
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(OUTPUT_FILE))) {
            for (int i = 0; i < n; i++) {
                // id - 4 bytes little-endian
                dos.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(ids[i]).array());
                // suma - 8 bytes little-endian
                dos.write(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putDouble(sume[i]).array());
                // data - 10 bytes ASCII padded cu spatii
                byte[] dataBytes = new byte[10];
                Arrays.fill(dataBytes, (byte) ' ');
                byte[] src = date[i].getBytes();
                System.arraycopy(src, 0, dataBytes, 0, Math.min(src.length, 10));
                dos.write(dataBytes);
                // tip - 1 byte (0=CREDIT, 1=DEBIT)
                dos.write(tipuri[i] == TipTranzactie.CREDIT ? 0 : 1);
                // status - 1 byte (0=PENDING)
                dos.write(0);
                // padding - 8 bytes zerouri
                dos.write(new byte[8]);
            }
        }

        // procesare comenzi cu RandomAccessFile
        try (RandomAccessFile raf = new RandomAccessFile(OUTPUT_FILE, "rw")) {
            while (scanner.hasNextLine()) {
                String linie = scanner.nextLine().trim();
                if (linie.isEmpty()) continue;

                if (linie.startsWith("READ ")) {
                    int idx = Integer.parseInt(linie.split(" ")[1]);
                    System.out.println(readRecord(raf, idx));
                } else if (linie.startsWith("UPDATE ")) {
                    String[] parts = linie.split(" ");
                    int idx = Integer.parseInt(parts[1]);
                    String statusStr = parts[2];
                    int statusByte;
                    if (statusStr.equals("PENDING")) statusByte = 0;
                    else if (statusStr.equals("PROCESSED")) statusByte = 1;
                    else statusByte = 2; // REJECTED
                    raf.seek((long) idx * RECORD_SIZE + 23);
                    raf.write(statusByte);
                    System.out.println("Updated [" + idx + "]: " + statusStr);
                } else if (linie.equals("PRINT_ALL")) {
                    int total = (int) (raf.length() / RECORD_SIZE);
                    for (int i = 0; i < total; i++) {
                        System.out.println(readRecord(raf, i));
                    }
                }
            }
        }
        scanner.close();
    }

    private static String readRecord(RandomAccessFile raf, int idx) throws IOException {
        raf.seek((long) idx * RECORD_SIZE);
        byte[] record = new byte[RECORD_SIZE];
        raf.readFully(record);
        ByteBuffer buf = ByteBuffer.wrap(record).order(ByteOrder.LITTLE_ENDIAN);

        int id = buf.getInt();
        double suma = buf.getDouble();
        byte[] dataBytes = new byte[10];
        buf.get(dataBytes);
        String data = new String(dataBytes).trim();
        int tipByte = buf.get() & 0xFF;
        String tip = tipByte == 0 ? "CREDIT" : "DEBIT";
        int statusByte = buf.get() & 0xFF;
        String status;
        if (statusByte == 0) status = "PENDING";
        else if (statusByte == 1) status = "PROCESSED";
        else status = "REJECTED";

        return String.format("[%d] id=%d data=%s tip=%s suma=%.2f RON status=%s",
                idx, id, data, tip, suma, status);
    }
}
