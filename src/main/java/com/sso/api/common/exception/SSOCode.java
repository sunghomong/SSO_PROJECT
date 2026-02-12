package com.sso.api.common.exception;

import lombok.Getter;

/**
 * SSOAuthMessageConstant
 * Desc : SSOAuth 인증 return result code
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-05
 */
@Getter
public enum SSOCode {
    OK("SSO-0000","정상적으로 처리되었습니다."),
    DATA_ERROR("SSO-4000","데이터 오류가 발생했습니다. "),
    COMMON_USER_NOT_EXIST("SSO-4001","존재하지 않는 통합 회원 입니다. 회원가입을 진행해 주세요."),
    REQUIRED_DATA_NULL("SSO-4003","필수 입력 파라미터가 누락되었습니다. (required data is null)"),
    BAD_REQUEST("SSO-6000","bad request"),
    INVALID_DATA("SSO-6001","Invalid Data error"),
    DUPLICATE_ERROR("SSO-6002","Duplicate error"),
    NOT_FOUNT_ERROR("SSO-6004","not found error"),
    TOKEN_ERROR("SSO-6005","인증 실패 혹은 인증 토큰 정보 없음"),
    ACCOUNT_ERROR("SSO-6006","요청에 주체가 되는 계정이 없음"),
    TOKEN_DATA_NULL("SSO-6007", "토큰 값이 누락되었습니다. (token data is null)"),
    REQUIRED_JOIN_USER("SSO-6008", "회원 가입 후 이용해주시기 바랍니다. (user is not exist)"),
    CHECKUP_ROSTER_NOT_EXIST("SSO-6009", "검진 대상자 등록 후 이용해주시기 바랍니다."),
    DB_ERROR("SSO-9997", "내부 데이터 조회 중 에러가 발생했습니다."),
    ERROR_CODE_NOT_EXIST("SSO-9998", "미등록된 에러 코드 입니다. 관리자에게 문의하세요."),
    SERVER_ERROR("SSO-9999", "서버 처리 중 에러가 발생했습니다. 관리자에게 문의하세요.");


    private final String code;
    private final String message;

    SSOCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static SSOCode fromCode(String code) {

        for (SSOCode constant : values()) {
            if (constant.code.equals(code)) {
                return constant;
            }
        }

        return ERROR_CODE_NOT_EXIST;
    }
}
