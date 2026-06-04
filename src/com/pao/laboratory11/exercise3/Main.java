package com.pao.laboratory11.exercise3;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.*;

public class Main {

    // Model imutabil pentru tranzactie
    static final class Transaction {
        final int id;
        final BigDecimal amount;
        final LocalDate date;
        final String country;
        final String channel;

        Transaction(int id, BigDecimal amount, LocalDate date, String country, String channel) {
            this.id = id;
            this.amount = amount;
            this.date = date;
            this.country = country;
            this.channel = channel;
        }

        @Override
        public String toString() {
            return String.format("[%d] %s %s %s: %s", id, date, country, channel, amount);
        }
    }

    // Snapshot imutabil cu rezultate agregate
    static final class Snapshot {
        private final Map<String, Long> countByCountry;
        private final Map<String, Long> countByChannel;
        private final BigDecimal totalAmount;
        private final List<Transaction> topTransactions;

        Snapshot(Map<String, Long> byCountry, Map<String, Long> byChannel,
                 BigDecimal total, List<Transaction> top) {
            this.countByCountry = Collections.unmodifiableMap(new HashMap<>(byCountry));
            this.countByChannel = Collections.unmodifiableMap(new HashMap<>(byChannel));
            this.totalAmount = total;
            this.topTransactions = List.copyOf(top);
        }

        Map<String, Long> getCountByCountry() { return countByCountry; }
        Map<String, Long> getCountByChannel() { return countByChannel; }
        BigDecimal getTotalAmount() { return totalAmount; }
        List<Transaction> getTopTransactions() { return topTransactions; }
    }

    // Container mutabil folosit in procesul de colectare
    static class Accumulator {
        Map<String, Long> countByCountry = new HashMap<>();
        Map<String, Long> countByChannel = new HashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        List<Transaction> all = new ArrayList<>();

        void accumulate(Transaction tx) {
            countByCountry.merge(tx.country, 1L, Long::sum);
            countByChannel.merge(tx.channel, 1L, Long::sum);
            total = total.add(tx.amount);
            all.add(tx);
        }

        Accumulator combine(Accumulator other) {
            other.countByCountry.forEach((k, v) -> countByCountry.merge(k, v, Long::sum));
            other.countByChannel.forEach((k, v) -> countByChannel.merge(k, v, Long::sum));
            total = total.add(other.total);
            all.addAll(other.all);
            return this;
        }
    }

    // Colector custom care produce un Snapshot imutabil
    static Collector<Transaction, Accumulator, Snapshot> toSnapshot(int topN) {
        return Collector.of(
                Accumulator::new,
                Accumulator::accumulate,
                Accumulator::combine,
                agg -> {
                    List<Transaction> top = agg.all.stream()
                            .sorted(Comparator.comparing((Transaction t) -> t.amount).reversed()
                                    .thenComparingInt(t -> t.id))
                            .limit(topN)
                            .collect(Collectors.toList());
                    return new Snapshot(agg.countByCountry, agg.countByChannel, agg.total, top);
                }
        );
    }

    public static void main(String[] args) {
        List<Transaction> data = List.of(
            new Transaction(1, new BigDecimal("7000.00"), LocalDate.of(2026, 5, 1), "RU", "WEB"),
            new Transaction(2, new BigDecimal("1500.00"), LocalDate.of(2026, 5, 1), "RO", "APP"),
            new Transaction(3, new BigDecimal("5200.00"), LocalDate.of(2026, 5, 2), "RO", "CRYPTO"),
            new Transaction(4, new BigDecimal("80.00"),   LocalDate.of(2026, 5, 3), "KP", "POS"),
            new Transaction(5, new BigDecimal("3000.00"), LocalDate.of(2026, 6, 1), "RO", "WEB"),
            new Transaction(6, new BigDecimal("200.00"),  LocalDate.of(2026, 6, 5), "NG", "ATM"),
            new Transaction(7, new BigDecimal("4500.00"), LocalDate.of(2026, 7, 10),"RO", "APP"),
            new Transaction(8, new BigDecimal("950.00"),  LocalDate.of(2026, 7, 15),"RU", "CRYPTO")
        );

        Snapshot snap = data.stream().collect(toSnapshot(5));

        // Top 5 tranzactii dupa suma
        System.out.println(" Top 5 tranzactii ");
        snap.getTopTransactions().forEach(System.out::println);

        // Numar tranzactii pe tara (descrescator)
        System.out.println("\nTranzactii pe tara ");
        snap.getCountByCountry().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> System.out.println(e.getKey() + ": " + e.getValue()));

        // Canale ordonate dupa numar tranzactii
        System.out.println("\n Tranzactii pe canal ");
        snap.getCountByChannel().entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> System.out.println(e.getKey() + ": " + e.getValue()));

        // Total general
        System.out.println("\nTotal general: " + snap.getTotalAmount());
    }
}
