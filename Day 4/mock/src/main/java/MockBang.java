public class MockBang {
    static void main() {
        double number = 5;

        MyMock mock = new MyMock();

        double result = mock.square_plus_one(number);

        System.out.println(result);
    }
}
