package com.example;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Issue #2 - Path Coverage (Bao phu duong di)
 * Muc tieu: moi duong di (path) co the trong cac phuong thuc deu duoc kiem thu.
 *
 * Phan tich cac duong di:
 *
 * classify(score):
 *   P1: score >= 9.0                      → "Xuat sac"
 *   P2: 7.0 <= score < 9.0               → "Kha"
 *   P3: 5.0 <= score < 7.0               → "Trung binh"
 *   P4: score < 5.0                       → "Yeu"
 *
 * calculateAverage():
 *   P1: students rong                     → return 0.0
 *   P2: co 1+ hoc sinh, vong lap chay    → return gia tri trung binh
 *
 * getTopStudent():
 *   P1: students rong                     → return null
 *   P2: 1 hoc sinh, vong lap khong chay  → return hoc sinh duy nhat
 *   P3: nhieu hoc sinh, co thay top      → top duoc cap nhat trong vong lap
 *   P4: nhieu hoc sinh, top o dau        → top khong thay doi
 *
 * countPassing():
 *   P1: students rong                     → return 0
 *   P2: tat ca deu dat (score >= 5)      → count = size
 *   P3: tat ca deu rot (score < 5)       → count = 0
 *   P4: hon hop dat/rot                  → count < size
 *
 * addStudent():
 *   P1: name null                         → exception
 *   P2: name rong (sau trim)             → exception
 *   P3: score < 0                         → exception
 *   P4: score > 10                        → exception
 *   P5: hop le, them thanh cong          → student duoc them
 */
public class StudentManagerPathTest {

    private StudentManager manager;

    @Before
    public void setUp() {
        manager = new StudentManager();
    }

    // ════════════════════════════════════════════════════════════════════
    //  classify - 4 duong di
    // ════════════════════════════════════════════════════════════════════

    /** P1: score >= 9.0 */
    @Test
    public void testClassify_path_XuatSac_boundary() {
        assertEquals("Xuat sac", manager.classify(9.0));   // bien
        assertEquals("Xuat sac", manager.classify(10.0));  // max
    }

    /** P2: 7.0 <= score < 9.0 */
    @Test
    public void testClassify_path_Kha_boundary() {
        assertEquals("Kha", manager.classify(7.0));   // bien duoi
        assertEquals("Kha", manager.classify(8.99));  // bien tren
    }

    /** P3: 5.0 <= score < 7.0 */
    @Test
    public void testClassify_path_TrungBinh_boundary() {
        assertEquals("Trung binh", manager.classify(5.0));   // bien duoi
        assertEquals("Trung binh", manager.classify(6.99));  // bien tren
    }

    /** P4: score < 5.0 */
    @Test
    public void testClassify_path_Yeu_boundary() {
        assertEquals("Yeu", manager.classify(4.99));  // bien tren
        assertEquals("Yeu", manager.classify(0.0));   // min
    }

    // ════════════════════════════════════════════════════════════════════
    //  calculateAverage - 2 duong di
    // ════════════════════════════════════════════════════════════════════

    /** P1: danh sach rong → ket thuc som, tra 0.0 */
    @Test
    public void testCalculateAverage_path_empty() {
        assertEquals(0.0, manager.calculateAverage(), 0.001);
    }

    /** P2: danh sach co phan tu → vong lap chay het */
    @Test
    public void testCalculateAverage_path_oneStudent() {
        manager.addStudent("Solo", 7.0);
        assertEquals(7.0, manager.calculateAverage(), 0.001);
    }

    @Test
    public void testCalculateAverage_path_multipleStudents() {
        manager.addStudent("A", 6.0);
        manager.addStudent("B", 8.0);
        manager.addStudent("C", 4.0);
        assertEquals(6.0, manager.calculateAverage(), 0.001);
    }

    // ════════════════════════════════════════════════════════════════════
    //  getTopStudent - 4 duong di
    // ════════════════════════════════════════════════════════════════════

    /** P1: danh sach rong */
    @Test
    public void testGetTopStudent_path_empty() {
        assertNull(manager.getTopStudent());
    }

    /** P2: 1 hoc sinh, vong lap for khong chay lan nao */
    @Test
    public void testGetTopStudent_path_singleStudent() {
        manager.addStudent("Only", 8.0);
        assertEquals("Only", manager.getTopStudent().getName());
    }

    /** P3: nhieu hoc sinh, top thay doi trong vong lap (phan tu max o cuoi) */
    @Test
    public void testGetTopStudent_path_topIsLast() {
        manager.addStudent("A", 5.0);
        manager.addStudent("B", 6.0);
        manager.addStudent("C", 9.5);   // top o cuoi
        assertEquals("C", manager.getTopStudent().getName());
    }

    /** P4: nhieu hoc sinh, top la phan tu dau, khong bao gio thay doi */
    @Test
    public void testGetTopStudent_path_topIsFirst() {
        manager.addStudent("A", 9.5);   // top o dau
        manager.addStudent("B", 6.0);
        manager.addStudent("C", 5.0);
        assertEquals("A", manager.getTopStudent().getName());
    }

    // ════════════════════════════════════════════════════════════════════
    //  countPassing - 4 duong di
    // ════════════════════════════════════════════════════════════════════

    /** P1: danh sach rong → count = 0, vong lap khong chay */
    @Test
    public void testCountPassing_path_empty() {
        assertEquals(0, manager.countPassing());
    }

    /** P2: tat ca deu dat */
    @Test
    public void testCountPassing_path_allPass() {
        manager.addStudent("A", 5.0);
        manager.addStudent("B", 7.0);
        manager.addStudent("C", 9.0);
        assertEquals(3, manager.countPassing());
    }

    /** P3: tat ca deu rot */
    @Test
    public void testCountPassing_path_allFail() {
        manager.addStudent("A", 4.9);
        manager.addStudent("B", 2.0);
        assertEquals(0, manager.countPassing());
    }

    /** P4: hon hop — ca hai nhanh if duoc thuc thi */
    @Test
    public void testCountPassing_path_mixed() {
        manager.addStudent("Pass", 5.0);
        manager.addStudent("Fail", 4.9);
        assertEquals(1, manager.countPassing());
    }

    // ════════════════════════════════════════════════════════════════════
    //  addStudent - 5 duong di
    // ════════════════════════════════════════════════════════════════════

    /** P1: name == null */
    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_path_nullName() {
        manager.addStudent(null, 5.0);
    }

    /** P2: name chi co khoang trang */
    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_path_blankName() {
        manager.addStudent("   ", 5.0);
    }

    /** P3: score am */
    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_path_negativeScore() {
        manager.addStudent("X", -0.1);
    }

    /** P4: score > 10 */
    @Test(expected = IllegalArgumentException.class)
    public void testAddStudent_path_scoreOver10() {
        manager.addStudent("X", 10.1);
    }

    /** P5: hop le → hoc sinh duoc them vao danh sach */
    @Test
    public void testAddStudent_path_valid() {
        manager.addStudent("  Valid Name  ", 7.5);
        assertEquals(1, manager.getStudents().size());
        assertEquals("Valid Name", manager.getStudents().get(0).getName());
        assertEquals(7.5, manager.getStudents().get(0).getScore(), 0.001);
    }
}
