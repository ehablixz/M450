package ch.tbz.m450.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Tests for the Address entity.
 *
 * Address has no hand-written methods: Lombok generates the constructors,
 * getters and setters (@AllArgsConstructor, @NoArgsConstructor, @Getter, @Setter).
 * These tests make sure that generated code really exists and stores the values.
 */
class AddressTest {

    private Date registrationDate;
    private Address address;

    // @BeforeEach runs before every test: each test starts with the same, fresh address.
    @BeforeEach
    void setUp() {
        registrationDate = new Date(1_000);
        address = new Address(1, "Anna", "Meier", "079 123 45 67", registrationDate);
    }

    @Test
    void allArgsConstructorSetsAllFields() {
        assertEquals(1, address.getId());
        assertEquals("Anna", address.getFirstname());
        assertEquals("Meier", address.getLastname());
        assertEquals("079 123 45 67", address.getPhonenumber());
        assertEquals(registrationDate, address.getRegistrationDate());
    }

    @Test
    void noArgsConstructorCreatesEmptyAddress() {
        // JPA needs this constructor to create objects when loading from the database.
        Address empty = new Address();

        assertEquals(0, empty.getId());
        assertNull(empty.getFirstname());
        assertNull(empty.getLastname());
        assertNull(empty.getPhonenumber());
        assertNull(empty.getRegistrationDate());
    }

    @Test
    void settersChangeTheValues() {
        Date newDate = new Date(2_000);

        address.setId(2);
        address.setFirstname("Beat");
        address.setLastname("Keller");
        address.setPhonenumber("078 999 88 77");
        address.setRegistrationDate(newDate);

        assertEquals(2, address.getId());
        assertEquals("Beat", address.getFirstname());
        assertEquals("Keller", address.getLastname());
        assertEquals("078 999 88 77", address.getPhonenumber());
        assertEquals(newDate, address.getRegistrationDate());
    }

    @Test
    void changingOneFieldDoesNotChangeTheOthers() {
        address.setLastname("Keller");

        assertEquals("Keller", address.getLastname());
        assertEquals("Anna", address.getFirstname());
        assertEquals("079 123 45 67", address.getPhonenumber());
    }
}
