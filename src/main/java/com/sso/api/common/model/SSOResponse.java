package com.sso.api.common.model;

import com.sso.api.common.exception.SSOCode;
import lombok.Getter;
import lombok.Setter;

/**
 * SSOResponse
 * Desc : SSO response 공통 객체
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-02-12
 */

@Getter
@Setter
public class SSOResponse<T> {

    /** 결과 코드 */
    private String resultCode;
    /** 결과 메시지 */
    private String resultMessage;
    /** 데이터 */
    private T data;

    public SSOResponse(String resultCode, String resultMessage, T data) {
        this.resultCode = resultCode;
        this.resultMessage = resultMessage;
        this.data = data;
    }

    public SSOResponse(String resultCode, String resultMessage) {
        this.resultCode = resultCode;
        this.resultMessage = resultMessage;
    }

    public SSOResponse(SSOCode code, T data) {
        this.resultCode = code.getCode();
        this.resultMessage = code.getMessage();
        this.data = data;
    }
}