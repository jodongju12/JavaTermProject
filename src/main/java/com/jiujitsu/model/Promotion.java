package com.jiujitsu.model;
import java.time.LocalDate;
public class Promotion {
 private final String promotionNo, beforeBelt, afterBelt, memberNo; private final LocalDate promotionDate;
 public Promotion(String promotionNo,String beforeBelt,String afterBelt,LocalDate promotionDate,String memberNo){this.promotionNo=promotionNo;this.beforeBelt=beforeBelt;this.afterBelt=afterBelt;this.promotionDate=promotionDate;this.memberNo=memberNo;}
 public String getPromotionNo(){return promotionNo;} public String getBeforeBelt(){return beforeBelt;} public String getAfterBelt(){return afterBelt;} public LocalDate getPromotionDate(){return promotionDate;} public String getMemberNo(){return memberNo;}
}
