package ch.tbz.m450.controller;

import ch.tbz.m450.repository.Address;
import ch.tbz.m450.service.AddressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Tests for AddressController, with the AddressService mocked away.
 *
 * The controller only takes a request, asks the service and wraps the answer in
 * an HTTP response with a status code. So the service is a mock here: the tests
 * check that the controller passes the data on correctly and picks the right
 * status code (201 Created, 200 OK, 404 Not Found).
 * The controller is called like a normal Java object, no web server is started.
 */
@ExtendWith(MockitoExtension.class)
class AddressControllerTest {

    @Mock
    private AddressService addressService;

    private AddressController addressController;

    private Address meier;
    private Address keller;

    @BeforeEach
    void setUp() {
        addressController = new AddressController(addressService);

        meier = new Address(1, "Anna", "Meier", "079 111 11 11", new Date(1_000));
        keller = new Address(2, "Beat", "Keller", "079 222 22 22", new Date(2_000));
    }

    @Test
    void createAddressReturns201WithSavedAddress() {
        when(addressService.save(meier)).thenReturn(meier);

        ResponseEntity<Address> response = addressController.createAddress(meier);

        assertEquals(201, response.getStatusCode().value());
        assertSame(meier, response.getBody());
        verify(addressService).save(meier);
    }

    @Test
    void getAddressesReturns200WithAllAddresses() {
        when(addressService.getAll()).thenReturn(List.of(keller, meier));

        ResponseEntity<List<Address>> response = addressController.getAddresses();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(List.of(keller, meier), response.getBody());
        verify(addressService).getAll();
    }

    @Test
    void getAddressesReturns200WithEmptyListWhenNoAddresses() {
        when(addressService.getAll()).thenReturn(List.of());

        ResponseEntity<List<Address>> response = addressController.getAddresses();

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getAddressReturns200WhenAddressExists() {
        when(addressService.getAddress(1)).thenReturn(Optional.of(meier));

        ResponseEntity<Address> response = addressController.getAddress(1);

        assertEquals(200, response.getStatusCode().value());
        assertSame(meier, response.getBody());
        verify(addressService).getAddress(1);
    }

    @Test
    void getAddressReturns404WhenAddressDoesNotExist() {
        when(addressService.getAddress(99)).thenReturn(Optional.empty());

        ResponseEntity<Address> response = addressController.getAddress(99);

        assertEquals(404, response.getStatusCode().value());
        assertNull(response.getBody());
        verify(addressService).getAddress(99);
    }
}
