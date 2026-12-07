package com.jiujitsu.dao;

import com.jiujitsu.db.DBConnection;
import com.jiujitsu.model.Enrollment;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {
    public boolean insert(Enrollment enrollment) {
        String sql = "INSERT INTO ENROLLMENT (ENROLLMENT_NO, ENROLL_DATE, MEMBER_NO, CLASS_NO) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bind(ps, enrollment);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            showError("수강 등록", e);
            return false;
        }
    }

    public List<Enrollment> findAll() {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT ENROLLMENT_NO, ENROLL_DATE, MEMBER_NO, CLASS_NO FROM ENROLLMENT ORDER BY ENROLLMENT_NO";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return list;
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date date = rs.getDate("ENROLL_DATE");
                    list.add(new Enrollment(rs.getString("ENROLLMENT_NO"), date == null ? null : date.toLocalDate(),
                            rs.getString("MEMBER_NO"), rs.getString("CLASS_NO")));
                }
            }
        } catch (SQLException e) {
            showError("수강 목록 조회", e);
        }
        return list;
    }

    public boolean update(Enrollment enrollment) {
        String sql = "UPDATE ENROLLMENT SET ENROLL_DATE = ?, MEMBER_NO = ?, CLASS_NO = ? WHERE ENROLLMENT_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(enrollment.getEnrollDate()));
                ps.setString(2, enrollment.getMemberNo());
                ps.setString(3, enrollment.getClassNo());
                ps.setString(4, enrollment.getEnrollmentNo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            showError("수강 정보 수정", e);
            return false;
        }
    }

    public boolean delete(String enrollmentNo) {
        String sql = "DELETE FROM ENROLLMENT WHERE ENROLLMENT_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, enrollmentNo);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            showError("수강 삭제", e);
            return false;
        }
    }

    private void bind(PreparedStatement ps, Enrollment enrollment) throws SQLException {
        ps.setString(1, enrollment.getEnrollmentNo());
        ps.setDate(2, Date.valueOf(enrollment.getEnrollDate()));
        ps.setString(3, enrollment.getMemberNo());
        ps.setString(4, enrollment.getClassNo());
    }

    private void showError(String task, SQLException e) {
        System.err.println(task + " 실패: " + e.getMessage());
    }
}
