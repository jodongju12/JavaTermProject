package com.jiujitsu.dao;

import com.jiujitsu.db.DBConnection;
import com.jiujitsu.model.GymClass;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GymClassDAO {
    public boolean insert(GymClass gymClass) {
        String sql = "INSERT INTO GYM_CLASS (CLASS_NO, CLASS_NAME, CLASS_DAY, CLASS_TIME, INSTRUCTOR_NO) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                bind(ps, gymClass);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<GymClass> findAll() {
        List<GymClass> list = new ArrayList<>();
        String sql = "SELECT CLASS_NO, CLASS_NAME, CLASS_DAY, CLASS_TIME, INSTRUCTOR_NO FROM GYM_CLASS ORDER BY CLASS_NO";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return list;
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new GymClass(rs.getString("CLASS_NO"), rs.getString("CLASS_NAME"),
                            rs.getString("CLASS_DAY"), rs.getString("CLASS_TIME"), rs.getString("INSTRUCTOR_NO")));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean update(GymClass gymClass) {
        String sql = "UPDATE GYM_CLASS SET CLASS_NAME = ?, CLASS_DAY = ?, CLASS_TIME = ?, INSTRUCTOR_NO = ? WHERE CLASS_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, gymClass.getClassName());
                ps.setString(2, gymClass.getClassDay());
                ps.setString(3, gymClass.getClassTime());
                ps.setString(4, gymClass.getInstructorNo());
                ps.setString(5, gymClass.getClassNo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(String classNo) {
        String sql = "DELETE FROM GYM_CLASS WHERE CLASS_NO = ?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, classNo);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private void bind(PreparedStatement ps, GymClass gymClass) throws SQLException {
        ps.setString(1, gymClass.getClassNo());
        ps.setString(2, gymClass.getClassName());
        ps.setString(3, gymClass.getClassDay());
        ps.setString(4, gymClass.getClassTime());
        ps.setString(5, gymClass.getInstructorNo());
    }
}
