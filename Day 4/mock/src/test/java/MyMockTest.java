import static org.junit.jupiter.api.Assertions.*;

class MyMockTest {

    @org.junit.jupiter.api.Test
    void square_plus_one() {
        MyMock mock = new MyMock();
        assertEquals(26, mock.square_plus_one(5));
    }
}