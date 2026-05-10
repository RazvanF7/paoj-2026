package com.pao.laboratory09.exercise3;

public class ProcessorThread implements Runnable {
    public volatile boolean activ = true;
    private final CoadaTranzactii coada;
    private int totalProcesate = 0;

    public ProcessorThread(CoadaTranzactii coada) {
        this.coada = coada;
    }

    @Override
    public void run() {
        try {
            while (activ || !coada.esteGoala()) {
                String tranzactie;
                try {
                    tranzactie = coada.extrage();
                } catch (InterruptedException e) {
                    if (!activ && coada.esteGoala()) break;
                    continue;
                }
                totalProcesate++;
                System.out.println("[Processor] Factura " + tranzactie.split(" ")[0] + " " + tranzactie.split(" ")[1] + " - " + tranzactie.split(" ")[2] + " " + tranzactie.split(" ")[3] + " | 2024-01-01");
                Thread.sleep(80);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getTotalProcesate() {
        return totalProcesate;
    }
}
