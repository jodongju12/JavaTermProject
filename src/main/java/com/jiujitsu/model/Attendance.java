package com.jiujitsu.model;

import java.time.LocalDate;

public class Attendance {
    private final String attendanceNo;
    private final LocalDate attendDate;
    private final String attendStatus;
    private final String enrollmentNo;

    public Attendance(String attendanceNo, LocalDate attendDate, String attendStatus, String enrollmentNo) {
        this.attendanceNo = attendanceNo;
        this.attendDate = attendDate;
        this.attendStatus = attendStatus;
        this.enrollmentNo = enrollmentNo;
    }

    public String getAttendanceNo() { return attendanceNo; }
    public LocalDate getAttendDate() { return attendDate; }
    public String getAttendStatus() { return attendStatus; }
    public String getEnrollmentNo() { return enrollmentNo; }
}
