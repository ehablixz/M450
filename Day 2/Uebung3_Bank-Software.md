# Übung 3 – Teststrategie Bank-Software

Getestet wurde das Maven-Projekt [`bank-software-mvn`](bank-software-mvn/) (Konsolen-App, Java 21).

**Starten:**

```bash
cd bank-software-mvn
mvn compile exec:java -Dexec.mainClass=ch.tbz.bank.software.Main
```

(oder in der IDE `Main.java` ausführen)

Beim Start werden 5 Konten angelegt:

| Nr. | Nachname    | Währung | Startsaldo   |
|-----|-------------|---------|--------------|
| 1   | Rockefeller | USD     | 1'500.00     |
| 2   | Gates       | EUR     | 2'000.00     |
| 3   | Musk        | CHF     | 23'500.00    |
| 4   | Bezos       | EUR     | 100.50       |
| 5   | Branson     | USD     | 1'500'000.00 |

---

## 1. Black-Box Testfälle

Testfälle, die ein Benutzer ohne Kenntnis des Codes über die Konsole durchführen kann.
Alle Testfälle (ausser B38) wurden tatsächlich ausgeführt, die Spalte *Effektives Resultat* zeigt das beobachtete Verhalten.

### Hauptmenü

| ID  | Beschreibung | Eingabe / Schritte | Erwartetes Resultat | Effektives Resultat | Status | Mögliche Ursache |
|-----|--------------|--------------------|---------------------|---------------------|--------|------------------|
| B01 | Alle Konten anzeigen | `a` | Liste der 5 Konten mit Nr., Name, Währung | Liste wird korrekt angezeigt | OK | – |
| B02 | Bestehendes Konto wählen | `3` | Details von Konto 3 (Musk, 23500.00 CHF), Kontomenü erscheint | Wie erwartet | OK | – |
| B03 | Nicht existierendes Konto wählen | `99` | Fehlermeldung, zurück ins Hauptmenü | "Ein Konto mit dieser Nummer ist nicht vorhanden!" | OK | – |
| B04 | Ungültige Eingabe | `xyz` | Fehlermeldung mit den gültigen Optionen | Meldung nennt `"u"` als Option, die es nicht gibt (richtig wäre `"w"`) | Fehler | Tippfehler in der Fehlermeldung |
| B05 | Ganzes Wort statt Buchstabe | `exit` | Fehlermeldung "Ungültige Eingabe" | Es wird ein **neues Konto erstellt**, weil nur der erste Buchstabe (`e`) ausgewertet wird | Fehler | Nur `substring(0,1)` wird geprüft |
| B06 | Leere Eingabe | Enter | Fehlermeldung | Fehlermeldung | OK | – |
| B07 | Programm beenden | `q` | "Auf Wiedersehen!", Programm endet | Wie erwartet | OK | – |

### Konto erstellen

| ID  | Beschreibung | Eingabe / Schritte | Erwartetes Resultat | Effektives Resultat | Status | Mögliche Ursache |
|-----|--------------|--------------------|---------------------|---------------------|--------|------------------|
| B08 | Konto mit gültigen Daten | `e` → `Muster` → `CHF` | Neues Konto Nr. 6, Saldo 0.00 CHF | Wie erwartet | OK | – |
| B09 | Währung in Kleinbuchstaben | `e` → `Muster` → `chf` | Wird als CHF akzeptiert | Wie erwartet | OK | – |
| B10 | Unbekannte Währung | `e` → `Muster` → `GBP` | Fehlermeldung, erneute Eingabe | Konto wird still als **USD** angelegt (nur Hinweis) | Fehler | `default`-Zweig setzt USD statt neu zu fragen |
| B11 | Leerer Nachname | `e` → Enter → `CHF` | Fehlermeldung, Name ist Pflicht | Konto ohne Namen wird erstellt (`Nr. 6:  (USD)`) | Fehler | Keine Validierung des Namens |

### Einzahlen / Abheben

| ID  | Beschreibung | Eingabe / Schritte | Erwartetes Resultat | Effektives Resultat | Status | Mögliche Ursache |
|-----|--------------|--------------------|---------------------|---------------------|--------|------------------|
| B12 | Gültige Einzahlung | Konto `1` → `e` → `10.5` | Saldo 1510.50 USD | Wie erwartet | OK | – |
| B13 | Text als Betrag | Konto `1` → `e` → `abc` | Fehlermeldung, erneute Eingabe | "Ungültige Eingabe, bitte nochmals!" | OK | – |
| B14 | Komma als Dezimaltrennzeichen | Konto `1` → `e` → `10,5` | Wird als 10.50 akzeptiert (CH-Format) | Wird als ungültig abgelehnt | Fehler (gering) | `Double.parseDouble` kennt nur `.` |
| B15 | **Negative Einzahlung** | Konto `1` → `e` → `-500` | Fehlermeldung | Saldo sinkt auf 1000.00 USD | **Fehler** | Keine Prüfung `amount > 0` |
| B16 | Einzahlung `NaN` | Konto `1` → `e` → `NaN` | Fehlermeldung | Saldo ist danach `NaN USD`, Konto unbrauchbar | **Fehler** | `parseDouble` akzeptiert `NaN`/`Infinity` |
| B17 | Gültige Abhebung | Konto `1` → `a` → `100` | Saldo 1400.00 USD | Wie erwartet | OK | – |
| B18 | Grenzwert: genau ganzer Saldo | Konto `1` → `a` → `1500` | Saldo 0.00 USD | Wie erwartet | OK | – |
| B19 | Abhebung grösser als Saldo | Konto `1` → `a` → `2000` | Fehlermeldung, Abbruch möglich | Meldung "Kontostand zu niedrig", danach **Endlosschleife** bis ein gültiger Betrag kommt, kein Abbrechen möglich | Fehler (Usability) | `continue` ohne Abbruch-Option |
| B20 | **Negative Abhebung** | Konto `1` → `a` → `-500` | Fehlermeldung | Saldo **steigt** auf 2000.00 USD | **Fehler** | Keine Prüfung `amount > 0` |
| B21 | Kontostand abfragen | Konto `3` → `k` | "Aktueller Kontostand: 23500.00 CHF" | Wie erwartet | OK | – |

### Überweisen

| ID  | Beschreibung | Eingabe / Schritte | Erwartetes Resultat | Effektives Resultat | Status | Mögliche Ursache |
|-----|--------------|--------------------|---------------------|---------------------|--------|------------------|
| B22 | Überweisung USD → CHF | Konto `1` → `ü` → `3` → `100` | Konto 1: 1400 USD, Konto 3: +100 USD in CHF umgerechnet | Konto 1: 1400 USD, Konto 3: 23611 CHF (Kurs 1.11). Laut API (B36) ist 1 CHF = 1.19 USD, also 1 USD ≈ 0.84 CHF → korrekt wären ca. +84 CHF | Fehler | Fixe Kurse im Code sind vertauscht (USD→CHF 1.11 statt ≈ 0.84, CHF→USD 0.9 statt ≈ 1.19) |
| B23 | Überweisung EUR → CHF | Konto `2` → `ü` → `3` → `100` | Betrag wird umgerechnet | "Es wurde keine Umrechnung vorgenommen", 100 EUR werden 1:1 als 100 CHF gutgeschrieben | **Fehler** | Nur 3 von 6 Währungspaaren implementiert |
| B24 | Überweisung auf eigenes Konto | Konto `1` → `ü` → `1` | Fehlermeldung | "Bitte ein anderes Konto … auswählen!" | OK | – |
| B25 | Überweisung auf nicht existierendes Konto | Konto `1` → `ü` → `99` | Fehlermeldung | "Ein Konto mit dieser Nummer ist nicht vorhanden!" | OK | – |
| B26 | Text als Kontonummer | Konto `1` → `ü` → `abc` | Fehlermeldung, erneute Eingabe | "Ungültige Eingabe ! Bitte eine Zahl eingeben!" | OK | – |
| B27 | **Negative Überweisung** | Konto `1` → `ü` → `3` → `-1000` | Fehlermeldung | Konto 1 steigt auf 2500 USD, Konto 3 sinkt auf 22390 CHF – man kann **Geld von fremden Konten abziehen** | **Fehler (kritisch)** | Keine Prüfung `amount > 0` |
| B28 | Überweisung grösser als Saldo | Konto `4` → `ü` → `3` → `500` | Fehlermeldung, Abbruch möglich | Meldung, danach Endlosschleife ohne Abbruch (wie B19) | Fehler (Usability) | wie B19 |

### Konto löschen / wechseln / beenden

| ID  | Beschreibung | Eingabe / Schritte | Erwartetes Resultat | Effektives Resultat | Status | Mögliche Ursache |
|-----|--------------|--------------------|---------------------|---------------------|--------|------------------|
| B29 | Konto löschen mit Bestätigung | Konto `1` → `l` → `j` | Konto 1 gelöscht, nicht mehr in Liste (`a`) | Wie erwartet | OK | – |
| B30 | Löschen abbrechen | Konto `1` → `l` → `n` | "Aktion abgebrochen", Konto bleibt | Wie erwartet | OK | – |
| B31 | Gelöschtes Konto wählen | nach B29: `1` | Fehlermeldung | "Ein Konto mit dieser Nummer ist nicht vorhanden!" | OK | – |
| B32 | **Leere Bestätigung beim Löschen** | Konto `1` → `l` → Enter | Fehlermeldung oder Abbruch | **Absturz**: `StringIndexOutOfBoundsException` | **Fehler** | `substring(0,1)` auf leeren String |
| B33 | **Leere Eingabe im Kontomenü** | Konto `1` → Enter | Fehlermeldung | **Absturz**: `StringIndexOutOfBoundsException` | **Fehler** | `substring(0,1)` auf leeren String |
| B34 | Konto wechseln | Konto `1` → `w` | Zurück ins Hauptmenü | Wie erwartet | OK | – |
| B35 | Beenden im Kontomenü | Konto `1` → `Q` | Programm endet | Endet (auch `Quatsch` beendet das Programm, da nur 1. Buchstabe zählt) | OK | – |

### Wechselkurs abfragen

| ID  | Beschreibung | Eingabe / Schritte | Erwartetes Resultat | Effektives Resultat | Status | Mögliche Ursache |
|-----|--------------|--------------------|---------------------|---------------------|--------|------------------|
| B36 | Gültiges Währungspaar | `w` → `CHF USD` | "1 CHF = x USD" | API antwortet mit `200 OK`, `"success": true`, `"result": 1.189492` (am 01.12.2026) → "1 CHF = 1.189492 USD" | OK | – |
| B37 | Unbekannte Währung | `w` → `GBP USD` | Fehlermeldung, erneute Eingabe | "Ungültige Eingabe oder unbekannte Währung !" | OK | – |
| B38 | API liefert Fehler-JSON (z. B. ungültiger Key) | `w` → `CHF USD` | Verständliche Fehlermeldung | Nicht reproduzierbar, da der API-Key gültig ist. Laut Code würde **gar nichts** ausgegeben, weil `result` fehlt und 0.0 bleibt | Nicht prüfbar (aus Code abgeleitet) | Antwort-Status (`success`) wird nicht geprüft |

> **Hinweis zu B36/B38:** Der API-Aufruf wurde zusätzlich direkt mit `curl` geprüft (gleiche URL und gleicher `apikey`-Header wie im Code).
> Der im Code hinterlegte Key ist gültig (Limit: 250 Abfragen pro Monat). B38 tritt erst auf, wenn der Key ungültig wird oder das Limit erreicht ist.

### Zusammenfassung

| Status | Anzahl |
|--------|--------|
| OK | 22 |
| Fehler | 15 |
| Nicht prüfbar | 1 |

Die wichtigsten gefundenen Fehler:
1. **Negative Beträge** werden bei Einzahlen, Abheben und Überweisen akzeptiert (B15, B20, B27) → man kann Geld erzeugen oder anderen Kunden Geld abziehen.
2. **Absturz bei leerer Eingabe** im Kontomenü und bei der Lösch-Bestätigung (B32, B33).
3. **Falsche bzw. fehlende Währungsumrechnung:** USD ↔ CHF mit vertauschten Kursen (B22), keine Umrechnung für EUR → CHF, EUR → USD und CHF → EUR (B23).

---

## 2. White-Box Testfälle

Methoden, die sich für White-Box-Tests (z. B. mit JUnit) eignen. Ziel ist es, jeden Zweig (`if`/`switch`) mindestens einmal zu durchlaufen (Zweigabdeckung).

### Gut testbar (keine Konsolen-Ein-/Ausgabe)

| Klasse | Methode | Was wird geprüft (Zweige) | Beispiel-Testfälle |
|--------|---------|---------------------------|--------------------|
| `Account` | `Account(...)` (Konstruktor) | ID wird fortlaufend vergeben | 2 Konten erstellen → `id2 == id1 + 1` |
| `Account` | `deposit(double)` | Saldo wird erhöht | 100 + 50 → 150; Grenzfall 0; negativer Betrag (deckt Fehler B15 auf) |
| `Account` | `withdraw(double)` | Zweig `amount > balance` → `false`; sonst `true` und Saldo sinkt | Saldo 100: abheben 50 → `true`, 50; abheben 100 → `true`, 0 (Grenzwert); abheben 100.01 → `false`, Saldo unverändert; abheben -10 → sollte `false` sein |
| `Account` | `pseudoDeleteAccount()` | Alle Felder werden zurückgesetzt | Nach Aufruf: Name `null`, Saldo 0, ID 0 |
| `Bank` | `createAccount(...)` | Konto wird erstellt und in Liste aufgenommen | `getNumberOfAccounts()` steigt um 1, `getAccount(id)` liefert das Konto |
| `Bank` | `getAccount(int)` | Zweig gefunden / nicht gefunden | Existierende ID → Konto; ID 99 → `null`; ID 0 → `null` |
| `Bank` | `deleteAccount(Account)` | Konto wird aus Liste entfernt | Danach `getAccount(id) == null`, Anzahl sinkt |
| `Bank` | `getNumberOfAccounts()` | Anzahl stimmt | Leere Bank → 0; nach 3× erstellen → 3 |
| `Counter` | `convertCurrency(...)` (private) | 3 implementierte Paare + `default`-Zweig | USD→CHF 100 → 111; USD→EUR 100 → 91; CHF→USD 100 → 90; EUR→CHF → unverändert (deckt Fehler B23 auf); gleiche Währung → unverändert |

### Nur mit Umbau / Mocking testbar

| Klasse | Methode | Problem beim Testen | Was man testen würde |
|--------|---------|---------------------|----------------------|
| `Counter` | `chooseAccount()` | Liest direkt von `System.in` | Alle `switch`-Zweige (`a`, `e`, `w`, `q`, Zahl, ungültig) |
| `Counter` | `editAccount(int)` | Liest von `System.in` | Alle Aktionen, leere Eingabe (B33) |
| `Counter` | `transfer(...)` / `transferAmount(...)` | Liest von `System.in` | Zielkonto = Quellkonto, `null`, zu wenig Saldo, Umrechnung ja/nein |
| `Counter` | `withdraw(...)` / `deposit(...)` (private) | Liest von `System.in` | Gültig, ungültig (Text), zu hoch, negativ |
| `Counter` | `getConfirmation()` | Liest von `System.in` | `j`, `J`, `n`, leer (B32) |
| `Counter` | `createAccount()` | Liest von `System.in` | Gültige / ungültige / unbekannte Währung |
| `ExchangeRateOkhttp` | `getExchangeRate(...)` | Macht echten HTTP-Request | Mit Mock-Server (z. B. OkHttp `MockWebServer`): erfolgreiche Antwort, Fehler-JSON, Timeout |

Um diese Methoden testen zu können, müsste man z. B. den `Scanner` bzw. einen `InputStream` über den Konstruktor
übergeben (Dependency Injection) oder die Logik von der Ein-/Ausgabe trennen (siehe Verbesserungen).

---

## 3. Verbesserungen / Best Practices

| # | Problem im Code | Verbesserung |
|---|-----------------|--------------|
| 1 | Negative Beträge, `NaN` und `Infinity` werden akzeptiert | In `Account.deposit/withdraw` prüfen: `amount > 0` und `Double.isFinite(amount)`, sonst `IllegalArgumentException` |
| 2 | `input.substring(0,1)` stürzt bei leerer Eingabe ab | Vorher `input.isEmpty()` prüfen; ganze Eingabe vergleichen statt nur erstes Zeichen (`exit` ≠ `e`) |
| 3 | Geld wird als `double` gespeichert (Rundungsfehler, z. B. `0.1 + 0.2 != 0.3`) | `BigDecimal` oder Beträge in Rappen als `long` speichern |
| 4 | Logik und Konsolen-Ein-/Ausgabe sind vermischt (`Counter`, `Bank.print...`) → schwer testbar | Trennung in Service-Schicht (Logik) und UI-Schicht; `Scanner` per Konstruktor übergeben |
| 5 | **API-Key ist im Quellcode hart codiert** (`ExchangeRateOkhttp`) | Key aus Umgebungsvariable oder Konfigurationsdatei lesen, nie ins Repository committen |
| 6 | Fixe, teilweise fehlende und vertauschte Wechselkurse in `convertCurrency` (USD→CHF 1.11, real ≈ 0.84) | Kurse aus `ExchangeRateOkhttp` verwenden oder vollständige Kurstabelle (`Map`) für alle Paare |
| 7 | Fehlerbehandlung mit `catch (Exception e)` und `instanceof` | Spezifische Exceptions fangen (`NumberFormatException`, `AccountException`); `NoSuchElementException` (Ctrl+D) führt aktuell zu einer Endlosschleife |
| 8 | Endlosschleifen ohne Abbruch bei zu hohem Betrag | Option zum Abbrechen anbieten (z. B. leere Eingabe = zurück) |
| 9 | Unbekannte Währung wird still zu USD | Erneut nachfragen statt Default; `Currency.valueOf()` verwenden statt `switch` |
| 10 | Tippfehler `AccountExeption`, Fehlermeldung nennt `"u"` statt `"w"` | Umbenennen in `AccountException`, Meldung korrigieren |
| 11 | `AccountExeption` und `Rate` sind nicht-statische innere Klassen | Als `static` oder eigene Klassen deklarieren |
| 12 | `Account.counter` ist `static` und package-sichtbar, IDs nicht thread-safe | `private static`, ggf. `AtomicInteger`; ID-Vergabe in `Bank` statt in `Account` |
| 13 | `Bank.getAccount` mit for-Schleife (Todo im Code) | `accounts.stream().filter(a -> a.getId() == nr).findFirst()` → `Optional<Account>` statt `null` |
| 14 | HTTP-Response wird nicht geschlossen und Status nicht geprüft | `try-with-resources` für `Response`, `response.isSuccessful()` und `success`-Feld prüfen |
| 15 | Toter / auskommentierter Code (`pseudoDeleteAccount`, Kommentare in `deleteAccount`) | Entfernen |
| 16 | Gemischte Sprachen (Code Englisch, Ausgaben Deutsch, Kommentare beides) | Einheitlich halten, Texte ggf. in Ressourcendatei auslagern |
| 17 | `pom.xml` verwendet eine Alpha-Version von OkHttp (`5.0.0-alpha.11`) und alte Gson-Version (`2.8.2`) | Stabile, aktuelle Versionen verwenden |
| 18 | Keine Unit Tests vorhanden | JUnit 5 im `pom.xml` ergänzen und Tests für `Account` und `Bank` schreiben |
