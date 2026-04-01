package com.pao.laboratory06.exercise3;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {


        System.out.println("TVA curent este: " + ConstanteFinanciare.TVA.getValoare());
        System.out.println("Salariul minim brut: " + ConstanteFinanciare.SALARIU_MINIM.getValoare());
        System.out.println();

        Inginer[] ingineri = {
                new Inginer("Popescu", "Ion", "0720010252", 5000),
                new Inginer("Dan", "Vasile", null, 6500),
                new Inginer("Simon", "Andrei", "0732089003", 4000)
        };

        System.out.println("Sortare (dupa nume, alfabetic)");
        Arrays.sort(ingineri);
        for (Inginer i : ingineri) {
            System.out.println(i);
        }

        System.out.println("\nSortare cu comparator (descrescator dupa salariu)");
        Arrays.sort(ingineri, new ComparatorInginerSalariu());
        for (Inginer i : ingineri) {
            System.out.println(i);
        }
        System.out.println();

        System.out.println("Acces Inginer prin PlataOnline");
        PlataOnline plataOnline = ingineri[0];
        try {
            plataOnline.autentificare("admin", "1234");
            System.out.println("Sold curent: " + plataOnline.consultareSold());
            System.out.println("Efectuare plata sumei 1000: " + plataOnline.efectuarePlata(1000));
        } catch (IllegalArgumentException e) {
            System.out.println("Eroare la autentificare: " + e.getMessage());
        }

        System.out.println("\nAcces PersoanaJuridica prin PlataOnlineSMS");
        PlataOnlineSMS plataPJ = new PersoanaJuridica("Firma SRL", "CEO", "0740007000");
        plataPJ.autentificare("company80", "pass123456");
        
    
        boolean s1 = plataPJ.trimiteSMS("Confirmare plata factura 1000");
        System.out.println("Trimitere SMS cu telefon: " + s1);
        plataPJ.trimiteSMS("Hello man get this money!");

     
        PlataOnlineSMS plataFaraTel = new PersoanaJuridica("Firma fara telefon", "CEO", null);
        boolean s2 = plataFaraTel.trimiteSMS("Confirmare plata");
        System.out.println("Trimitere SMS fara telefon: " + s2);

        
        boolean s3 = plataPJ.trimiteSMS("");
        System.out.println("Trimitere SMS gol: " + s3);

        // Cast
        if (plataPJ instanceof PersoanaJuridica) {
            System.out.println("Mesaje stocate pt plataPJ: " + ((PersoanaJuridica) plataPJ).getSmsTrimise());
        }

        System.out.println("\nTestare erori");
        try {
            plataOnline.autentificare("", "parola"); 
        } catch (IllegalArgumentException e) {
            System.out.println("Eroare asteptata la autentificare cu user gol: " + e.getMessage());
        }

        try {
            plataOnline.efectuarePlata(-50); 
        } catch (IllegalArgumentException e) {
            System.out.println("Eroare asteptata la plata cu suma negativa: " + e.getMessage());
        }
        
        System.out.println("\nDemonstratie a metodei default care arunca UOE:");
        PlataOnlineSMS entitateFaraSms = new PlataOnlineSMS() {
            @Override
            public void autentificare(String user, String parola) {}
            @Override
            public double consultareSold() { return 0; }
            @Override
            public boolean efectuarePlata(double suma) { return false; }
        };
        try {
            entitateFaraSms.trimiteSMS("Test methoda default");
        } catch (UnsupportedOperationException e) {
            System.out.println("Eroare interceptata - UOE: " + e.getMessage());
        }
    }
}
