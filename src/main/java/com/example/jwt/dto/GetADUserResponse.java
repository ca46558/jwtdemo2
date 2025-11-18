package com.example.jwt.dto;

import lombok.Data;

import java.util.List;
@Data
public class GetADUserResponse {

    private String version;
    private String dateTimeUTC;
    private String transactionInvoice;
    private String message;
    private boolean result;
    private List<DataItem> data;

    @Data
    public static class DataItem{
        private String userName;
        private String userAccount;
        private String mail;
        private String phone;
        private String searchBase;
    }

}
