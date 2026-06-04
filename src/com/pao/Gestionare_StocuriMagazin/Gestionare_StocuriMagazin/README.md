# Gestiune Stocuri Magazin

Proiect PAO — Aplicatie Java pentru gestionarea stocurilor unui magazin.

## 1.1 — Lista cu cel putin 10 actiuni / interogari posibile in sistem

1. Adauga un produs nou in magazin
2. Adauga o categorie noua
3. Inregistreaza un furnizor nou
4. Plaseaza o comanda de aprovizionare catre un furnizor
5. Cauta produse dupa categorie
6. Listeaza toate produsele sortate dupa pret
7. Afiseaza stocul curent al unui produs (dupa nume)
8. Actualizeaza stocul unui produs dupa receptia unei comenzi
9. Afiseaza istoricul comenzilor unui furnizor
10. Elimina un produs din sistem

## 1.2 — Lista cu cel putin 8 tipuri de obiecte din domeniu

1. **CodProdus** — Identificator unic imutabil al unui produs (clasa imutabila)
2. **Categorie** — Categorie de produse (ex: Lactate, Bauturi, Electrocasnice)
3. **Produs** — Clasa abstracta de baza pentru un produs din magazin
4. **ProdusPerisabil** — Produs cu data de expirare (extinde Produs)
5. **ProdusNeperisabil** — Produs fara data de expirare (extinde Produs)
6. **Furnizor** — Furnizor de produse
7. **ItemComanda** — O linie dintr-o comanda (produs + cantitate)
8. **Comanda** — Comanda de aprovizionare catre un furnizor
9. **Magazin** — Reprezentarea magazinului

## Structura pachete

```
com.pao.proiect.magazin/
├── model/        <- clasele de domeniu
├── service/      <- serviciile singleton + AuditService
├── repository/   <- interfata generica + implementari JDBC
├── exception/    <- exceptiile custom
├── util/         <- DatabaseConnection singleton + DatabaseInitializer
└── Main.java
resources/
├── schema.sql    <- schema bazei de date
└── db.properties <- configurare conexiune
```

## Etapa II — Persistenta JDBC

- **Baza de date**: SQLite (fisierul magazin.db, creat automat)
- **Schema**: `resources/schema.sql` (5 tabele, PK + FK)
- **Configurare**: `resources/db.properties`
- **DatabaseConnection**: singleton, citeste din db.properties
- **Repository<T, ID>**: interfata generica cu CRUD
- **4 repository-uri**: CategorieRepository, FurnizorRepository, ProdusRepository, ComandaRepository
- **Tranzactie JDBC**: la receptionarea unei comenzi (update comanda + update stocuri, cu commit/rollback)
- **3 interogari JOIN**: top 5 produse cu categoria, nr produse per categorie, comenzi cu total calculat
- **AuditService**: singleton thread-safe (ReentrantLock), scrie in audit.csv (append)
- Toate cele 10 actiuni apeleaza AuditService

## Rulare

Necesita driver JDBC SQLite in classpath (sqlite-jdbc).
La prima rulare se creeaza baza de date si se incarca date initiale.
La urmatoarele rulari se folosesc datele din baza de date existenta.
