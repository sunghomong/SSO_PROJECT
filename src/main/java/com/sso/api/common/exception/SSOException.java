package com.sso.api.common.exception;

import lombok.Getter;

import java.io.Serial;

/**
 * SSOException
 * Desc : SSO exception controller
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2024-12-18
 */

@Getter
public class SSOException extends Exception {

    @Serial
    private static final long serialVersionUID = -4864185459566844601L;

    private final String code;
    private final String message;

    public SSOException(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public SSOException(SSOCode code) {
        this.code = code.getCode();
        this.message = code.getMessage();
    }

}
