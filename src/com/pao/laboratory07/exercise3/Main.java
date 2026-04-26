package com.pao.laboratory07.exercise3;

import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = Integer.parseInt(sc.nextLine().trim());
        List<Comanda> comenzi = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            String line = sc.nextLine().trim();
            String[] ob = line.split(" ");
            switch (ob[0]) {
                case "STANDARD" -> {
                    String nume = ob[1];
                    double pret = Double.parseDouble(ob[2]);
                    String client = ob[3];
                    comenzi.add(new ComandaStandard(nume, pret, client));
                }
                case "DISCOUNTED" -> {
                    String nume = ob[1];
                    double pret = Double.parseDouble(ob[2]);
                    int discount = Integer.parseInt(ob[3]);
                    String client = ob[4];
                    comenzi.add(new ComandaRedusa(nume, pret, discount, client));
                }
                case "GIFT" -> {
                    String nume = ob[1];
                    String client = ob[2];
                    comenzi.add(new ComandaGratuita(nume, client));
                }
            }
        }

        for (Comanda c : comenzi) {
            System.out.println(c.descriere());
        }

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(" ");
            String cmd = parts[0];

            switch (cmd) {
                case "STATS" -> {
                    System.out.println();
                    System.out.println("--- STATS ---");
                    Map<String, Double> medii = comenzi.stream()
                            .collect(Collectors.groupingBy(
                                    Comanda::tipComanda,
                                    LinkedHashMap::new,
                                    Collectors.averagingDouble(Comanda::pretFinal)
                            ));
                    List<String> ordine = List.of("STANDARD", "DISCOUNTED", "GIFT");
                    for (String tip : ordine) {
                        if (medii.containsKey(tip)) {
                            System.out.printf("%s: medie = %.2f lei%n", tip, medii.get(tip));
                        }
                    }
                }
                case "FILTER" -> {
                    double limita = Double.parseDouble(parts[1]);
                    System.out.println();
                    System.out.printf("--- FILTER (>= %.2f) ---%n", limita);
                    comenzi.stream()
                            .filter(c -> c.pretFinal() >= limita)
                            .forEach(c -> {
                                if (c instanceof ComandaGratuita) {
                                    System.out.printf("GIFT: %s, gratuit - client: %s%n", c.getNume(), c.getClient());
                                } else if (c instanceof ComandaRedusa r) {
                                    System.out.printf("DISCOUNTED: %s, pret: %.2f lei - client: %s%n", c.getNume(), c.pretFinal(), c.getClient());
                                } else {
                                    System.out.printf("STANDARD: %s, pret: %.2f lei - client: %s%n", c.getNume(), c.pretFinal(), c.getClient());
                                }
                            });
                }
                case "SORT" -> {
                    System.out.println();
                    System.out.println("--- SORT (by client, then by pret) ---");
                    comenzi.stream()
                            .sorted(Comparator.comparing(Comanda::getClient).thenComparing(Comanda::pretFinal))
                            .forEach(c -> {
                                if (c instanceof ComandaGratuita) {
                                    System.out.printf("GIFT: %s, gratuit - client: %s%n", c.getNume(), c.getClient());
                                } else if (c instanceof ComandaRedusa r) {
                                    System.out.printf("DISCOUNTED: %s, pret: %.2f lei - client: %s%n", c.getNume(), c.pretFinal(), c.getClient());
                                } else {
                                    System.out.printf("STANDARD: %s, pret: %.2f lei - client: %s%n", c.getNume(), c.pretFinal(), c.getClient());
                                }
                            });
                }
                case "SPECIAL" -> {
                    System.out.println();
                    System.out.println("--- SPECIAL (discount > 15%) ---");
                    comenzi.stream()
                            .filter(c -> c instanceof ComandaRedusa r && r.getDiscountProcent() > 15)
                            .forEach(c -> {
                                ComandaRedusa r = (ComandaRedusa) c;
                                System.out.printf("DISCOUNTED: %s, pret: %.2f lei (-%d%%) - client: %s%n",
                                        r.getNume(), r.pretFinal(), r.getDiscountProcent(), r.getClient());
                            });
                }
                case "QUIT" -> {
                    return;
                }
            }
        }
    }
}
