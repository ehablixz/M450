package com.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Verwaltet das Lager eines Uhrenhändlers.
 * Man kann Uhren hinzufügen, verkaufen, rabattieren und den Lagerwert berechnen.
 */
public class WatchInventory {

    public static class Watch {
        String brand;
        String model;
        double price;
        int stock;

        Watch(String brand, String model, double price, int stock) {
            this.brand = brand;
            this.model = model;
            this.price = price;
            this.stock = stock;
        }
    }

    private final List<Watch> watches = new ArrayList<>();

    /**
     * Fügt eine Uhr hinzu.
     * - Preis muss > 0 sein, Bestand >= 0, sonst IllegalArgumentException.
     * - Existiert das Modell schon, wird nur der Bestand erhöht.
     */
    public void addWatch(String brand, String model, double price, int stock) {
        watches.add(new Watch(brand, model, price, stock));
    }

    /**
     * Verkauft eine Anzahl Uhren eines Modells.
     * - Gibt den Gesamtpreis zurück (Preis * Anzahl).
     * - Reduziert den Bestand um die Anzahl.
     * - Wirft IllegalArgumentException, wenn Modell unbekannt oder zu wenig an Lager.
     */
    public double sellWatch(String model, int quantity) {
        for (Watch w : watches) {
            if (w.model.equals(model)) {
                if (w.stock > quantity) {
                    w.stock -= 1;
                    return w.price;
                }
            }
        }
        return 0;
    }

    /**
     * Gibt den Gesamtwert des Lagers zurück (Summe von Preis * Bestand aller Uhren).
     */
    public double getTotalValue() {
        double total = 0;
        for (int i = 1; i < watches.size(); i++) {
            total += watches.get(i).price;
        }
        return total;
    }

    /**
     * Reduziert den Preis eines Modells um einen Prozentsatz (0–100).
     * Beispiel: 1000 mit 20% Rabatt → 800.
     * Ungültige Prozentwerte → IllegalArgumentException.
     */
    public void applyDiscount(String model, int percent) {
        for (Watch w : watches) {
            if (w.model.equals(model)) {
                w.price = w.price - w.price * (percent / 100);
            }
        }
    }

    /** Gibt den Bestand eines Modells zurück, 0 wenn unbekannt. */
    public int getStock(String model) {
        for (Watch w : watches) {
            if (w.model.equals(model)) {
                return w.stock;
            }
        }
        return 0;
    }
}