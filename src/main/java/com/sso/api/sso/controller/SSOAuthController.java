package com.sso.api.sso.controller;

import com.sso.api.common.exception.SSOCode;
import com.sso.api.common.exception.SSOException;
import com.sso.api.common.model.SSOResponse;
import com.sso.api.sso.model.data.HcCommonUserVo;
import com.sso.api.sso.model.request.SSOAccessTokenRequest;
import com.sso.api.sso.model.request.SSOMicroAccessTokenRequest;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import com.sso.api.sso.model.response.SSOMicroTokenResponse;
import com.sso.api.sso.service.SSOAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * SSOAuthController (API)
 * Desc : SSO 인증 컨트롤러
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-05
 */

@RestController
@RequestMapping(value="/ssoAuth")
@Slf4j
public class SSOAuthController {

    private final SSOAuthService service;

    public SSOAuthController(SSOAuthService service) {
        this.service = service;
    }

    /**
     * SSO 로그인, 토큰 발급
     *
     * @param request redirect data (sso -> omni)
     * @return SSOAccessTokenResponse session 저장 용 response
     * */
    @PostMapping(value = "/getSSOLoginInfo")
    public SSOResponse<?> getSSOLoginInfo(@RequestBody SSOAccessTokenRequest request) {
        try {
            return new SSOResponse<>(SSOCode.OK,service.getSSOLoginInfo(request));
        } catch (SSOException se) {
            log.error("로그인 정보 조회 error code : {}", se.getCode());
            return new SSOResponse<>(SSOCode.fromCode(se.getCode()),null);
        }catch (Exception e) {
            log.error("로그인 정보 조회 (service err) : ", e);
            return new SSOResponse<>(SSOCode.SERVER_ERROR,null);
        }
    }

    /**
     * micro SSO 로그인 정보 조회 및 access Token 조회 컨트롤
     *
     * @param request accessToken request (omni -> micro sso server)
     * @return SSOSiemensLoginInfoResponse 로그인 정보, 토큰 정보
     * */
    @PostMapping(value = "/getMicroSSOLoginInfo")
    public SSOResponse<?> getMicroSSOLoginInfo(@RequestBody SSOMicroAccessTokenRequest request) {
        try {
            SSOMicroTokenResponse tokenResponse = service.getSSOMicroAccessToken(request);

            SSOLoginInfoResponse infoResponse = new SSOLoginInfoResponse();

            Map<String,Object> idTokenInfo = service.getIdTokenInfo(tokenResponse.getIdToken());
            Map<String,Object> params = new HashMap<>();

            String pk = (String) idTokenInfo.get("PK");

            params.put("pk",pk);

            HcCommonUserVo userVo = service.getCommonUserInfo(params);

            /* default */
            infoResponse.setIdToken(tokenResponse.getIdToken());
            infoResponse.setAccessToken(tokenResponse.getAccessToken());
            infoResponse.setPk(pk);

            if (ObjectUtils.isEmpty(userVo)) { // 등록 되어 있지 않는 회원
                return new SSOResponse<>(SSOCode.REQUIRED_JOIN_USER,infoResponse);
            }

//            if (StringUtils.isEmpty(userVo.getCommonUserNo())) { // 자동 매핑 대상자
//                RegUserRequest regUserRequest = new RegUserRequest();

//                regUserRequest.setUserCi(vo.getUserCi());
//                regUserRequest.setCustomerId(rosterVo.getCUSTOMER_ID());
//                regUserRequest.setCommonUserNo(Integer.parseInt(vo.getCommonUserNo()));
//
//                regUserService.regUserAndCustomerMap(regUserRequest);
//
//                infoResponse.setCustomerId(regUserRequest.getCustomerId());
//                infoResponse.setUserNo(String.valueOf(regUserRequest.getUserNo()));
//            } else {
//                infoResponse.set(vo.getCustomerId());
//                infoResponse.setUserNo(vo.getUserNo());
//            }

            /* 최신 검진 대상자 정보에 휴대폰 번호 또는 userNo 정보 없을 경우 업데이트 처리 */
//            if (StringUtils.isEmpty(rosterVo.getMOBILE_NO()) || rosterVo.getUSER_NO() == 0) {
//                service.updateCheckUpRosterInfo(vo.getMobileNo(),rosterVo.getCUSTOMER_ID(),gid,infoResponse.getUserNo());
//            }

            infoResponse.setCommonUserNo(userVo.getCommonUserNo());
            infoResponse.setUserName(userVo.getUserName());
            infoResponse.setUserId(userVo.getUserId());

            return new SSOResponse<>(SSOCode.OK,infoResponse);
        } catch (SSOException se) {
            log.error("[sso micro] 로그인 정보 조회 error code : {}", se.getCode());
            return new SSOResponse<>(SSOCode.fromCode(se.getCode()),null);
        }catch (Exception e) {
            log.error("[sso siemens]로그인 정보 조회 (service err) : ", e);
            return new SSOResponse<>(SSOCode.SERVER_ERROR,null);
        }
    }

}