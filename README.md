# Expense Tracker

Eine Desktop-Anwendung in Java zum Erfassen und Auswerten persönlicher Ausgaben. Die Daten liegen in einer PostgreSQL-Datenbank, auf die die Anwendung über JDBC zugreift.

![Screenshot](screenshot.png)

## Funktionen

- Ausgaben mit Betrag, Kategorie, Datum und Beschreibung anlegen
- Alle Ausgaben in einer Tabelle anzeigen, die neuesten zuerst
- Ausgaben löschen (mit Rückfrage)
- Monatsübersicht: Summe pro Kategorie und Gesamtsumme für einen gewählten Monat
- Prüfung der Eingaben (Betrag, Datum, Pflichtfelder)

## Technologien

- Java 25
- PostgreSQL 17
- JDBC (PostgreSQL-Treiber)
- Swing für die Oberfläche

## Aufbau

| Klasse | Aufgabe |
|---|---|
| `Expense` | Datenmodell einer Ausgabe |
| `Database` | Baut die Verbindung zur Datenbank auf |
| `ExpenseRepository` | Alle Datenbankzugriffe (INSERT, SELECT, DELETE, Monatsauswertung mit GROUP BY) |
| `ExpenseApp` | Oberfläche. Sie enthält kein SQL und ruft nur das Repository auf |

Ein paar Entscheidungen dazu:

- Beträge werden als `DECIMAL(10,2)` in der Datenbank und als `BigDecimal` in Java gespeichert. So gibt es keine Rundungsfehler wie bei `double`.
- Alle Abfragen mit Benutzereingaben verwenden `PreparedStatement`. Das schützt vor SQL-Injection.
- Datenbankressourcen werden mit try-with-resources geschlossen.
- Das Datenbank-Passwort steht nicht im Code. Es wird aus einer Umgebungsvariable gelesen.

## Installation und Start

**Voraussetzungen:** Java 17 oder neuer, PostgreSQL

Der Code liegt im Ordner `expense-tracker/`.

1. Eine Datenbank anlegen und darin das Schema ausführen:
   ```sql
   CREATE DATABASE expense_tracker;
   ```
   Danach in dieser Datenbank `expense-tracker/schema.sql` ausführen.
2. Den [PostgreSQL-JDBC-Treiber](https://jdbc.postgresql.org/download/) herunterladen und als `.jar` in den Ordner `expense-tracker/lib/` legen.
3. Das Datenbank-Passwort als Umgebungsvariable setzen:
   ```
   # Windows (PowerShell)
   $env:DB_PASSWORD="dein_passwort"

   # macOS / Linux
   export DB_PASSWORD=dein_passwort
   ```
4. Kompilieren und starten:
   ```
   cd expense-tracker
   javac -cp "lib/*" -d out src/*.java
   java -cp "out;lib/*" ExpenseApp      # Windows
   java -cp "out:lib/*" ExpenseApp      # macOS / Linux
   ```

## Mögliche Erweiterungen

- Ausgaben bearbeiten (UPDATE)
- Build mit Maven statt manuellem Classpath
- Unit-Tests mit JUnit
