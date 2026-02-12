package com.sso.api.sso.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * SSOMicroTokenResponse
 * Desc : SSO Micro 전용 토큰 response
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-21
 */

@Getter
@Setter
@NoArgsConstructor
public class SSOMicroTokenResponse {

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

    /** 오류 코드 */
    @JsonProperty("error")
    private String error;

    /** 오류 설명 */
    @JsonProperty("error_description")
    private String errorDescription;

    /** 오류 코드 목록 */
    @JsonProperty("error_codes")
    private List<Integer> errorCodes;

    /** 오류가 발생한 시간 */
    @JsonProperty("timestamp")
    private String timestamp;

    /** 요청 추적 ID */
    @JsonProperty("trace_id")
    private String traceId;

    /** 요청 상관 ID */
    @JsonProperty("correlation_id")
    private String correlationId;
}
