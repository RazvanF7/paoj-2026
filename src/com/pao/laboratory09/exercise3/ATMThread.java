package com.pao.laboratory09.exercise3;

public class ATMThread extends Thread {
    private final int atmId;
    private final CoadaTranzactii coada;
    private static int counter = 1;

    public ATMThread(int atmId, CoadaTranzactii coada) {
        this.atmId = atmId;
        this.coada = coada;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 4; i++) {
                int trId;
                synchronized (ATMThread.class) {
                    trId = counter++;
                }
                double suma = 100.0 * trId;
                String tranzactie = "Tranzactie #" + trId + " " + suma + " RON";
                System.out.println("[ATM-" + atmId + "] trimite: " + tranzactie);
                coada.adauga(tranzactie);
                Thread.sleep(50);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
