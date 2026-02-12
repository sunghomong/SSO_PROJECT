package com.sso.api.sso.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * SSOAccessTokenResponse
 * Desc : SSO 토큰 response
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-01-06
 */

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SSOAccessTokenResponse {

    /** 엑세스 토큰 */
    @JsonProperty("access_token")
    private String accessToken;
    /** 재 발급 토큰 */
    @JsonProperty("refresh_token")
    private String refreshToken;
    /** OpenID */
    @JsonProperty("id_token")
    private String idToken;
    /** 토큰의 타입 */
    @JsonProperty("token_type")
    private String tokenType;
    /** 접근 권한 범위 */
    @JsonProperty("scope")
    private String scope;
    /** 유효 시간 */
    @JsonProperty("expires_in")
    private String expiresIn;

}