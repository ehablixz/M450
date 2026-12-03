# Übung 3 – Testfälle Bank-Software

Die Applikation ist eine Konsolen-App, die einen Bankschalter simuliert. Beim Start werden 5 Konten angelegt:

| Nr. | Nachname    | Währung | Startsaldo   |
|-----|-------------|---------|--------------|
| 1   | Rockefeller | USD     | 1'500.00     |
| 2   | Gates       | EUR     | 2'000.00     |
| 3   | Musk        | CHF     | 23'500.00    |
| 4   | Bezos       | EUR     | 100.50       |
| 5   | Branson     | USD     | 1'500'000.00 |

Die Testfälle unten gehen jeweils von diesem Startzustand aus. Die Spalten "Effektives Resultat" und "Status" stammen aus
einem echten Durchlauf der App (Java 27; der Wechselkurs-Service wurde dabei durch einen Stub ersetzt, weil der
API-Aufruf einen externen Dienst braucht).

---

## 1. Black-Box Testfälle

### Hauptmenü

| ID | Beschreibung | Eingabe | Erwartetes Resultat | Effektives Resultat | Status |
|----|--------------|---------|---------------------|---------------------|--------|
| B1 | Programm startet | App starten | Begrüssung "Willkommen am Schalter 1!" und Hauptmenü | wie erwartet | OK |
| B2 | Alle Konten anzeigen | `a` | Liste mit Konten 1–5 (Nr., Name, Währung) | wie erwartet | OK |
| B3 | Bestehendes Konto wählen | `3` | Kontodetails von Musk, danach Kontomenü | wie erwartet | OK |
| B4 | Nicht existierendes Konto wählen | `99` | Meldung "Ein Konto mit dieser Nummer ist nicht vorhanden!" | wie erwartet | OK |
| B5 | Ungültige Eingabe | `x` | Fehlermeldung, Menü erscheint erneut | Fehlermeldung nennt Option `"u"`, die es nicht gibt (sollte `"w"` sein) | Fehler |
| B6 | Ungültige Eingabe, die ein gültiges Zeichen enthält | `hallo` | Fehlermeldung | Keine Meldung, Menü erscheint einfach wieder | Fehler |
| B7 | Konto erstellen | `e`, `Muster`, `CHF` | Neues Konto Nr. 6, Saldo 0.00 CHF | wie erwartet | OK |
| B8 | Konto mit unbekannter Währung erstellen | `e`, `Test`, `GBP` | Fehlermeldung, Währung nochmals abfragen | Konto wird still in USD erstellt (nur ein Hinweis) | Fragwürdig |
| B9 | Konto mit leerem Namen erstellen | `e`, *(leer)*, `CHF` | Fehlermeldung "Name darf nicht leer sein" | Konto ohne Namen wird erstellt | Fehler |
| B10 | Wechselkurs abfragen | `w`, `CHF USD` | Ausgabe "1 CHF = x USD" | hängt vom externen API ab | – |
| B11 | Wechselkurs mit ungültiger Währung | `w`, `CHF GBP` | Meldung "Ungültige Eingabe oder unbekannte Währung", erneute Abfrage | wie erwartet, aber es gibt keine Möglichkeit abzubrechen (auch `q` wird als Währung interpretiert) | Fragwürdig |
| B12 | Programm beenden | `q` | "Auf Wiedersehen!", Programm endet | wie erwartet | OK |

### Kontomenü (Konto ist gewählt)

| ID | Beschreibung | Eingabe | Erwartetes Resultat | Effektives Resultat | Status |
|----|--------------|---------|---------------------|---------------------|--------|
| B13 | Einzahlen | Konto `1`, `e`, `500` | Saldo 2'000.00 USD | wie erwartet | OK |
| B14 | Einzahlen mit Dezimalbetrag | Konto `1`, `e`, `0.05` | Saldo 1'500.05 USD | wie erwartet | OK |
| B15 | Einzahlen mit Text | Konto `1`, `e`, `abc` | "Ungültige Eingabe, bitte nochmals!" | wie erwartet | OK |
| B16 | Negativen Betrag einzahlen | Konto `1`, `e`, `-500` | Fehlermeldung, Betrag muss > 0 sein | Saldo sinkt auf 1'000.00 USD | Fehler |
| B17 | Unendlichen Betrag einzahlen | Konto `1`, `e`, `Infinity` | Fehlermeldung | Saldo wird `Infinity USD` | Fehler |
| B18 | Abheben innerhalb des Saldos | Konto `4`, `a`, `50` | Saldo 50.50 EUR | wie erwartet | OK |
| B19 | Gesamten Saldo abheben (Grenzwert) | Konto `4`, `a`, `100.50` | Saldo 0.00 EUR | wie erwartet | OK |
| B20 | Mehr abheben als vorhanden | Konto `4`, `a`, `500` | Meldung "Kontostand zu niedrig" | Meldung erscheint, aber man kann den Vorgang nicht abbrechen (nur mit gültigem Betrag) | Fragwürdig |
| B21 | Negativen Betrag abheben | Konto `1`, `a`, `-500` | Fehlermeldung | Saldo steigt auf 2'000.00 USD | Fehler |
| B22 | Kontostand abfragen | Konto `3`, `k` | "Aktueller Kontostand: 23500.00 CHF" | wie erwartet | OK |
| B23 | Überweisung gleiche Währung | Konto `1`, `ü`, `5`, `100` | Konto 1: 1'400 USD, Konto 5: 1'500'100 USD | wie erwartet | OK |
| B24 | Überweisung USD → CHF | Konto `1`, `ü`, `3`, `100` | Konto 3 erhält umgerechneten Betrag (CHF) | Konto 3 erhält 111 CHF (fixer Kurs 1.11) | OK |
| B25 | Überweisung EUR → CHF | Konto `2`, `ü`, `3`, `100` | Konto 3 erhält umgerechneten Betrag | "Es wurde keine Umrechnung vorgenommen", 100 EUR werden zu 100 CHF | Fehler |
| B26 | Überweisung auf eigenes Konto | Konto `1`, `ü`, `1` | Meldung "Bitte ein anderes Konto … auswählen" | wie erwartet | OK |
| B27 | Überweisung auf nicht existierendes Konto | Konto `1`, `ü`, `99` | Meldung "Konto nicht vorhanden" | wie erwartet | OK |
| B28 | Überweisung mit zu hohem Betrag | Konto `4`, `ü`, `2`, `1000` | Meldung "Kontostand zu niedrig" | wie erwartet (kein Abbruch möglich, siehe B20) | OK |
| B29 | Konto löschen, bestätigen | Konto `4`, `l`, `j` | "Konto mit Nummer 4 wurde gelöscht", Konto fehlt in Liste | wie erwartet | OK |
| B30 | Konto löschen, abbrechen | Konto `4`, `l`, `n` | "Aktion abgebrochen", Konto bleibt bestehen | wie erwartet | OK |
| B31 | Gelöschtes Konto wieder wählen | nach B29: `4` | "Konto nicht vorhanden" | wie erwartet | OK |
| B32 | Konto wechseln | Konto `1`, `w` | Zurück ins Hauptmenü | wie erwartet | OK |
| B33 | Ungültige Aktion | Konto `1`, `x` | "Ungültige Eingabe: Bitte eine der Aktionen auswählen!" | wie erwartet | OK |
| B34 | Leere Eingabe als Aktion | Konto `1`, *(Enter)* | Fehlermeldung, erneute Abfrage | **Absturz:** `StringIndexOutOfBoundsException` | Fehler |
| B35 | Leere Eingabe bei Lösch-Bestätigung | Konto `1`, `l`, *(Enter)* | Als "nein" behandeln | **Absturz:** `StringIndexOutOfBoundsException` | Fehler |
| B36 | Beenden aus dem Kontomenü | Konto `1`, `q` | "Auf Wiedersehen!", Programm endet | wie erwartet | OK |

---

## 2. Methoden für White-Box Tests

Gute Kandidaten sind Methoden mit Verzweigungen und klaren Ein-/Ausgaben, die ohne Konsole testbar sind:

| Klasse | Methode | Was testen (Pfade / Zweige) |
|--------|---------|-----------------------------|
| `Account` | `Account(...)` (Konstruktor) | IDs werden fortlaufend vergeben (statischer `counter`) |
| `Account` | `deposit(double)` | Saldo steigt um den Betrag; Verhalten bei 0, negativen Werten, `NaN` |
| `Account` | `withdraw(double)` | Zweig `amount > balance` → `false`, Saldo unverändert; Zweig sonst → `true`, Saldo sinkt; Grenzwert `amount == balance` |
| `Account` | `getBalance()`, `getId()`, ... | Getter liefern die gesetzten Werte |
| `Bank` | `createAccount(...)` | Konto wird hinzugefügt, `getNumberOfAccounts()` steigt |
| `Bank` | `getAccount(int)` | Konto gefunden → Objekt; nicht gefunden → `null`; nach Löschen → `null` |
| `Bank` | `deleteAccount(Account)` | Konto ist danach nicht mehr in der Liste, Anzahl sinkt |
| `Bank` | `printAccountDetails(Account)` | Zweig "Konto existiert" vs. "Konto existiert nicht mehr" (Ausgabe über umgeleitetes `System.out` prüfen) |
| `Bank` | `printOtherAccounts(Account)` | Das übergebene Konto erscheint nicht in der Ausgabe |
| `Counter` | `convertCurrency(...)` (private) | Alle 3 implementierten Zweige (USD→CHF, USD→EUR, CHF→USD) + Default-Zweig für die übrigen Paare. Müsste dafür `package-private` oder in eine eigene Klasse ausgelagert werden |
| `Counter` | `transferAmount(Account, Account)` | Zweige: Saldo zu niedrig / gleiche Währung / andere Währung. Testbar, wenn der `Scanner` injiziert wird |
| `Counter` | `chooseAccount()`, `editAccount()` | Regex- und `switch`-Zweige mit simuliertem `System.in` (z. B. `ByteArrayInputStream`) |
| `ExchangeRateOkhttp` | `getExchangeRate(...)` | Erfolgsfall und Fehlerfall (→ `0.0`), mit gemocktem HTTP-Client (z. B. OkHttp `MockWebServer`) |

---

## 3. Verbesserungen / Best Practices

**Fehler / Robustheit**

- **Negative Beträge und `NaN`/`Infinity`** in `deposit` und `withdraw` ablehnen (B16, B17, B21). Die Prüfung gehört in die
  Klasse `Account`, nicht nur ins UI.
- **Leere Eingaben abfangen:** `substring(0,1)` stürzt bei leerem String ab (B34, B35). Vorher `isEmpty()` prüfen.
- **`convertCurrency` vervollständigen:** Nur 3 von 6 Währungspaaren werden umgerechnet, bei den anderen wird 1:1 überwiesen
  (B25). Besser: Kurstabelle (`Map`) oder den Wechselkurs-Service verwenden.
- **Regex im Hauptmenü** verwendet `find()` ohne Anker. Damit wird z. B. `hallo` akzeptiert und dann still ignoriert (B6).
  Besser `matches()` mit `^(\d+|[aewq])$`.
- Die Fehlermeldung im Hauptmenü nennt `"u"` statt `"w"` (B5).
- Bei zu hohem Betrag sollte man **abbrechen können**, statt in einer Endlosschleife zu stecken (B20).
- Unbekannte Währung nicht still auf USD setzen, sondern erneut nachfragen (B8). Leere Namen ablehnen (B9).

**Code-Qualität**

- **`double` für Geldbeträge vermeiden** → `BigDecimal` (oder Rappen als `long`), sonst entstehen Rundungsfehler.
- **API-Key nicht im Code** (`ExchangeRateOkhttp`): gehört in eine Umgebungsvariable oder Konfigurationsdatei, sonst landet er
  im Git-Repository.
- **Logik und Ein-/Ausgabe trennen:** `Counter` mischt Benutzereingaben, Validierung und Geschäftslogik. Wenn die Logik in
  einer eigenen Klasse (z. B. `BankService`) liegt und der `Scanner` per Konstruktor übergeben wird, lässt sie sich mit
  Unit-Tests prüfen.
- **Keine generischen `catch (Exception e)` mit `instanceof`**, sondern gezielt `catch (NumberFormatException e)` usw. Der
  Zweig mit `InputMismatchException` kann nie eintreten (`nextLine()` wirft sie nicht) und ist toter Code.
- **Tippfehler im Klassennamen:** `AccountExeption` → `AccountException`. Als eigene (nicht innere) Klasse definieren.
- **Ungenutzten / auskommentierten Code entfernen** (`pseudoDeleteAccount`, Kommentare in `deleteAccount`).
- `getAccount` kann mit Streams vereinfacht werden (das TODO im Code):
  `accounts.stream().filter(a -> a.getId() == nr).findFirst()` und ein `Optional<Account>` statt `null` zurückgeben.
- **Statische Zähler** (`Account.counter`, `Counter.counterId`) erschweren Tests, weil sie zwischen Tests nicht
  zurückgesetzt werden. Die Bank sollte die IDs vergeben.
- `Response` in `ExchangeRateOkhttp` mit try-with-resources schliessen. Das Feld `success` der API-Antwort prüfen.
- Die Konsolen-Ausgaben sind teils Deutsch, die Kommentare Englisch. Eine einheitliche Sprache wäre besser.
- **Unit-Tests ergänzen** (JUnit 5 im `pom.xml`). `src/test/java` ist aktuell leer.
