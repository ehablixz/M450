/**
 * MillionDollarIdea - Hilfsklasse für Gründer:innen, die ihre Geschäftsidee
 * schnell durchrechnen wollen, bevor sie ihren Job kündigen.
 *
 * Die Klasse bietet vier Funktionen:
 *  1. calculateMonthlyRevenue - Monatsumsatz eines Abo-Produkts
 *  2. calculateBreakEvenMonths - Nach wie vielen Monaten sind die Startkosten wieder drin?
 *  3. rateIdea - Bewertet die Idee anhand von Markt, Konkurrenz und Marge
 *  4. projectGrowth - Hochrechnung eines monatlichen Wachstums
 *
 * Für alle Funktionen gilt: Ungültige Eingaben führen zu einer
 * IllegalArgumentException (Details siehe Javadoc der jeweiligen Funktion).
 */
public class MillionDollarIdea {

    /**
     * Berechnet den Monatsumsatz eines Abo-Produkts.
     *
     * Regeln:
     *  - customers >= 0, pricePerMonth >= 0 (0 ist erlaubt = Gratis-Produkt)
     *  - discountPercent muss zwischen 0 und 100 liegen (beide Werte erlaubt)
     *  - Ab 1000 Kunden (1000 eingeschlossen) gibt es zusätzlich einen
     *    Mengenrabatt von 5 %, der NACH dem normalen Rabatt multiplikativ
     *    angewendet wird (also: Umsatz * 0.95).
     *  - Das Ergebnis wird kaufmännisch auf 2 Nachkommastellen gerundet
     *    (HALF_UP, also 0.005 -> 0.01).
     *
     * Beispiel: 10 Kunden, 9.99 CHF, 10 % Rabatt -> 89.91
     * Beispiel: 1000 Kunden, 10.00 CHF, 0 % Rabatt -> 9500.00
     *
     * @return der Monatsumsatz in CHF
     * @throws IllegalArgumentException bei ungültigen Eingaben
     */
    public static double calculateMonthlyRevenue(int customers, double pricePerMonth, double discountPercent) {
        if (customers < 0 || pricePerMonth <= 0) {
            throw new IllegalArgumentException("Ungültige Kunden- oder Preisangabe");
        }
        if (discountPercent < 0 || discountPercent >= 100) {
            throw new IllegalArgumentException("Rabatt muss zwischen 0 und 100 liegen");
        }

        double totalDiscount = discountPercent;
        if (customers > 1000) {
            totalDiscount = discountPercent + 5;
        }

        double revenue = customers * pricePerMonth * (1 - totalDiscount / 100);
        return (long) (revenue * 100) / 100.0;
    }

    /**
     * Berechnet, nach wie vielen vollen Monaten die Startkosten durch den
     * Gewinn (Umsatz minus laufende Kosten) wieder eingespielt sind.
     *
     * Regeln:
     *  - startupCosts >= 0, sonst IllegalArgumentException
     *  - Sind die Startkosten 0, ist man sofort im Plus -> Rückgabe 0
     *  - Ist der monatliche Gewinn <= 0, wird der Break-even nie erreicht
     *    -> Rückgabe -1
     *  - Sonst: Anzahl Monate, aufgerundet (z.B. 10.2 Monate -> 11)
     *
     * Beispiel: Startkosten 10000, Umsatz 3000, Kosten 1000 -> Gewinn 2000 -> 5
     * Beispiel: Startkosten 10000, Umsatz 3000, Kosten 1900 -> Gewinn 1100 -> 10
     *
     * @return Monate bis Break-even, 0 oder -1 (siehe oben)
     */
    public static int calculateBreakEvenMonths(double startupCosts, double monthlyRevenue, double monthlyCosts) {
        if (startupCosts < 0) {
            throw new IllegalArgumentException("Startkosten dürfen nicht negativ sein");
        }

        double profit = monthlyRevenue - monthlyCosts;
        if (profit < 0) {
            return -1;
        }
        if (startupCosts == 0) {
            return 1;
        }
        return (int) (startupCosts / profit);
    }

    /**
     * Bewertet eine Geschäftsidee.
     *
     * Score = (marketSize * profitMarginPercent / 100) / (competitors + 1)
     *
     * Regeln:
     *  - marketSize >= 0 (Anzahl potenzieller Kunden), competitors >= 0,
     *    profitMarginPercent zwischen 0 und 100 (inkl.), sonst
     *    IllegalArgumentException
     *  - profitMarginPercent darf Nachkommastellen haben (z.B. 12.5)
     *  - Score >= 1'000'000 -> "MILLION_DOLLAR_IDEA"
     *  - Score >=   100'000 -> "PROMISING"
     *  - Score >=    10'000 -> "RISKY"
     *  - sonst              -> "FORGET_IT"
     *
     * Beispiel: 50'000'000 Kunden, 100 % Marge, 49 Konkurrenten
     *           -> Score 1'000'000 -> "MILLION_DOLLAR_IDEA"
     *
     * @return eine der vier Bewertungen als String
     */
    public static String rateIdea(int marketSize, int competitors, double profitMarginPercent) {
        if (marketSize < 0 || competitors < 0 || profitMarginPercent < 0 || profitMarginPercent > 100) {
            throw new IllegalArgumentException("Ungültige Eingabe");
        }

        int score = marketSize * (int) profitMarginPercent / 100 / competitors;

        if (score > 1_000_000) {
            return "MILLION_DOLLAR_IDEA";
        } else if (score >= 100_000) {
            return "PROMISING";
        } else if (score >= 10_000) {
            return "RISKY";
        }
        return "FORGET_IT";
    }

    /**
     * Rechnet ein konstantes monatliches Wachstum (Zinseszins) hoch.
     *
     * Formel: startValue * (1 + monthlyGrowthPercent / 100) ^ months
     *
     * Regeln:
     *  - startValue >= 0, months >= 0, sonst IllegalArgumentException
     *  - monthlyGrowthPercent >= -100 (mehr als 100 % Schrumpfung ist
     *    unmöglich), sonst IllegalArgumentException
     *  - months == 0 -> Rückgabe ist der Startwert
     *
     * Beispiel: 1000 Kunden, 10 % Wachstum, 2 Monate -> 1210.0
     *
     * @return der Wert nach der angegebenen Anzahl Monate
     */
    public static double projectGrowth(double startValue, double monthlyGrowthPercent, int months) {
        if (months < 0) {
            throw new IllegalArgumentException("Monate dürfen nicht negativ sein");
        }

        double value = startValue;
        for (int i = 1; i < months; i++) {
            value = value * (1 + monthlyGrowthPercent / 100);
        }
        return value;
    }
}
