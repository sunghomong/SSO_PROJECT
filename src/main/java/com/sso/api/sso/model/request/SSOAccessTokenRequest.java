package com.sso.api.sso.model.request;

import lombok.Getter;
import lombok.Setter;

/**
 * SSOAccessTokenRequest
 * Desc : SSO 토큰 정보 request
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-01-06
 */

@Getter
@Setter
public class SSOAccessTokenRequest {

    /** code */
    private String code;

    private String redirectUri;

    private String clientId;

    private String clientSecret;

    private String grantType;

    private String tokenUri;

}