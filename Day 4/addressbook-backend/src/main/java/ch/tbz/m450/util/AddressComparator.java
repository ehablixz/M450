package ch.tbz.m450.util;

import ch.tbz.m450.repository.Address;

import java.util.Comparator;

/*
 * Sorts addresses like a phone book:
 *   1. lastname        (Aufgabe 1)
 *   2. firstname       (Aufgabe 2, only if the lastnames are equal)
 *   3. registrationDate, oldest first (Aufgabe 2, only if the names are equal)
 *   4. id              (Aufgabe 2, last tie-breaker so the order is always the same)
 *
 * Names are compared ignoring upper/lower case. Missing (null) values are
 * sorted to the end instead of causing a NullPointerException.
 */
public class AddressComparator implements Comparator<Address> {

    private static final Comparator<String> NAME_ORDER =
            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER);

    private static final Comparator<Address> ORDER = Comparator
            .comparing(Address::getLastname, NAME_ORDER)
            .thenComparing(Address::getFirstname, NAME_ORDER)
            .thenComparing(Address::getRegistrationDate, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparingInt(Address::getId);

    @Override
    public int compare(Address a1, Address a2) {
        return ORDER.compare(a1, a2);
    }

}
