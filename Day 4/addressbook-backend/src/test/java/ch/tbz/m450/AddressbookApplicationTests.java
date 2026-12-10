package ch.tbz.m450;

import ch.tbz.m450.controller.AddressController;
import ch.tbz.m450.repository.AddressRepository;
import ch.tbz.m450.service.AddressService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Test for AddressbookApplication.
 *
 * This is the only test that starts the whole Spring Boot application
 * (including the in-memory H2 database). It checks that the app starts
 * and that Spring created and connected all parts (controller -> service -> repository).
 * All other tests use mocks instead and don't need Spring at all.
 */
@SpringBootTest
class AddressbookApplicationTests {

    @Autowired
    private AddressController addressController;

    @Autowired
    private AddressService addressService;

    @Autowired
    private AddressRepository addressRepository;

    @Test
    void contextLoadsAndAllPartsAreCreated() {
        assertNotNull(addressController);
        assertNotNull(addressService);
        assertNotNull(addressRepository);
    }
}
