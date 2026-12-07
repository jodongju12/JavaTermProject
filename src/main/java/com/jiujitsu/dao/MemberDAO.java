
package com.jiujitsu.dao;

import com.jiujitsu.db.DBConnection;
import com.jiujitsu.model.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    // 회원 등록
    public boolean insert(Member member) {

        String sql = "INSERT INTO MEMBER VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getMemberNo());
            pstmt.setString(2, member.getName());
            pstmt.setDate(3, Date.valueOf(member.getBirthDate()));
            pstmt.setString(4, member.getPhone());
            pstmt.setString(5, member.getAddress());
            pstmt.setDate(6, Date.valueOf(member.getJoinDate()));
            pstmt.setString(7, member.getCurrentBelt());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 회원 전체 조회
    public List<Member> findAll() {

        List<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM MEMBER ORDER BY MEMBER_NO";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                members.add(new Member(
                        rs.getString("MEMBER_NO"),
                        rs.getString("NAME"),
                        rs.getDate("BIRTH_DATE").toLocalDate(),
                        rs.getString("PHONE"),
                        rs.getString("ADDRESS"),
                        rs.getDate("JOIN_DATE").toLocalDate(),
                        rs.getString("CURRENT_BELT")
                ));
            }

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
        }

        return members;
    }

    // 회원 정보 수정
    public boolean update(Member member) {

        String sql = """
                UPDATE MEMBER
                SET NAME = ?,
                    BIRTH_DATE = ?,
                    PHONE = ?,
                    ADDRESS = ?,
                    JOIN_DATE = ?,
                    CURRENT_BELT = ?
                WHERE MEMBER_NO = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getName());
            pstmt.setDate(2, Date.valueOf(member.getBirthDate()));
            pstmt.setString(3, member.getPhone());
            pstmt.setString(4, member.getAddress());
            pstmt.setDate(5, Date.valueOf(member.getJoinDate()));
            pstmt.setString(6, member.getCurrentBelt());
            pstmt.setString(7, member.getMemberNo());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException | NullPointerException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 회원 삭제
    public boolean delete(String memberNo) {

        String sql = "DELETE FROM MEMBER WHERE MEMBER_NO = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, memberNo);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
