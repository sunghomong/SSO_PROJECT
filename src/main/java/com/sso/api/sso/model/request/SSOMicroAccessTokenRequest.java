package com.sso.api.sso.model.request;

import lombok.Getter;
import lombok.Setter;

/**
 * SSOMicroAccessTokenRequest
 * Desc : SSO Micro 토큰 정보 request
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-21
 */

@Getter
@Setter
public class SSOMicroAccessTokenRequest {

    /** end point (required) */
    private String tenant;
    /** 클라이언트 id (required) */
    private String clientId;
    /** OIDC 범위 (profile, openid, email) (null able) */
    private String scope;
    /** authorization_code (권한부여에서 받은 code 값) (required)  */
    private String code;
    /** authorization_code 를 획득하는 데 사용된 것과 동일한 redirect_uri (required) */
    private String redirectUri;
    /** authorization_code */
    private String grantType;
    /** authorization_code 를 가져오는 데 사용된 것과 동일한 code_verifier 입니다.
     * PKCE 를 인증 코드 부여 요청에 사용한 경우에 필요 (권장) */
    private String codeVerifier;
    /** 클라이언트 비밀번호 */
    private String clientSecret;

    private String tokenUri;
    /** 마이크로소프트 url */
    private String microsoftUrl;
}
