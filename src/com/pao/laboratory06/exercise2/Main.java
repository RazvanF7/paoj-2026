package com.pao.laboratory06.exercise2;

import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();
        scanner.nextLine();
        
        List<Colaborator> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (!scanner.hasNextLine()) break;
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                i--;
                continue;
            }
            Scanner ls = new Scanner(line);
            if (!ls.hasNext()) continue;
            
            String tip = ls.next();
            Colaborator c = switch (tip) {
                case "CIM" -> new CIMColaborator();
                case "PFA" -> new PFAColaborator();
                case "SRL" -> new SRLColaborator();
                default -> null;
            };
            
            if (c != null) {
                c.citeste(ls);
                list.add(c);
            }
            ls.close();
        }
        

        list.sort((c1, c2) -> Double.compare(c2.calculeazaVenitNetAnual(), c1.calculeazaVenitNetAnual()));
        
        for (Colaborator c : list) {
            c.afiseaza();
        }
        System.out.println();

        if (!list.isEmpty()) {
            System.out.println("Colaborator cu venit net maxim: " + String.format(java.util.Locale.US, "%s: %s %s, venit net anual: %.2f lei", 
                    list.get(0).tipContract(), list.get(0).nume, list.get(0).prenume, list.get(0).calculeazaVenitNetAnual()));
            System.out.println();
        }
        

        System.out.println("Colaboratori persoane juridice:");
        for (Colaborator c : list) {
            if (c instanceof PersoanaJuridica) {
                c.afiseaza();
            }
        }
        System.out.println();
        

        System.out.println("Sume și număr colaboratori pe tip:");
        for (TipColaborator tip : TipColaborator.values()) {
            double suma = 0;
            int count = 0;
            for (Colaborator c : list) {
                if (c.tipContract().equals(tip.name())) {
                    suma += c.calculeazaVenitNetAnual();
                    count++;
                }
            }
            if (count > 0) {
                System.out.printf(java.util.Locale.US, "%s: suma = %.2f lei, număr = %d\n", tip.name(), suma, count);
            }
        }
    }
}