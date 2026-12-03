import org.junit.Test;

import static org.junit.Assert.*;

public class ExamTest {

    @Test
    public void test_note_expected_max() {
        assertEquals(5, Exam.note(20,20), 0);
    }

    @Test
    public void test_note_expected() {
        assertEquals(2.5, Exam.note(10,20), 0);
    }

    @Test
    public void test_note_zero() {
        assertEquals(0, Exam.note(0, 20), 0);
    }

    @Test
    public void test_note_over_limit() {
        assertEquals(5, Exam.note(24, 20), 0);
    }
}