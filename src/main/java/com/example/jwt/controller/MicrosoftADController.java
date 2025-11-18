package com.example.jwt.controller;

import com.example.jwt.dto.GetADUserRequest;
import com.example.jwt.dto.GetADUserResponse;
import com.example.jwt.service.GetADUserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ldapService/auth/microsoft")
public class MicrosoftADController {

    private final GetADUserService getADUserService;

    public MicrosoftADController(GetADUserService getADUserService) {
        this.getADUserService = getADUserService;
    }

    @PostMapping("/getADUser")
    public GetADUserResponse getADUser(@RequestBody GetADUserRequest req) {
        return getADUserService.getADUser(req);
    }

}
