
package com.jiujitsu.dao;

import com.jiujitsu.db.DBConnection;
import com.jiujitsu.model.Promotion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PromotionDAO {

 // 승급 등록
 public boolean insert(Promotion p) {
  String sql = "INSERT INTO PROMOTION " +
          "(PROMOTION_NO, BEFORE_BELT, AFTER_BELT, PROMOTION_DATE, MEMBER_NO) " +
          "VALUES (?, ?, ?, ?, ?)";

  try (Connection conn = DBConnection.getConnection()) {
   if (conn == null) return false;

   try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    bind(pstmt, p);
    return pstmt.executeUpdate() > 0;
   }

  } catch (SQLException e) {
   error("승급 등록", e);
   return false;
  }
 }

 // 승급 목록 조회
 public List<Promotion> findAll() {
  List<Promotion> list = new ArrayList<>();

  String sql = "SELECT PROMOTION_NO, BEFORE_BELT, AFTER_BELT, " +
          "PROMOTION_DATE, MEMBER_NO " +
          "FROM PROMOTION " +
          "ORDER BY PROMOTION_DATE DESC, PROMOTION_NO";

  try (Connection conn = DBConnection.getConnection()) {
   if (conn == null) return list;

   try (PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery()) {

    while (rs.next()) {
     java.sql.Date date =
             rs.getDate("PROMOTION_DATE");

     Promotion promotion = new Promotion(
             rs.getString("PROMOTION_NO"),
             rs.getString("BEFORE_BELT"),
             rs.getString("AFTER_BELT"),
             date == null ? null : date.toLocalDate(),
             rs.getString("MEMBER_NO")
     );

     list.add(promotion);
    }
   }

  } catch (SQLException e) {
   error("승급 조회", e);
  }

  return list;
 }

 // 승급 정보 수정
 public boolean update(Promotion p) {
  String sql = "UPDATE PROMOTION SET " +
          "BEFORE_BELT = ?, " +
          "AFTER_BELT = ?, " +
          "PROMOTION_DATE = ?, " +
          "MEMBER_NO = ? " +
          "WHERE PROMOTION_NO = ?";

  try (Connection conn = DBConnection.getConnection()) {
   if (conn == null) return false;

   try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

    pstmt.setString(1, p.getBeforeBelt());
    pstmt.setString(2, p.getAfterBelt());

    if (p.getPromotionDate() == null) {
     pstmt.setNull(3, java.sql.Types.DATE);
    } else {
     pstmt.setDate(
             3,
             java.sql.Date.valueOf(p.getPromotionDate())
     );
    }

    pstmt.setString(4, p.getMemberNo());
    pstmt.setString(5, p.getPromotionNo());

    return pstmt.executeUpdate() > 0;
   }

  } catch (SQLException e) {
   error("승급 수정", e);
   return false;
  }
 }

 // 승급 정보 삭제
 public boolean delete(String promotionNo) {
  String sql = "DELETE FROM PROMOTION WHERE PROMOTION_NO = ?";

  try (Connection conn = DBConnection.getConnection()) {
   if (conn == null) return false;

   try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, promotionNo);
    return pstmt.executeUpdate() > 0;
   }

  } catch (SQLException e) {
   error("승급 삭제", e);
   return false;
  }
 }

 // SQL 데이터 설정
 private void bind(PreparedStatement pstmt, Promotion p)
         throws SQLException {

  pstmt.setString(1, p.getPromotionNo());
  pstmt.setString(2, p.getBeforeBelt());
  pstmt.setString(3, p.getAfterBelt());

  if (p.getPromotionDate() == null) {
   pstmt.setNull(4, java.sql.Types.DATE);
  } else {
   pstmt.setDate(
           4,
           java.sql.Date.valueOf(p.getPromotionDate())
   );
  }

  pstmt.setString(5, p.getMemberNo());
 }

 // 오류 메시지 출력
 private void error(String title, SQLException e) {
  System.err.println(title + " 실패: " + e.getMessage());
 }
}
