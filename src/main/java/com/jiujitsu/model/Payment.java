package com.jiujitsu.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {
    private final String paymentNo;
    private final BigDecimal paymentAmount;
    private final LocalDate paymentDate;
    private final String paymentMethod;
    private final String memberNo;

    public Payment(String paymentNo, BigDecimal paymentAmount, LocalDate paymentDate, String paymentMethod, String memberNo) {
        this.paymentNo = paymentNo;
        this.paymentAmount = paymentAmount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.memberNo = memberNo;
    }
    public String getPaymentNo() { return paymentNo; }
    public BigDecimal getPaymentAmount() { return paymentAmount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getMemberNo() { return memberNo; }
}
