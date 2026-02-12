package com.sso.api.sso.model.response;

import lombok.Getter;
import lombok.Setter;

/**
 * SSOLoginInfoResponse
 * Desc : session 저장을 위한 response
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-01-07
 */

@Getter
@Setter
public class SSOLoginInfoResponse {

    /** 회원번호 */
    private String commonUserNo;
    /** 회원아이디 */
    private String userId;
    /** 회원이름 */
    private String userName;
    /** 엑세스 토큰 */
    private String accessToken;
    /** OpenID */
    private String idToken;
    /** micro 제공 user 판별 pk 값 */
    private String pk;


}