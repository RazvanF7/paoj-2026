package com.pao.laboratory09.exercise3;

import java.util.LinkedList;
import java.util.Queue;

public class CoadaTranzactii {
    private final Queue<String> coada = new LinkedList<>();
    private final int capacitate;

    public CoadaTranzactii(int capacitate) {
        this.capacitate = capacitate;
    }

    public synchronized void adauga(String tranzactie) throws InterruptedException {
        while (coada.size() >= capacitate) {
            wait();
        }
        coada.add(tranzactie);
        notifyAll();
    }

    public synchronized String extrage() throws InterruptedException {
        while (coada.isEmpty()) {
            wait();
        }
        String t = coada.poll();
        notifyAll();
        return t;
    }

    public synchronized boolean esteGoala() {
        return coada.isEmpty();
    }
}
