package com.example.examproject.teacher;

public class TeacherSession {

    private static int teacherId;
    private static String teacherName;
    private static int courseId;
    private static int subjectId;
    private static int currentExamId;

    public static int getTeacherId() {
        return teacherId;
    }

    public static void setTeacherId(int teacherId) {
        TeacherSession.teacherId = teacherId;
    }

    public static String getTeacherName() {
        return teacherName;
    }

    public static void setTeacherName(String teacherName) {
        TeacherSession.teacherName = teacherName;
    }

    public static int getCourseId() {
        return courseId;
    }

    public static void setCourseId(int courseId) {
        TeacherSession.courseId = courseId;
    }

    public static int getSubjectId() {
        return subjectId;
    }

    public static void setSubjectId(int subjectId) {
        TeacherSession.subjectId = subjectId;
    }

    public static int getCurrentExamId() {
        return currentExamId;
    }

    public static void setCurrentExamId(int currentExamId) {
        TeacherSession.currentExamId = currentExamId;
    }

    public static boolean isTeacherLogin() {
        return teacherId > 0;
    }

    public static void clear() {
        teacherId = 0;
        teacherName = null;
        courseId = 0;
        subjectId = 0;
        currentExamId = 0;
    }
}