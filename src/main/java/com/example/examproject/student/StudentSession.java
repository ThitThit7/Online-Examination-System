package com.example.examproject.student;

public class StudentSession {

    static int studentId;
    static String studentName;
    static int courseId;
    static String year;

    public StudentSession() {}

    public static int getStudentId() {
        return studentId;
    }

    public static void setStudentId(int id) {
        StudentSession.studentId = id;
    }

    public static String getStudentName() {
        return studentName;
    }

    public static void setStudentName(String name) {
        StudentSession.studentName = name;
    }

    public static int getCourseId() {
        return courseId;
    }

    public static void setCourseId(int cId) {
        StudentSession.courseId = cId;
    }

    public static String getYear() {
        return year;
    }

    public static void setYear(String year) {
        StudentSession.year = year;
    }

    public static boolean isStudentLogin() {
        return studentId > 0;
    }

    public static void clear() {
        studentId = 0;
        studentName = null;
        courseId = 0;
    }
}