package com.jiujitsu.dao;

import com.jiujitsu.db.DBConnection;
import com.jiujitsu.model.Instructor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructorDAO {

    public boolean insert(Instructor instructor) {
        String sql = "INSERT INTO INSTRUCTOR (INSTRUCTOR_NO, NAME, PHONE, POSITION) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, instructor.getInstructorNo());
                pstmt.setString(2, instructor.getName());
                pstmt.setString(3, instructor.getPhone());
                pstmt.setString(4, instructor.getPosition());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Instructor> findAll() {
        List<Instructor> instructors = new ArrayList<>();
        String sql = "SELECT INSTRUCTOR_NO, NAME, PHONE, POSITION FROM INSTRUCTOR ORDER BY INSTRUCTOR_NO";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return instructors;
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    instructors.add(new Instructor(
                            rs.getString("INSTRUCTOR_NO"),
                            rs.getString("NAME"),
                            rs.getString("PHONE"),
                            rs.getString("POSITION")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return instructors;
    }

    public boolean update(Instructor instructor) {
        String sql = "UPDATE INSTRUCTOR SET NAME = ?, PHONE = ?, POSITION = ? WHERE INSTRUCTOR_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, instructor.getName());
                pstmt.setString(2, instructor.getPhone());
                pstmt.setString(3, instructor.getPosition());
                pstmt.setString(4, instructor.getInstructorNo());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(String instructorNo) {
        String sql = "DELETE FROM INSTRUCTOR WHERE INSTRUCTOR_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, instructorNo);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
