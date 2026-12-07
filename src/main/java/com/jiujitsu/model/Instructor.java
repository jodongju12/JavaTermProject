package com.jiujitsu.model;

public class Instructor {
    private final String instructorNo;
    private final String name;
    private final String phone;
    private final String position;

    public Instructor(String instructorNo, String name, String phone, String position) {
        this.instructorNo = instructorNo;
        this.name = name;
        this.phone = phone;
        this.position = position;
    }

    public String getInstructorNo() { return instructorNo; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getPosition() { return position; }
}
