package com.example.jwt.entity;

import lombok.Data;

@Data
public class GetADUserEntity {

    private Integer id;
    private String userName;
    private String userAccount;
    private String mail;
    private String phone;
    private String searchBase;
}
