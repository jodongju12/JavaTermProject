package com.jiujitsu.model;

import java.time.LocalDate;

public class Enrollment {
    private final String enrollmentNo;
    private final LocalDate enrollDate;
    private final String memberNo;
    private final String classNo;

    public Enrollment(String enrollmentNo, LocalDate enrollDate, String memberNo, String classNo) {
        this.enrollmentNo = enrollmentNo;
        this.enrollDate = enrollDate;
        this.memberNo = memberNo;
        this.classNo = classNo;
    }

    public String getEnrollmentNo() { return enrollmentNo; }
    public LocalDate getEnrollDate() { return enrollDate; }
    public String getMemberNo() { return memberNo; }
    public String getClassNo() { return classNo; }
}
