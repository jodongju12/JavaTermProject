package com.jiujitsu.dao;

import com.jiujitsu.db.DBConnection;
import com.jiujitsu.model.Attendance;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {
    public boolean insert(Attendance attendance) {
        String sql = "INSERT INTO ATTENDANCE (ATTENDANCE_NO, ATTEND_DATE, ATTEND_STATUS, ENROLLMENT_NO) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bind(ps, attendance);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            showError("출석 등록", e);
            return false;
        }
    }

    public List<Attendance> findAll() {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT ATTENDANCE_NO, ATTEND_DATE, ATTEND_STATUS, ENROLLMENT_NO FROM ATTENDANCE ORDER BY ATTEND_DATE DESC, ATTENDANCE_NO";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return list;
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date date = rs.getDate("ATTEND_DATE");
                    list.add(new Attendance(rs.getString("ATTENDANCE_NO"), date == null ? null : date.toLocalDate(),
                            rs.getString("ATTEND_STATUS"), rs.getString("ENROLLMENT_NO")));
                }
            }
        } catch (SQLException e) {
            showError("출석 목록 조회", e);
        }
        return list;
    }

    public boolean update(Attendance attendance) {
        String sql = "UPDATE ATTENDANCE SET ATTEND_DATE = ?, ATTEND_STATUS = ?, ENROLLMENT_NO = ? WHERE ATTENDANCE_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(attendance.getAttendDate()));
                ps.setString(2, attendance.getAttendStatus());
                ps.setString(3, attendance.getEnrollmentNo());
                ps.setString(4, attendance.getAttendanceNo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            showError("출석 정보 수정", e);
            return false;
        }
    }

    public boolean delete(String attendanceNo) {
        String sql = "DELETE FROM ATTENDANCE WHERE ATTENDANCE_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, attendanceNo);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            showError("출석 삭제", e);
            return false;
        }
    }

    private void bind(PreparedStatement ps, Attendance attendance) throws SQLException {
        ps.setString(1, attendance.getAttendanceNo());
        ps.setDate(2, Date.valueOf(attendance.getAttendDate()));
        ps.setString(3, attendance.getAttendStatus());
        ps.setString(4, attendance.getEnrollmentNo());
    }

    private void showError(String task, SQLException e) {
        System.err.println(task + " 실패: " + e.getMessage());
    }
}
