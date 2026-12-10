package ch.tbz.m450.service;

import ch.tbz.m450.repository.Address;
import ch.tbz.m450.repository.AddressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Tests for AddressService, with the H2 database mocked away.
 *
 * The real AddressRepository talks to the H2 database. Here it is replaced by a
 * Mockito mock, so:
 *   - no database and no Spring context are started (fast, nothing to set up),
 *   - each test decides exactly what the "database" returns (stubbing with when/thenReturn),
 *   - we can check which repository methods the service called (verify).
 * Only the service's own logic is tested: does it pass data on correctly and
 * does getAll() sort the result?
 */
@ExtendWith(MockitoExtension.class) // makes @Mock work and checks for unused stubs
class AddressServiceTest {

    @Mock
    private AddressRepository addressRepository;

    private AddressService addressService;

    private Address meier;
    private Address keller;
    private Address zuber;

    // Runs before every test: fresh service with the mocked repository, fresh test data.
    @BeforeEach
    void setUp() {
        addressService = new AddressService(addressRepository);

        meier = new Address(1, "Anna", "Meier", "079 111 11 11", new Date(1_000));
        keller = new Address(2, "Beat", "Keller", "079 222 22 22", new Date(2_000));
        zuber = new Address(3, "Carla", "Zuber", "079 333 33 33", new Date(3_000));
    }

    @Test
    void saveStoresAddressInRepositoryAndReturnsSavedAddress() {
        // The "database" returns the address it was given, like the real one does.
        when(addressRepository.save(meier)).thenReturn(meier);

        Address result = addressService.save(meier);

        assertSame(meier, result);
        verify(addressRepository).save(meier);       // service really called save() once
        verifyNoMoreInteractions(addressRepository); // ... and nothing else
    }

    @Test
    void getAllReturnsAddressesSortedByLastname() {
        // The "database" returns the addresses unsorted. (Not in exact reverse order:
        // a broken comparator that just reverses the list would pass by accident then.)
        when(addressRepository.findAll()).thenReturn(List.of(meier, zuber, keller));

        List<Address> result = addressService.getAll();

        // The service must sort them (Keller, Meier, Zuber) with the AddressComparator.
        assertEquals(List.of(keller, meier, zuber), result);
        verify(addressRepository).findAll();
    }

    @Test
    void getAllReturnsEmptyListWhenRepositoryIsEmpty() {
        when(addressRepository.findAll()).thenReturn(List.of());

        List<Address> result = addressService.getAll();

        assertTrue(result.isEmpty());
    }

    @Test
    void getAddressReturnsAddressWhenIdExists() {
        when(addressRepository.findById(1)).thenReturn(Optional.of(meier));

        Optional<Address> result = addressService.getAddress(1);

        assertTrue(result.isPresent());
        assertSame(meier, result.get());
        verify(addressRepository).findById(1);
    }

    @Test
    void getAddressReturnsEmptyWhenIdDoesNotExist() {
        when(addressRepository.findById(99)).thenReturn(Optional.empty());

        Optional<Address> result = addressService.getAddress(99);

        assertTrue(result.isEmpty());
        verify(addressRepository).findById(99);
    }
}
