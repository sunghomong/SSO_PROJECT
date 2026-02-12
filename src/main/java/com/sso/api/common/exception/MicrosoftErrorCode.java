package com.sso.api.common.exception;

import lombok.Getter;

/**
 * MicrosoftErrorCode
 * Desc : 권한 부여 엔드포인트 오류에 대한 오류 코드 내용
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-21
 */

@Getter
public enum MicrosoftErrorCode {

    SUCCESS("success","성공"),
    INVALID_REQUEST("invalid_request", "프로토콜 오류(필수 매개 변수 누락)"),
    UNAUTHORIZED_CLIENT("unauthorized_client", "클라이언트 애플리케이션이 인증 코드를 요청할 수 없음"),
    ACCESS_DENIED("access_denied", "리소스 소유자가 동의 거부"),
    UNSUPPORTED_RESPONSE_TYPE("unsupported_response_type", "권한 부여 서버가 요청에 해당 응답 형식을 지원하지 않음"),
    SERVER_ERROR("server_error", "서버에 예기치 않은 오류 발생"),
    TEMPORARILY_UNAVAILABLE("temporarily_unavailable", "서버가 일시적으로 사용량이 많아 요청을 처리할 수 없음"),
    INVALID_RESOURCE("invalid_resource", "대상 리소스가 존재하지 않거나 올바르게 구성되지 않음"),
    LOGIN_REQUIRED("login_required", "사용자가 너무 많거나 없음"),
    INTERACTION_REQUIRED("interaction_required", "요청을 위해 사용자 상호 작용이 필요함"),
    ERROR_CODE_NOT_EXIST("error_code_not_exist", "미등록된 에러 코드");

    private final String code;
    private final String message;

    MicrosoftErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static MicrosoftErrorCode fromCode(String code) {

        for (MicrosoftErrorCode constant : values()) {
            if (constant.code.equals(code)) {
                return constant;
            }
        }

        return ERROR_CODE_NOT_EXIST;
    }
}
