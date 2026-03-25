package com.pao.laboratory05.audit;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AngajatService service = AngajatService.getInstance();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nGestionare Angajati");
            System.out.println("1. Adauga angajat");
            System.out.println("2. Listare dupa salariu");
            System.out.println("3. Cauta dupa departament");
            System.out.println("4. Afiseaza audit log");
            System.out.println("0. Iesire");
            System.out.print("Optiune: ");

            int optiune = Integer.parseInt(scanner.nextLine().trim());

            switch (optiune) {
                case 1:
                    System.out.print("Nume angajat: ");
                    String nume = scanner.nextLine().trim();
                    System.out.print("Nume departament: ");
                    String numeDept = scanner.nextLine().trim();
                    System.out.print("Locatie departament: ");
                    String locatie = scanner.nextLine().trim();
                    System.out.print("Salariu: ");
                    double salariu = Double.parseDouble(scanner.nextLine().trim());

                    Departament dept = new Departament(numeDept, locatie);
                    Angajat angajat = new Angajat(nume, dept, salariu);
                    service.addAngajat(angajat);
                    break;
                case 2:
                    System.out.println("\n Angajati sortati dupa salariu (descrescator)");
                    service.listBySalary();
                    break;
                case 3:
                    System.out.print("Nume departament: ");
                    String searchDept = scanner.nextLine().trim();
                    System.out.println("\n Angajati din departamentul: " + searchDept);
                    service.findByDepartament(searchDept);
                    break;
                case 4:
                    System.out.println("\nAudit Log");
                    service.printAuditLog();
                    break;
                case 0:
                    System.out.println("La revedere!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Optiune invalida!");
            }
        }
    }
}
