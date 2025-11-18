package com.example.jwt.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
@Data
public class GetADUserRequest {

    @JsonProperty("TLS")
    private boolean TLS;

    @JsonProperty("LDAPS")
    private boolean LDAPS;

    @JsonProperty("IP")
    private String IP;

    @JsonProperty("ServiceAccount")
    private String ServiceAccount;

    @JsonProperty("ServicePassword")
    private String ServicePassword;

    @JsonProperty("searchBase")
    private List<SearchBase> searchBase;


    @Data
    public static class SearchBase {
        @JsonProperty("adIPSettingID")
        private String adIPSettingID;

        @JsonProperty("adSearchBase")
        private String adSearchBase;
    }
}