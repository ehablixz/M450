import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MyMockMockitoTest {

    /*
     * Auftrag 1: Mockito.mock
     *
     * What does Mockito.mock(SomeClass.class) do?
     * - It creates a fake object ("Nachahmung") that has the same type as SomeClass,
     *   so it can be used anywhere a real SomeClass is expected.
     * - None of the real code inside the class runs. Every method is replaced by an
     *   empty version that returns a default value: 0 for numbers, false for booleans,
     *   null for objects and an empty list for lists.
     * - The mock records every call made to it (which method, with which arguments,
     *   how often), so the test can check afterwards how it was used.
     *
     * How is it used?
     * 1. Create the mock:       MyMock m = Mockito.mock(MyMock.class);
     * 2. Stub (optional):       when(m.method(args)).thenReturn(value);
     *                           -> "if method is called with these args, return value"
     * 3. Use it:                pass the mock to the class you are testing, or call it.
     * 4. Verify:                assert the result, and use verify(m).method(args)
     *                           to check that the method really was called.
     *
     * Mocks are normally used for the dependencies of the class under test (e.g. a
     * database or a web service), so the test does not need the real, slow or
     * unreliable object and only tests the one class it is about.
     */

    @Test
    void mockWithoutStubbingReturnsDefaultValue() {
        // Create a mock of MyMock. It looks like a MyMock, but has no real behaviour.
        MyMock myMock = Mockito.mock(MyMock.class);

        // Call the method. Because nothing was stubbed, the real code (5 * 5 + 1)
        // does not run and the mock just returns the default value for double.
        double result = myMock.square_plus_one(5);

        // A real MyMock would return 26.0, the mock returns 0.0.
        assertEquals(0.0, result);

        // verify checks that square_plus_one was called exactly once with the argument 5.
        // If it had not been called (or with another number), the test would fail.
        verify(myMock).square_plus_one(5);
    }

    @Test
    void mockReturnsStubbedValue() {
        // Create a mock of MyMock (no real behaviour yet).
        MyMock myMock = Mockito.mock(MyMock.class);

        // Stubbing: tell the mock "when square_plus_one is called with 5, return 100.0".
        // The value doesn't have to be correct math; the mock returns whatever we tell it.
        when(myMock.square_plus_one(5)).thenReturn(100.0);

        // Call the method; the mock returns the stubbed value.
        double result = myMock.square_plus_one(5);

        // Check that the mock returned exactly what we stubbed.
        assertEquals(100.0, result);

        // times(1): the method was called exactly once with 5.
        verify(myMock, times(1)).square_plus_one(5);

        // never(): the method was never called with 3.
        // This shows verify checks the arguments too, not only the method name.
        verify(myMock, never()).square_plus_one(3);
    }

    /*
     * Auftrag 2: Spy
     *
     * What does Mockito.spy(realObject) do?
     * - It wraps a REAL object. Unlike a mock, all methods run their real code by default.
     * - Single methods can still be stubbed, so only those return a fake value
     *   while all other methods keep working normally ("partial mock").
     * - Like a mock, a spy records all calls, so verify(...) works on it.
     *
     * Mock vs. spy:
     * - Mock: everything is fake, unless you stub it to return something.
     * - Spy:  everything is real, unless you stub it to return something else.
     *
     * For spies, use doReturn(value).when(spy).method() instead of
     * when(spy.method()).thenReturn(value). The second form would call the
     * REAL method once while setting up the stub, which can have side effects
     * or throw an exception.
     */

    @Test
    void spyUsesRealMethodsExceptStubbedOnes() {
        // A normal, real ArrayList.
        List<String> realList = new ArrayList<>();

        // Wrap the real list in a spy. spyList behaves exactly like a real list,
        // but Mockito records every call and lets us replace single methods.
        List<String> spyList = Mockito.spy(realList);

        // These are real add() calls: the elements are really stored in the list.
        spyList.add("one");
        spyList.add("two");

        // Real get() and size(): the list really contains "one" and "two".
        assertEquals("one", spyList.get(0));
        assertEquals(2, spyList.size());

        // Stub only size(): from now on size() always returns 100,
        // even though the list still has just 2 elements.
        doReturn(100).when(spyList).size();

        // size() now returns the stubbed (fake) value ...
        assertEquals(100, spyList.size());

        // ... but every other method still runs its real code.
        assertEquals("two", spyList.get(1));

        // Like a mock, the spy remembered the calls, so we can check that
        // add() was really called with "one" and with "two".
        verify(spyList).add("one");
        verify(spyList).add("two");
    }
}
