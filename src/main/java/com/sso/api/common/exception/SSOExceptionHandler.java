package com.sso.api.common.exception;

import com.sso.api.common.model.SSOResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * NicePayExceptionHandler
 * Desc : comment
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2024-12-18
 */

@RestControllerAdvice
public class SSOExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(SSOExceptionHandler.class);

    /** Exception : 500 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<SSOResponse<?>> handleException(Exception ex) {
        logger.error("[ SSOExceptionHandler Error ] : ", ex);
        return new ResponseEntity<>(
                new SSOResponse<>(SSOCode.SERVER_ERROR.getCode(), SSOCode.SERVER_ERROR.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
