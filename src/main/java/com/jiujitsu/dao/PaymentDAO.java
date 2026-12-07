package com.jiujitsu.dao;

import com.jiujitsu.db.DBConnection;
import com.jiujitsu.model.Payment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    public boolean insert(Payment p) {
        String sql = "INSERT INTO PAYMENT (PAYMENT_NO, PAYMENT_AMOUNT, PAYMENT_DATE, PAYMENT_METHOD, MEMBER_NO) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return false;
            try (PreparedStatement s = c.prepareStatement(sql)) { bind(s, p); return s.executeUpdate() > 0; }
        } catch (SQLException e) { error("결제 등록", e); return false; }
    }
    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT PAYMENT_NO, PAYMENT_AMOUNT, PAYMENT_DATE, PAYMENT_METHOD, MEMBER_NO FROM PAYMENT ORDER BY PAYMENT_DATE DESC, PAYMENT_NO";
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return list;
            try (PreparedStatement s = c.prepareStatement(sql); ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    Date d = r.getDate("PAYMENT_DATE");
                    list.add(new Payment(r.getString("PAYMENT_NO"), r.getBigDecimal("PAYMENT_AMOUNT"), d == null ? null : d.toLocalDate(), r.getString("PAYMENT_METHOD"), r.getString("MEMBER_NO")));
                }
            }
        } catch (SQLException e) { error("결제 목록 조회", e); }
        return list;
    }
    public boolean update(Payment p) {
        String sql = "UPDATE PAYMENT SET PAYMENT_AMOUNT = ?, PAYMENT_DATE = ?, PAYMENT_METHOD = ?, MEMBER_NO = ? WHERE PAYMENT_NO = ?";
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return false;
            try (PreparedStatement s = c.prepareStatement(sql)) {
                s.setBigDecimal(1, p.getPaymentAmount()); s.setDate(2, Date.valueOf(p.getPaymentDate()));
                s.setString(3, p.getPaymentMethod()); s.setString(4, p.getMemberNo()); s.setString(5, p.getPaymentNo());
                return s.executeUpdate() > 0;
            }
        } catch (SQLException e) { error("결제 수정", e); return false; }
    }
    public boolean delete(String no) {
        try (Connection c = DBConnection.getConnection()) {
            if (c == null) return false;
            try (PreparedStatement s = c.prepareStatement("DELETE FROM PAYMENT WHERE PAYMENT_NO = ?")) { s.setString(1, no); return s.executeUpdate() > 0; }
        } catch (SQLException e) { error("결제 삭제", e); return false; }
    }
    private void bind(PreparedStatement s, Payment p) throws SQLException {
        s.setString(1, p.getPaymentNo()); s.setBigDecimal(2, p.getPaymentAmount()); s.setDate(3, Date.valueOf(p.getPaymentDate())); s.setString(4, p.getPaymentMethod()); s.setString(5, p.getMemberNo());
    }
    private void error(String task, SQLException e) { System.err.println(task + " 실패: " + e.getMessage()); }
}
