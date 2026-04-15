package com.example;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Issue #1 - Statement Coverage (Bao phu lenh)
 * Muc tieu: moi lenh trong StudentManager duoc thuc thi it nhat 1 lan.
 */
public class StudentManagerStatementTest {

    private StudentManager manager;

    @Before
    public void setUp() {
        manager = new StudentManager();
    }

    // ── addStudent ────────────────────────────────────────────────────────

    @Test
    public void testAddStudent_valid() {
        manager.addStudent("Alice", 8.0);
        assertEquals(1, manager.getStudents().size());
        assertEquals("Alice", manager.getStudents().get(0).getName());
        assertEquals(8.0, manager.getStudents().get(0).getScore(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_nullName() {
        manager.addStudent(null, 8.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_emptyName() {
        manager.addStudent("  ", 8.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_scoreTooLow() {
        manager.addStudent("Bob", -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_scoreTooHigh() {
        manager.addStudent("Bob", 11);
    }

    // ── classify ─────────────────────────────────────────────────────────

    @Test
    public void testClassify_XuatSac() {
        assertEquals("Xuat sac", manager.classify(9.5));
    }

    @Test
    public void testClassify_Kha() {
        assertEquals("Kha", manager.classify(7.5));
    }

    @Test
    public void testClassify_TrungBinh() {
        assertEquals("Trung binh", manager.classify(6.0));
    }

    @Test
    public void testClassify_Yeu() {
        assertEquals("Yeu", manager.classify(3.0));
    }

    // ── calculateAverage ─────────────────────────────────────────────────

    @Test
    public void testCalculateAverage_empty() {
        assertEquals(0.0, manager.calculateAverage(), 0.001);
    }

    @Test
    public void testCalculateAverage_withStudents() {
        manager.addStudent("A", 8.0);
        manager.addStudent("B", 6.0);
        assertEquals(7.0, manager.calculateAverage(), 0.001);
    }

    // ── getTopStudent ─────────────────────────────────────────────────────

    @Test
    public void testGetTopStudent_empty() {
        assertNull(manager.getTopStudent());
    }

    @Test
    public void testGetTopStudent_withStudents() {
        manager.addStudent("A", 7.0);
        manager.addStudent("B", 9.5);
        manager.addStudent("C", 6.0);
        assertEquals("B", manager.getTopStudent().getName());
    }

    // ── countPassing ─────────────────────────────────────────────────────

    @Test
    public void testCountPassing_empty() {
        assertEquals(0, manager.countPassing());
    }

    @Test
    public void testCountPassing_mixed() {
        manager.addStudent("Pass1", 5.0);
        manager.addStudent("Pass2", 8.0);
        manager.addStudent("Fail1", 4.9);
        assertEquals(2, manager.countPassing());
    }

    // ── Student toString ─────────────────────────────────────────────────

    @Test
    public void testStudentToString() {
        StudentManager.Student s = new StudentManager.Student("Alice", 9.0);
        assertEquals("Alice (9.0)", s.toString());
    }
}
