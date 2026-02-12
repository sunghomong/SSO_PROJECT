package com.sso.api.sso.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * Oauth2Info
 * Desc : comment
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2024-12-04
 */

@Getter
@Setter
public class Oauth2Info {
    // TODO state 로 내부 session 처리 ??

    /** code PK for token */
    private String code;
    /** 상태값 */
    private String state;
    /** error */
    private String error;
    /** error msg */
    private String error_description;
    /** KMI 페이지 session 정보 */
    private String session_state;
    /** Issuer URL */
    @JsonProperty(value = "iss")
    private String iss;

}
