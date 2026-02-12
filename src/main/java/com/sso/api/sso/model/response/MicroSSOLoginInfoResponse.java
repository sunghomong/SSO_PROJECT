package com.sso.api.sso.model.response;

import lombok.Getter;
import lombok.Setter;

/**
 * MicroSSOLoginInfoResponse
 * Desc : Micro 전용 로그인 정보 response
 *
 * @author : kidco
 * @version : 1.0
 * Date : 2025-03-21
 */

@Getter
@Setter
public class MicroSSOLoginInfoResponse {

    /** 회원번호 */
    private String commonUserNo;
    /** 회원아이디 */
    private String userId;
    /** 회원이름 */
    private String userName;
    /** 회원번호 */
    private String userNo;
    /** 최종 비밀번호 변경일시 */
    private String lastPasswordChangeDt;
    /** 비밀번호 초기화일시 */
    private String pwdResetDt;
    /** 엑세스 토큰 */
    private String accessToken;
    /** OpenID */
    private String idToken;
    /** siemens gid PK */
    private String gid;
    /** 고객사 id */
    private String customerId;

}
