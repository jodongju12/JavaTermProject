
package com.jiujitsu.model;

import java.time.LocalDate;

public class Member {

    private String memberNo;
    private String name;
    private LocalDate birthDate;
    private String phone;
    private String address;
    private LocalDate joinDate;
    private String currentBelt;

    public Member(String memberNo, String name,
                  LocalDate birthDate, String phone,
                  String address, LocalDate joinDate,
                  String currentBelt) {

        this.memberNo = memberNo;
        this.name = name;
        this.birthDate = birthDate;
        this.phone = phone;
        this.address = address;
        this.joinDate = joinDate;
        this.currentBelt = currentBelt;
    }

    public String getMemberNo() {
        return memberNo;
    }

    public String getName() {
        return name;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public String getCurrentBelt() {
        return currentBelt;
    }
}
