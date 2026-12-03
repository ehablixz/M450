package com.example;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

/**
 * Tests gegen die Spezifikation im Javadoc von {@link WatchInventory}.
 * Jeder Test prüft genau eine Regel, damit ein Fehlschlag direkt auf den Fehler zeigt.
 */
public class WatchInventoryTest {

    private static final double DELTA = 0.0001;

    private WatchInventory inventory;

    @Before
    public void setUp() {
        inventory = new WatchInventory();
    }

    // ---------- addWatch ----------

    @Test
    public void addWatch_newModel_storesStock() {
        inventory.addWatch("Rolex", "Submariner", 9000, 5);

        assertEquals(5, inventory.getStock("Submariner"));
    }

    @Test
    public void addWatch_zeroStock_isAllowed() {
        inventory.addWatch("Rolex", "Submariner", 9000, 0);

        assertEquals(0, inventory.getStock("Submariner"));
    }

    @Test
    public void addWatch_priceZero_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> inventory.addWatch("Rolex", "Submariner", 0, 5));
    }

    @Test
    public void addWatch_negativePrice_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> inventory.addWatch("Rolex", "Submariner", -1, 5));
    }

    @Test
    public void addWatch_negativeStock_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> inventory.addWatch("Rolex", "Submariner", 9000, -1));
    }

    @Test
    public void addWatch_existingModel_increasesStock() {
        inventory.addWatch("Rolex", "Submariner", 9000, 5);
        inventory.addWatch("Rolex", "Submariner", 9000, 3);

        assertEquals(8, inventory.getStock("Submariner"));
    }

    @Test
    public void addWatch_existingModel_doesNotCreateSecondEntry() {
        inventory.addWatch("Rolex", "Submariner", 1000, 2);
        inventory.addWatch("Rolex", "Submariner", 1000, 3);

        // Ein Eintrag mit Bestand 5 -> 5 * 1000
        assertEquals(5000, inventory.getTotalValue(), DELTA);
    }

    // ---------- sellWatch ----------

    @Test
    public void sellWatch_singleUnit_returnsPrice() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 5);

        assertEquals(6000, inventory.sellWatch("Speedmaster", 1), DELTA);
    }

    @Test
    public void sellWatch_multipleUnits_returnsPriceTimesQuantity() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 5);

        assertEquals(18000, inventory.sellWatch("Speedmaster", 3), DELTA);
    }

    @Test
    public void sellWatch_multipleUnits_reducesStockByQuantity() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 5);

        inventory.sellWatch("Speedmaster", 3);

        assertEquals(2, inventory.getStock("Speedmaster"));
    }

    @Test
    public void sellWatch_entireStock_returnsTotalPrice() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 3);

        assertEquals(18000, inventory.sellWatch("Speedmaster", 3), DELTA);
    }

    @Test
    public void sellWatch_entireStock_leavesStockAtZero() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 3);

        inventory.sellWatch("Speedmaster", 3);

        assertEquals(0, inventory.getStock("Speedmaster"));
    }

    @Test
    public void sellWatch_unknownModel_throws() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 5);

        assertThrows(IllegalArgumentException.class,
                () -> inventory.sellWatch("Seamaster", 1));
    }

    @Test
    public void sellWatch_moreThanStock_throws() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 2);

        assertThrows(IllegalArgumentException.class,
                () -> inventory.sellWatch("Speedmaster", 3));
    }

    @Test
    public void sellWatch_moreThanStock_leavesStockUnchanged() {
        inventory.addWatch("Omega", "Speedmaster", 6000, 2);

        try {
            inventory.sellWatch("Speedmaster", 3);
        } catch (IllegalArgumentException expected) {
            // erwartet
        }

        assertEquals(2, inventory.getStock("Speedmaster"));
    }

    // ---------- getTotalValue ----------

    @Test
    public void getTotalValue_emptyInventory_isZero() {
        assertEquals(0, inventory.getTotalValue(), DELTA);
    }

    @Test
    public void getTotalValue_singleWatch_isPriceTimesStock() {
        inventory.addWatch("Tissot", "PRX", 500, 4);

        assertEquals(2000, inventory.getTotalValue(), DELTA);
    }

    @Test
    public void getTotalValue_includesFirstWatch() {
        inventory.addWatch("Tissot", "PRX", 500, 1);
        inventory.addWatch("Omega", "Speedmaster", 6000, 1);

        assertEquals(6500, inventory.getTotalValue(), DELTA);
    }

    @Test
    public void getTotalValue_multipliesPriceByStock() {
        inventory.addWatch("Tissot", "PRX", 500, 4);
        inventory.addWatch("Omega", "Speedmaster", 6000, 2);

        assertEquals(14000, inventory.getTotalValue(), DELTA);
    }

    @Test
    public void getTotalValue_watchWithZeroStock_addsNothing() {
        inventory.addWatch("Tissot", "PRX", 500, 2);
        inventory.addWatch("Omega", "Speedmaster", 6000, 0);

        assertEquals(1000, inventory.getTotalValue(), DELTA);
    }

    // ---------- applyDiscount ----------
    // Der Preis wird über sellWatch(model, 1) gelesen, da es keinen Getter gibt.

    @Test
    public void applyDiscount_twentyPercent_reducesPrice() {
        inventory.addWatch("Tissot", "PRX", 1000, 5);

        inventory.applyDiscount("PRX", 20);

        assertEquals(800, inventory.sellWatch("PRX", 1), DELTA);
    }

    @Test
    public void applyDiscount_zeroPercent_keepsPrice() {
        inventory.addWatch("Tissot", "PRX", 1000, 5);

        inventory.applyDiscount("PRX", 0);

        assertEquals(1000, inventory.sellWatch("PRX", 1), DELTA);
    }

    @Test
    public void applyDiscount_hundredPercent_makesPriceZero() {
        inventory.addWatch("Tissot", "PRX", 1000, 5);

        inventory.applyDiscount("PRX", 100);

        assertEquals(0, inventory.sellWatch("PRX", 1), DELTA);
    }

    @Test
    public void applyDiscount_onlyAffectsGivenModel() {
        inventory.addWatch("Tissot", "PRX", 1000, 5);
        inventory.addWatch("Omega", "Speedmaster", 6000, 5);

        inventory.applyDiscount("PRX", 50);

        assertEquals(6000, inventory.sellWatch("Speedmaster", 1), DELTA);
    }

    @Test
    public void applyDiscount_negativePercent_throws() {
        inventory.addWatch("Tissot", "PRX", 1000, 5);

        assertThrows(IllegalArgumentException.class,
                () -> inventory.applyDiscount("PRX", -1));
    }

    @Test
    public void applyDiscount_overHundredPercent_throws() {
        inventory.addWatch("Tissot", "PRX", 1000, 5);

        assertThrows(IllegalArgumentException.class,
                () -> inventory.applyDiscount("PRX", 101));
    }

    // ---------- getStock ----------

    @Test
    public void getStock_unknownModel_isZero() {
        assertEquals(0, inventory.getStock("Nautilus"));
    }
}
