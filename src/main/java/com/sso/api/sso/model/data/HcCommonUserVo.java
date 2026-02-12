package com.sso.api.sso.model.data;

import lombok.Getter;
import lombok.Setter;

/**
 * HcCommonUserVo
 * Desc : HC_USER_COMMON
 *
 * @version : 1.0
 * Date : 2025-01-07
 */

@Getter
@Setter
public class HcCommonUserVo {

    /** 회원번호 */
    private String commonUserNo;
    /** 회원아이디 */
    private String userId;
    /** 로그인비밀번호 */
    private String loginPassword;
    /** 휴대폰번호 */
    private String mobileNo;
    /** 생년월일 */
    private String birthday;
    /** 성별코드 */
    private String genderCd;
    /** 회원이름 */
    private String userName;
    /** 이메일 */
    private String email;
    /** 주소 */
    private String address;
    /** 상세주소 */
    private String addressDetail;
    /** 우편번호 */
    private String zipCd;
    /** 서비스동의 */
    private String serviceTermsOfUse;
    /** 개인정보처리방침 */
    private String privacyPolicy;
    /** SMS 안내수신여부 */
    private String smsGuideReceiveYn;
    /** SMS 이벤트수신여부 */
    private String smsEventReceiveYn;
    /** 이메일안내수신여부 */
    private String emailGuideReceiveYn;
    /** 이메일이벤트수신여부 */
    private String emailEventReceiveYn;
    /** 가입일시 */
    private String joinDt;
    /** 회원상태 */
    private String userSt;
    /** 전화번호 */
    private String phoneNo;
    /** 회원 CI */
    private String userCi;
    /** 회원 DI */
    private String userDi;
    /** 내국인여부 */
    private String domesticYn;
    /** 마지막 비밀번호 변경일시 */
    private String lastPasswordChangeDta;
    /** 이용약관 동의 목록 */
    private String agreeTermsList;
    /** 비밀번호 초기화일시 */
    private String pwdResetDt;
    /** 마케팅 정보 동의 */
    private String marketingAgrYn;
    /** 최종 비밀번호 변경일시 */
    private String lastPasswordChangeDt;
    /** 휴면계정 여부 */
    private String dormantYn;
    /** 로그인 일시 */
    private String loginDt;
    /** SSO 통합 유저 여부 */
    private String ssoCommonUserYn;
    /** SSO 최초 유저 진행 여부 */
    private String ssoFirstUserYn;
    /** siemens 전용 gid (PK) */
    private String userGid;

    /* HC_USER DTO */
    /** 고객사 id */
    private String customerId;
    /** 회원 번호 */
    private String userNo;

}