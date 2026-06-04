package com.pao.proiect.magazin;

import com.pao.proiect.magazin.exception.ProdusNegasitException;
import com.pao.proiect.magazin.exception.StocInsuficientException;
import com.pao.proiect.magazin.model.*;
import com.pao.proiect.magazin.service.*;
import com.pao.proiect.magazin.util.DatabaseInitializer;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeSet;

public class Main {

    private static final CategorieService categorieService = CategorieService.getInstance();
    private static final ProdusService produsService = ProdusService.getInstance();
    private static final FurnizorService furnizorService = FurnizorService.getInstance();
    private static final ComandaService comandaService = ComandaService.getInstance();
    private static final AuditService auditService = AuditService.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    private static int nextCategorieId = 1;
    private static int nextFurnizorId = 1;
    private static int nextComandaId = 1;
    private static int nextProdusNumar = 1;

    public static void main(String[] args) {
        // initializeaza schema si incarca date
        DatabaseInitializer.initSchema();
        incarcaDateInitiale();

        Magazin magazin = new Magazin("ZetaStore", "Str. Principala nr. 10, Bucuresti");
        System.out.println("  Sistem Gestiune Stocuri: " + magazin.getNume());
        System.out.println("  Adresa: " + magazin.getAdresa());

        boolean rulare = true;
        while (rulare) {
            afiseazaMeniu();
            int optiune = citesteInt("Alege o optiune: ");

            switch (optiune) {
                case 1:
                    adaugaProdusNou();
                    break;
                case 2:
                    adaugaCategorieNoua();
                    break;
                case 3:
                    inregistreazaFurnizor();
                    break;
                case 4:
                    plaseazaComanda();
                    break;
                case 5:
                    cautaProduseCategorie();
                    break;
                case 6:
                    listeazaProduseSortate();
                    break;
                case 7:
                    afiseazaStocProdus();
                    break;
                case 8:
                    receptioneazaComanda();
                    break;
                case 9:
                    istoricComenziFurnizor();
                    break;
                case 10:
                    eliminaProdus();
                    break;
                case 11:
                    afiseazaProdusePeCategorie();
                    break;
                case 12:
                    afiseazaTop5Produse();
                    break;
                case 13:
                    afiseazaProdusePeCategorieCount();
                    break;
                case 14:
                    afiseazaComenziCuTotal();
                    break;
                case 0:
                    rulare = false;
                    System.out.println("La revedere!");
                    break;
                default:
                    System.out.println("Optiune invalida. Incearca din nou.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void afiseazaMeniu() {
        System.out.println("---MENIU---");
        System.out.println("  1.  Adauga un produs nou");
        System.out.println("  2.  Adauga o categorie noua");
        System.out.println("  3.  Inregistreaza un furnizor nou");
        System.out.println("  4.  Plaseaza o comanda de aprovizionare");
        System.out.println("  5.  Cauta produse dupa categorie");
        System.out.println("  6.  Listeaza produsele sortate dupa pret");
        System.out.println("  7.  Afiseaza stocul unui produs (dupa nume)");
        System.out.println("  8.  Receptioneaza o comanda (actualizeaza stoc)");
        System.out.println("  9.  Afiseaza istoricul comenzilor unui furnizor");
        System.out.println("  10. Elimina un produs din sistem");
        System.out.println("  11. Afiseaza produsele grupate pe categorie");
        System.out.println("  12. [JOIN] Top 5 produse dupa stoc, cu categoria");
        System.out.println("  13. [JOIN] Nr produse si stoc total per categorie");
        System.out.println("  14. [JOIN] Comenzi cu totalul calculat");
        System.out.println("  0.  Iesire");
    }

    private static void adaugaProdusNou() {
        auditService.logAction("adauga_produs");
        System.out.println("--- Adauga produs nou ---");

        List<Categorie> categorii = categorieService.listeazaToateCategoriile();
        if (categorii.isEmpty()) {
            System.out.println("Nu exista categorii. Adauga mai intai o categorie (optiunea 2).");
            return;
        }
        System.out.println("Categorii disponibile:");
        for (Categorie c : categorii) {
            System.out.println("  " + c.getId() + ". " + c.getNume());
        }

        int idCategorie = citesteInt("ID categorie: ");
        Categorie categorie = categorieService.cautaCategorieDupaId(idCategorie);
        if (categorie == null) {
            System.out.println("Categoria cu id-ul " + idCategorie + " nu exista.");
            return;
        }

        System.out.print("Nume produs: ");
        String nume = scanner.nextLine().trim();
        double pret = citesteDouble("Pret: ");
        int stoc = citesteInt("Stoc initial: ");

        System.out.println("Tip produs:");
        System.out.println("  1. Perisabil");
        System.out.println("  2. Neperisabil");
        int tip = citesteInt("Alege tipul: ");

        String prefix = categorie.getNume().substring(0, Math.min(3, categorie.getNume().length())).toUpperCase();
        CodProdus cod = new CodProdus(prefix, nextProdusNumar++);

        Produs produs;
        if (tip == 1) {
            System.out.print("Data expirare (YYYY-MM-DD): ");
            String dataStr = scanner.nextLine().trim();
            try {
                LocalDate dataExp = LocalDate.parse(dataStr);
                produs = new ProdusPerisabil(cod, nume, pret, stoc, categorie, dataExp);
            } catch (DateTimeParseException e) {
                System.out.println("Format data invalid. Produsul nu a fost adaugat.");
                return;
            }
        } else if (tip == 2) {
            System.out.print("Material (ex: plastic, metal, sticla): ");
            String material = scanner.nextLine().trim();
            produs = new ProdusNeperisabil(cod, nume, pret, stoc, categorie, material);
        } else {
            System.out.println("Tip invalid. Produsul nu a fost adaugat.");
            return;
        }

        produsService.adaugaProdus(produs);
        System.out.println("Produs adaugat: " + produs);
    }

    private static void adaugaCategorieNoua() {
        auditService.logAction("adauga_categorie");
        System.out.println("--- Adauga categorie noua ---");
        System.out.print("Nume categorie: ");
        String nume = scanner.nextLine().trim();
        System.out.print("Descriere: ");
        String descriere = scanner.nextLine().trim();

        Categorie categorie = new Categorie(nextCategorieId++, nume, descriere);
        categorieService.adaugaCategorie(categorie);
        System.out.println("Categorie adaugata: " + categorie);
    }

    private static void inregistreazaFurnizor() {
        auditService.logAction("inregistreaza_furnizor");
        System.out.println("--- Inregistreaza furnizor nou ---");
        System.out.print("Nume furnizor: ");
        String nume = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Telefon: ");
        String telefon = scanner.nextLine().trim();

        Furnizor furnizor = new Furnizor(nextFurnizorId++, nume, email, telefon);
        furnizorService.adaugaFurnizor(furnizor);
        System.out.println("Furnizor inregistrat: " + furnizor);
    }

    private static void plaseazaComanda() {
        auditService.logAction("plaseaza_comanda");
        System.out.println("--- Plaseaza comanda de aprovizionare ---");

        if (furnizorService.listeazaTotiFurnizorii().isEmpty()) {
            System.out.println("Nu exista furnizori. Inregistreaza mai intai un furnizor (optiunea 3).");
            return;
        }
        System.out.println("Furnizori disponibili:");
        for (Furnizor f : furnizorService.listeazaTotiFurnizorii()) {
            System.out.println("  " + f.getId() + ". " + f.getNume());
        }

        int idFurnizor = citesteInt("ID furnizor: ");
        Furnizor furnizor = furnizorService.cautaFurnizorDupaId(idFurnizor);
        if (furnizor == null) {
            System.out.println("Furnizorul cu id-ul " + idFurnizor + " nu exista.");
            return;
        }

        Comanda comanda = new Comanda(nextComandaId++, furnizor, LocalDate.now());

        List<Produs> produse = produsService.listeazaToateProdusele();
        if (produse.isEmpty()) {
            System.out.println("Nu exista produse in sistem. Adauga mai intai un produs (optiunea 1).");
            return;
        }

        boolean adaugaItems = true;
        while (adaugaItems) {
            System.out.println("Produse disponibile:");
            for (Produs p : produse) {
                System.out.println("  " + p.getCodProdus() + " - " + p.getNume());
            }

            System.out.print("Cod produs (prefix, ex: LAC): ");
            String prefix = scanner.nextLine().trim();
            int numar = citesteInt("Cod produs (numar, ex: 1): ");

            try {
                CodProdus cod = new CodProdus(prefix, numar);
                Produs produs = produsService.cautaProdusDupaCod(cod);
                int cantitate = citesteInt("Cantitate: ");
                comanda.adaugaItem(new ItemComanda(produs, cantitate));
                System.out.println("Item adaugat: " + produs.getNume() + " x " + cantitate);
            } catch (ProdusNegasitException e) {
                System.out.println("Eroare: " + e.getMessage());
            }

            System.out.print("Mai adaugi un item? (da/nu): ");
            String raspuns = scanner.nextLine().trim();
            adaugaItems = raspuns.equalsIgnoreCase("da");
        }

        if (comanda.getItems().isEmpty()) {
            System.out.println("Comanda nu contine niciun item. Comanda anulata.");
            nextComandaId--;
            return;
        }

        comandaService.plaseazaComanda(comanda);
        System.out.println("Comanda plasata: " + comanda);
    }

    private static void cautaProduseCategorie() {
        auditService.logAction("cauta_produse_categorie");
        System.out.println("--- Cauta produse dupa categorie ---");
        System.out.println("Categorii disponibile:");
        for (Categorie c : categorieService.listeazaToateCategoriile()) {
            System.out.println("  " + c.getId() + ". " + c.getNume());
        }

        System.out.print("Nume categorie: ");
        String numeCategorie = scanner.nextLine().trim();

        List<Produs> rezultat = produsService.cautaProduseDupaCategorie(numeCategorie);
        if (rezultat.isEmpty()) {
            System.out.println("Nu s-au gasit produse in categoria '" + numeCategorie + "'.");
        } else {
            System.out.println("Produse gasite in categoria '" + numeCategorie + "':");
            for (Produs p : rezultat) {
                System.out.println("  " + p);
            }
        }
    }

    private static void listeazaProduseSortate() {
        auditService.logAction("listeaza_produse_sortate");
        System.out.println("--- Produse sortate dupa pret (crescator) ---");
        TreeSet<Produs> sortate = produsService.listeazaProduseSortateDupaPret();
        if (sortate.isEmpty()) {
            System.out.println("Nu exista produse in sistem.");
        } else {
            for (Produs p : sortate) {
                System.out.println("  " + p.getCodProdus() + " | " + p.getNume()
                        + " | " + p.getPret() + " lei | stoc: " + p.getStoc());
            }
        }
    }

    private static void afiseazaStocProdus() {
        auditService.logAction("afiseaza_stoc_produs");
        System.out.println("--- Afiseaza stocul unui produs ---");
        System.out.print("Nume produs: ");
        String nume = scanner.nextLine().trim();

        try {
            Produs produs = produsService.cautaProduseDupaNume(nume);
            System.out.println("Produsul: " + produs.getNume());
            System.out.println("  Cod: " + produs.getCodProdus());
            System.out.println("  Stoc curent: " + produs.getStoc() + " bucati");
            System.out.println("  Pret: " + produs.getPret() + " lei");
            System.out.println("  Tip: " + produs.getDescriereTip());
        } catch (ProdusNegasitException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private static void receptioneazaComanda() {
        auditService.logAction("receptioneaza_comanda");
        System.out.println("--- Receptioneaza o comanda ---");

        List<Comanda> comenzi = comandaService.listeazaToateComenzile();
        if (comenzi.isEmpty()) {
            System.out.println("Nu exista comenzi in sistem.");
            return;
        }

        System.out.println("Comenzi existente:");
        for (Comanda c : comenzi) {
            String status = c.isReceptionata() ? "[RECEPTIONATA]" : "[IN ASTEPTARE]";
            System.out.println("  ID " + c.getId() + " | Furnizor: " + c.getFurnizor().getNume()
                    + " | " + c.getDataComanda() + " | " + status);
        }

        int idComanda = citesteInt("ID comanda de receptionat: ");

        try {
            comandaService.receptioneazaComanda(idComanda);
            System.out.println("Comanda " + idComanda + " a fost receptionata. Stocurile au fost actualizate.");
        } catch (ProdusNegasitException | StocInsuficientException e) {
            System.out.println("Eroare la receptionare: " + e.getMessage());
        }
    }

    private static void istoricComenziFurnizor() {
        auditService.logAction("istoric_comenzi_furnizor");
        System.out.println("--- Istoric comenzi furnizor ---");

        if (furnizorService.listeazaTotiFurnizorii().isEmpty()) {
            System.out.println("Nu exista furnizori in sistem.");
            return;
        }

        System.out.println("Furnizori:");
        for (Furnizor f : furnizorService.listeazaTotiFurnizorii()) {
            System.out.println("  " + f.getId() + ". " + f.getNume());
        }

        int idFurnizor = citesteInt("ID furnizor: ");
        Furnizor furnizor = furnizorService.cautaFurnizorDupaId(idFurnizor);
        if (furnizor == null) {
            System.out.println("Furnizorul cu id-ul " + idFurnizor + " nu exista.");
            return;
        }

        List<Comanda> istoric = comandaService.istoricComenzi(idFurnizor);
        if (istoric.isEmpty()) {
            System.out.println("Nu exista comenzi pentru furnizorul '" + furnizor.getNume() + "'.");
        } else {
            System.out.println("Comenzi pentru '" + furnizor.getNume() + "':");
            for (Comanda c : istoric) {
                String status = c.isReceptionata() ? "[RECEPTIONATA]" : "[IN ASTEPTARE]";
                System.out.println("  " + c + " " + status);
                for (ItemComanda item : c.getItems()) {
                    System.out.println("    - " + item);
                }
            }
        }
    }

    private static void eliminaProdus() {
        auditService.logAction("elimina_produs");
        System.out.println("--- Elimina un produs ---");

        List<Produs> produse = produsService.listeazaToateProdusele();
        if (produse.isEmpty()) {
            System.out.println("Nu exista produse in sistem.");
            return;
        }

        System.out.println("Produse existente:");
        for (Produs p : produse) {
            System.out.println("  " + p.getCodProdus() + " - " + p.getNume());
        }

        System.out.print("Cod produs (prefix, ex: LAC): ");
        String prefix = scanner.nextLine().trim();
        int numar = citesteInt("Cod produs (numar, ex: 1): ");

        try {
            CodProdus cod = new CodProdus(prefix, numar);
            Produs produs = produsService.cautaProdusDupaCod(cod);
            produsService.stergeProdus(cod);
            System.out.println("Produsul '" + produs.getNume() + "' a fost eliminat din sistem.");
        } catch (ProdusNegasitException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private static void afiseazaProdusePeCategorie() {
        auditService.logAction("afiseaza_produse_pe_categorie");
        System.out.println("--- Produse grupate pe categorie ---");
        Map<String, List<Produs>> grupate = produsService.grupeazaProdusePeCategorie();
        if (grupate.isEmpty()) {
            System.out.println("Nu exista produse in sistem.");
        } else {
            for (Map.Entry<String, List<Produs>> entry : grupate.entrySet()) {
                System.out.println("[" + entry.getKey() + "]");
                for (Produs p : entry.getValue()) {
                    System.out.println("  " + p.getCodProdus() + " | " + p.getNume()
                            + " | " + p.getPret() + " lei | stoc: " + p.getStoc());
                }
            }
        }
    }

    // join query: top 5 produse dupa stoc cu categoria
    private static void afiseazaTop5Produse() {
        auditService.logAction("top5_produse_cu_categorie");
        System.out.println("--- Top 5 produse dupa stoc, cu categoria ---");
        List<String> rezultat = produsService.top5ProduseCuCategorie();
        if (rezultat.isEmpty()) {
            System.out.println("Nu exista produse.");
        } else {
            for (String r : rezultat) System.out.println("  " + r);
        }
    }

    // join query: nr produse si stoc total per categorie
    private static void afiseazaProdusePeCategorieCount() {
        auditService.logAction("produse_pe_categorie_count");
        System.out.println("--- Nr produse si stoc total per categorie ---");
        List<String> rezultat = produsService.produsePeCategorieCount();
        if (rezultat.isEmpty()) {
            System.out.println("Nu exista date.");
        } else {
            for (String r : rezultat) System.out.println("  " + r);
        }
    }

    // join query: comenzi cu totalul calculat
    private static void afiseazaComenziCuTotal() {
        auditService.logAction("comenzi_cu_total");
        System.out.println("--- Comenzi cu totalul calculat ---");
        List<String> rezultat = comandaService.comenziCuTotal();
        if (rezultat.isEmpty()) {
            System.out.println("Nu exista comenzi.");
        } else {
            for (String r : rezultat) System.out.println("  " + r);
        }
    }

    private static void incarcaDateInitiale() {
        // verifica daca exista deja date
        if (!categorieService.listeazaToateCategoriile().isEmpty()) {
            System.out.println("Date existente gasite in baza de date.");
            return;
        }

        Categorie lactate = new Categorie(nextCategorieId++, "Lactate", "Produse lactate si derivate");
        Categorie bauturi = new Categorie(nextCategorieId++, "Bauturi", "Bauturi racoritoare si apa");
        Categorie electrocasnice = new Categorie(nextCategorieId++, "Electrocasnice", "Aparate electrocasnice");
        categorieService.adaugaCategorie(lactate);
        categorieService.adaugaCategorie(bauturi);
        categorieService.adaugaCategorie(electrocasnice);

        ProdusPerisabil lapte = new ProdusPerisabil(
                new CodProdus("LAC", nextProdusNumar++), "Lapte integral", 7.50, 50,
                lactate, LocalDate.of(2026, 5, 15));
        ProdusPerisabil iaurt = new ProdusPerisabil(
                new CodProdus("LAC", nextProdusNumar++), "Iaurt natural", 4.20, 80,
                lactate, LocalDate.of(2026, 5, 10));
        ProdusPerisabil suc = new ProdusPerisabil(
                new CodProdus("BAU", nextProdusNumar++), "Suc de portocale", 6.00, 30,
                bauturi, LocalDate.of(2026, 8, 1));
        ProdusNeperisabil apa = new ProdusNeperisabil(
                new CodProdus("BAU", nextProdusNumar++), "Apa minerala", 3.50, 100,
                bauturi, "plastic");
        ProdusNeperisabil aspirator = new ProdusNeperisabil(
                new CodProdus("ELC", nextProdusNumar++), "Aspirator vertical", 450.00, 10,
                electrocasnice, "metal");
        ProdusNeperisabil toaster = new ProdusNeperisabil(
                new CodProdus("ELC", nextProdusNumar++), "Toaster digital", 180.00, 15,
                electrocasnice, "plastic");

        produsService.adaugaProdus(lapte);
        produsService.adaugaProdus(iaurt);
        produsService.adaugaProdus(suc);
        produsService.adaugaProdus(apa);
        produsService.adaugaProdus(aspirator);
        produsService.adaugaProdus(toaster);

        Furnizor f1 = new Furnizor(nextFurnizorId++, "LactateSRL", "contact@lactate.ro", "0721000001");
        Furnizor f2 = new Furnizor(nextFurnizorId++, "BauturiPlus", "office@bauturiplus.ro", "0722000002");
        Furnizor f3 = new Furnizor(nextFurnizorId++, "ElectroMax", "vanzari@electromax.ro", "0723000003");
        furnizorService.adaugaFurnizor(f1);
        furnizorService.adaugaFurnizor(f2);
        furnizorService.adaugaFurnizor(f3);

        Comanda comanda1 = new Comanda(nextComandaId++, f1, LocalDate.of(2026, 4, 15));
        comanda1.adaugaItem(new ItemComanda(lapte, 20));
        comanda1.adaugaItem(new ItemComanda(iaurt, 30));
        comandaService.plaseazaComanda(comanda1);

        System.out.println("Date initiale incarcate: 3 categorii, 6 produse, 3 furnizori, 1 comanda.");
    }

    private static int citesteInt(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String linie = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linie);
            } catch (NumberFormatException e) {
                System.out.println("Valoare invalida. Introdu un numar intreg.");
            }
        }
    }

    private static double citesteDouble(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String linie = scanner.nextLine().trim();
            try {
                return Double.parseDouble(linie);
            } catch (NumberFormatException e) {
                System.out.println("Valoare invalida. Introdu un numar.");
            }
        }
    }
}
