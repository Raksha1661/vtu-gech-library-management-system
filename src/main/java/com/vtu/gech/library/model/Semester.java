package com.vtu.gech.library.model;

/**
 * Represents an academic semester (Semester 1 through Semester 8).
 */
public class Semester {
    private int semesterId;
    private int semesterNumber;
    private String semesterName;

    public Semester() {
    }

    public int getSemesterId() {
        return semesterId;
    }

    public void setSemesterId(int semesterId) {
        this.semesterId = semesterId;
    }

    public int getSemesterNumber() {
        return semesterNumber;
    }

    public void setSemesterNumber(int semesterNumber) {
        this.semesterNumber = semesterNumber;
    }

    public String getSemesterName() {
        return semesterName;
    }

    public void setSemesterName(String semesterName) {
        this.semesterName = semesterName;
    }
}
