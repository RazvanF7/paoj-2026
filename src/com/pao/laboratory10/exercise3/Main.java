package com.pao.laboratory10.exercise3;

import com.pao.laboratory10.exercise1.TipTranzactie;

import java.util.*;
import java.util.stream.*;

// Extindere locala a Tranzactie cu camp contSursa
class TranzactieExt {
    private int id;
    private double suma;
    private String data;
    private TipTranzactie tip;
    private String contSursa;

    public TranzactieExt(int id, double suma, String data, TipTranzactie tip, String contSursa) {
        this.id = id;
        this.suma = suma;
        this.data = data;
        this.tip = tip;
        this.contSursa = contSursa;
    }

    public int getId() { return id; }
    public double getSuma() { return suma; }
    public String getData() { return data; }
    public TipTranzactie getTip() { return tip; }
    public String getContSursa() { return contSursa; }

    @Override
    public String toString() {
        return String.format("[%d] %s %s: %.2f RON (%s)", id, data, tip, suma, contSursa);
    }
}

public class Main {
    public static void main(String[] args) {
        List<TranzactieExt> tranzactii = List.of(
            new TranzactieExt(1,  2500.00, "2024-01-10", TipTranzactie.CREDIT, "CONT_A"),
            new TranzactieExt(2,   800.00, "2024-01-15", TipTranzactie.DEBIT,  "CONT_B"),
            new TranzactieExt(3,  1200.00, "2024-01-22", TipTranzactie.CREDIT, "CONT_A"),
            new TranzactieExt(4,   300.00, "2024-02-05", TipTranzactie.DEBIT,  "CONT_C"),
            new TranzactieExt(5,  4500.00, "2024-02-10", TipTranzactie.CREDIT, "CONT_B"),
            new TranzactieExt(6,   150.00, "2024-02-18", TipTranzactie.DEBIT,  "CONT_A"),
            new TranzactieExt(7,  3000.00, "2024-03-01", TipTranzactie.CREDIT, "CONT_C"),
            new TranzactieExt(8,   600.00, "2024-03-12", TipTranzactie.DEBIT,  "CONT_B"),
            new TranzactieExt(9,  1800.00, "2024-03-20", TipTranzactie.CREDIT, "CONT_A"),
            new TranzactieExt(10,  950.00, "2024-03-28", TipTranzactie.DEBIT,  "CONT_C")
        );

        // Filtrare tranzactii CREDIT
        System.out.println(" Tranzactii CREDIT ");
        tranzactii.stream()
                .filter(t -> t.getTip() == TipTranzactie.CREDIT)
                .forEach(System.out::println);

        // Total procesat
        System.out.println("\n Total procesat ");
        double total = tranzactii.stream()
                .mapToDouble(TranzactieExt::getSuma)
                .sum();
        System.out.printf("Total procesat: %.2f RON%n", total);

        // Grupare pe luna cu sumare
        System.out.println("\n Total pe luna ");
        Map<String, Double> perLuna = tranzactii.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getData().substring(0, 7),
                        TreeMap::new,
                        Collectors.summingDouble(TranzactieExt::getSuma)));
        perLuna.forEach((luna, s) -> System.out.printf("%s: %.2f RON%n", luna, s));

        // Top 3 tranzactii dupa suma
        System.out.println("\n Top 3 tranzactii ");
        System.out.println("Top 3 tranzactii:");
        tranzactii.stream()
                .sorted(Comparator.comparingDouble(TranzactieExt::getSuma).reversed())
                .limit(3)
                .forEach(System.out::println);

        // Conturi sursa unice
        System.out.println("\n Conturi sursa unice ");
        List<String> conturi = tranzactii.stream()
                .map(TranzactieExt::getContSursa)
                .distinct()
                .collect(Collectors.toList());
        System.out.println("Conturi sursa unice: " + conturi);

        // Suma medie
        System.out.println("\n Suma medie ");
        double medie = tranzactii.stream()
                .mapToDouble(TranzactieExt::getSuma)
                .average()
                .orElse(0.0);
        System.out.printf("Suma medie: %.2f RON%n", medie);

        // Extras de cont pe luna
        System.out.println("\n Extras de cont lunar ");
        Map<String, List<TranzactieExt>> grupate = tranzactii.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getData().substring(0, 7),
                        TreeMap::new,
                        Collectors.toList()));
        grupate.forEach((luna, lista) -> {
            double totalLuna = lista.stream().mapToDouble(TranzactieExt::getSuma).sum();
            System.out.printf("EXTRAS DE CONT - %s: %d tranzactii, total: %.2f RON%n",
                    luna, lista.size(), totalLuna);
        });
    }
}
