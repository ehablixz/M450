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
}
