package com.example;

import java.util.ArrayList;
import java.util.List;

/**
 * StudentManager - Chuong trinh quan ly diem so hoc sinh
 */
public class StudentManager {

    private List<Student> students;

    public StudentManager() {
        this.students = new ArrayList<>();
    }

    public void addStudent(String name, double score) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Ten hoc sinh khong duoc de trong.");
        }
        if (score < 0 || score > 10) {
            throw new IllegalArgumentException("Diem phai nam trong khoang 0 den 10.");
        }
        students.add(new Student(name.trim(), score));
    }

    // Xep loai hoc luc - lenh re nhanh
    public String classify(double score) {
        if (score >= 9.0) {
            return "Xuat sac";
        } else if (score >= 7.0) {
            return "Kha";
        } else if (score >= 5.0) {
            return "Trung binh";
        } else {
            return "Yeu";
        }
    }

    // Tinh diem trung binh - vong lap for-each
    public double calculateAverage() {
        if (students.isEmpty()) {
            return 0.0;
        }
        double total = 0;
        for (Student s : students) {
            total += s.getScore();
        }
        return total / students.size();
    }

    // Tim hoc sinh diem cao nhat - vong lap for + re nhanh
    public Student getTopStudent() {
        if (students.isEmpty()) {
            return null;
        }
        Student top = students.get(0);
        for (int i = 1; i < students.size(); i++) {
            if (students.get(i).getScore() > top.getScore()) {
                top = students.get(i);
            }
        }
        return top;
    }

    // Dem so hoc sinh dat - vong lap + re nhanh
    public int countPassing() {
        int count = 0;
        for (Student s : students) {
            if (s.getScore() >= 5.0) {
                count++;
            }
        }
        return count;
    }

    public List<Student> getStudents() {
        return students;
    }

    public static class Student {
        private String name;
        private double score;

        public Student(String name, double score) {
            this.name  = name;
            this.score = score;
        }

        public String getName()  { return name;  }
        public double getScore() { return score; }

        @Override
        public String toString() {
            return name + " (" + score + ")";
        }
    }

    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        manager.addStudent("Nguyen Van An",  9.5);
        manager.addStudent("Tran Thi Binh",  7.2);
        manager.addStudent("Le Minh Chau",   4.8);
        manager.addStudent("Pham Thi Dung",  5.0);
        manager.addStudent("Hoang Van Em",   8.3);

        System.out.println("===== BANG KET QUA HOC SINH =====");
        for (Student s : manager.getStudents()) {
            System.out.printf("%-20s | Diem: %.1f | Xep loai: %s%n",
                    s.getName(), s.getScore(), manager.classify(s.getScore()));
        }
        System.out.printf("Diem trung binh   : %.2f%n", manager.calculateAverage());
        System.out.println("Hoc sinh gioi nhat: " + manager.getTopStudent());
        System.out.println("So hoc sinh dat   : " + manager.countPassing()
                + "/" + manager.getStudents().size());
    }
}
