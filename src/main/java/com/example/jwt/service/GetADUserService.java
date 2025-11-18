package com.example.jwt.service;


import com.example.jwt.dao.GetADUserDao;
import com.example.jwt.dto.GetADUserRequest;
import com.example.jwt.dto.GetADUserResponse;
import com.example.jwt.entity.GetADUserEntity;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;



@Service
public class GetADUserService {

    private final RestTemplate restTemplate; //用restTemplate呼叫外部api
    private final GetADUserDao getADUserDao;

    public GetADUserService(RestTemplate restTemplate, GetADUserDao getADUserDao) { //注入 讓Service可以呼叫LDAP Service
        this.restTemplate = restTemplate;
        this.getADUserDao = getADUserDao;
    }

    public GetADUserResponse getADUser(GetADUserRequest req){

        String url = "http://192.168.1.27:8081/ldapService/auth/microsoft/getADUser";

        HttpHeaders headers = new HttpHeaders(); //建立一個header物件
        headers.setContentType(MediaType.APPLICATION_JSON); //送出的是JSON的body

        HttpEntity<GetADUserRequest> entity = new HttpEntity<>(req, headers); //封裝Request Body+Header送給RestTemple

        ResponseEntity<GetADUserResponse> response =
                restTemplate.postForEntity(
                        url,  //API URL
                        entity,  //body+headers
                        GetADUserResponse.class   //回傳時JSON要轉成甚麼物件
                );

       GetADUserResponse body = response.getBody();  //只取出body

        if (body != null && body.getData() != null && !body.getData().isEmpty()) {

            GetADUserResponse.DataItem ad = body.getData().get(0);

            GetADUserEntity user = new GetADUserEntity();
            user.setUserName(ad.getUserName());
            user.setUserAccount(ad.getUserAccount());
            user.setMail(ad.getMail());
            user.setPhone(ad.getPhone());
            user.setSearchBase(ad.getSearchBase());

            getADUserDao.save(user);


        }

        return body;
    }
}
