package ch.tbz.m450.util;

import ch.tbz.m450.repository.Address;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Tests for AddressComparator.
 *
 * A Comparator's compare(a, b) returns:
 *   - a negative number if a comes BEFORE b
 *   - 0                 if a and b are equal (same position)
 *   - a positive number if a comes AFTER b
 * So the tests only check the sign (< 0, == 0, > 0), never the exact number.
 *
 * Sort order: lastname, then firstname, then registration date, then id.
 * Names are compared case-insensitively and missing (null) values go last.
 */
class AddressComparatorTest {

    private AddressComparator comparator;

    // @BeforeEach runs before EVERY test, so each test gets a fresh comparator
    // and tests can't influence each other.
    @BeforeEach
    void setUp() {
        comparator = new AddressComparator();
    }

    // Helper so the tests stay short. Date(long) = milliseconds since 1970.
    private static Address address(int id, String firstname, String lastname, long registeredAt) {
        return new Address(id, firstname, lastname, "079 000 00 00", new Date(registeredAt));
    }

    /*
     * Aufgabe 1: compare by lastname.
     */
    @Nested
    class ByLastname {

        @Test
        void lastnameEarlierInAlphabetComesFirst() {
            Address meier = address(1, "Anna", "Meier", 0);
            Address zuber = address(2, "Anna", "Zuber", 0);

            assertTrue(comparator.compare(meier, zuber) < 0);
        }

        @Test
        void lastnameLaterInAlphabetComesAfter() {
            Address meier = address(1, "Anna", "Meier", 0);
            Address zuber = address(2, "Anna", "Zuber", 0);

            assertTrue(comparator.compare(zuber, meier) > 0);
        }

        @Test
        void sameAddressIsEqualToItself() {
            Address meier = address(1, "Anna", "Meier", 0);

            assertEquals(0, comparator.compare(meier, meier));
        }

        @Test
        void lastnameIsComparedIgnoringCase() {
            // Without ignoring case, "Zuber" would come before "meier",
            // because uppercase letters are sorted before lowercase ones.
            Address lowercase = address(1, "Anna", "meier", 0);
            Address uppercase = address(2, "Anna", "Zuber", 0);

            assertTrue(comparator.compare(lowercase, uppercase) < 0);
        }

        @Test
        void missingLastnameGoesLast() {
            Address withName = address(1, "Anna", "Zuber", 0);
            Address withoutName = address(2, "Anna", null, 0);

            assertTrue(comparator.compare(withName, withoutName) < 0);
            assertTrue(comparator.compare(withoutName, withName) > 0);
        }

        @Test
        void swappingTheArgumentsFlipsTheResult() {
            // Rule every Comparator must follow: sign(compare(a, b)) == -sign(compare(b, a)).
            // The old implementation ("return -1") broke this rule.
            Address meier = address(1, "Anna", "Meier", 0);
            Address zuber = address(2, "Anna", "Zuber", 0);

            assertEquals(
                    Integer.signum(comparator.compare(meier, zuber)),
                    -Integer.signum(comparator.compare(zuber, meier)));
        }

        @Test
        void sortsListByLastname() {
            Address zuber = address(1, "Anna", "Zuber", 0);
            Address meier = address(2, "Anna", "Meier", 0);
            Address keller = address(3, "Anna", "Keller", 0);
            List<Address> addresses = new ArrayList<>(List.of(zuber, meier, keller));

            addresses.sort(comparator);

            assertEquals(List.of(keller, meier, zuber), addresses);
        }
    }

    /*
     * Aufgabe 2: when the lastname is the same, compare more attributes.
     */
    @Nested
    class ByAdditionalAttributes {

        @Test
        void sameLastnameIsSortedByFirstname() {
            Address anna = address(1, "Anna", "Meier", 0);
            Address beat = address(2, "Beat", "Meier", 0);

            assertTrue(comparator.compare(anna, beat) < 0);
            assertTrue(comparator.compare(beat, anna) > 0);
        }

        @Test
        void firstnameIsComparedIgnoringCase() {
            Address anna = address(1, "anna", "Meier", 0);
            Address beat = address(2, "Beat", "Meier", 0);

            assertTrue(comparator.compare(anna, beat) < 0);
        }

        @Test
        void missingFirstnameGoesLast() {
            Address withName = address(1, "Anna", "Meier", 0);
            Address withoutName = address(2, null, "Meier", 0);

            assertTrue(comparator.compare(withName, withoutName) < 0);
        }

        @Test
        void sameNameIsSortedByRegistrationDateOldestFirst() {
            Address older = address(1, "Anna", "Meier", 1_000);
            Address newer = address(2, "Anna", "Meier", 2_000);

            assertTrue(comparator.compare(older, newer) < 0);
            assertTrue(comparator.compare(newer, older) > 0);
        }

        @Test
        void missingRegistrationDateGoesLast() {
            Address withDate = address(1, "Anna", "Meier", 1_000);
            Address withoutDate = new Address(2, "Anna", "Meier", "079 000 00 00", null);

            assertTrue(comparator.compare(withDate, withoutDate) < 0);
        }

        @Test
        void sameNameAndDateIsSortedById() {
            Address lowerId = address(1, "Anna", "Meier", 1_000);
            Address higherId = address(2, "Anna", "Meier", 1_000);

            assertTrue(comparator.compare(lowerId, higherId) < 0);
            assertTrue(comparator.compare(higherId, lowerId) > 0);
        }

        @Test
        void allAttributesEqualMeansEqual() {
            // Two different objects with the same values are equal for sorting.
            Address first = address(1, "Anna", "Meier", 1_000);
            Address second = address(1, "Anna", "Meier", 1_000);

            assertEquals(0, comparator.compare(first, second));
        }

        @Test
        void sortsListByAllAttributes() {
            Address meierBeat = address(1, "Beat", "Meier", 1_000);
            Address meierAnnaNew = address(2, "Anna", "Meier", 2_000);
            Address kellerAnna = address(3, "Anna", "Keller", 3_000);
            Address meierAnnaOld = address(4, "Anna", "Meier", 1_000);
            List<Address> addresses = new ArrayList<>(List.of(meierBeat, meierAnnaNew, kellerAnna, meierAnnaOld));

            addresses.sort(comparator);

            assertEquals(List.of(kellerAnna, meierAnnaOld, meierAnnaNew, meierBeat), addresses);
        }
    }
}
