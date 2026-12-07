package com.jiujitsu.model;

public class GymClass {
    private final String classNo;
    private final String className;
    private final String classDay;
    private final String classTime;
    private final String instructorNo;

    public GymClass(String classNo, String className, String classDay, String classTime, String instructorNo) {
        this.classNo = classNo;
        this.className = className;
        this.classDay = classDay;
        this.classTime = classTime;
        this.instructorNo = instructorNo;
    }

    public String getClassNo() { return classNo; }
    public String getClassName() { return className; }
    public String getClassDay() { return classDay; }
    public String getClassTime() { return classTime; }
    public String getInstructorNo() { return instructorNo; }
}
