package com.sso.api.sso.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sso.api.common.exception.SSOCode;
import com.sso.api.common.exception.SSOException;
import com.sso.api.common.util.SSOUtil;
import com.sso.api.sso.model.request.SSOAccessTokenRequest;
import com.sso.api.sso.model.request.SSOMicroAccessTokenRequest;
import com.sso.api.sso.model.response.SSOAccessTokenResponse;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import com.sso.api.sso.model.data.HcCommonUserVo;
import com.sso.api.sso.model.response.SSOMicroTokenResponse;
import com.sso.api.sso.service.SSOAuthService;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * SSOAuthService
 * Desc : SSO 인증 서비스
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-05
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class SSOAuthServiceImpl implements SSOAuthService {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final RestTemplate restTemplate = new RestTemplate();

    /**
     * login 정보 전달을 위한 서비스
     * 1 dept : 토큰 발급
     * 2 dept : 내부 회원 DB 싱크 조회
     *
     * @param request redirect data
     * */
    @Override
    public SSOLoginInfoResponse getSSOLoginInfo(SSOAccessTokenRequest request) throws SSOException, IOException {
        SSOAccessTokenResponse response = getAccessToken(request);

        if (StringUtils.isEmpty(response.getAccessToken())) {
            throw new SSOException(SSOCode.REQUIRED_DATA_NULL);
        }

        Map<String,Object> map = SSOUtil.getTokenMap(response.getAccessToken());
        Map<String,Object> params = new HashMap<>();

        /* key cloak 에서 전달해주는 데이터에 따라 내부 데이터 조회 */
        params.put("ci",map.get("CI"));
        params.put("userId",map.get("omni_id"));

        HcCommonUserVo vo = getCommonUserInfo(params);

        if (vo != null) {
            SSOLoginInfoResponse infoResponse = new SSOLoginInfoResponse();

            infoResponse.setCommonUserNo(vo.getCommonUserNo());
            infoResponse.setUserName(vo.getUserName());
            infoResponse.setUserId(vo.getUserId());
            infoResponse.setAccessToken(response.getAccessToken());
            infoResponse.setIdToken(response.getIdToken());

            return infoResponse;
        } else{
            log.error("존재하지 않는 회원 회원가입 필요함");
            throw new SSOException(SSOCode.COMMON_USER_NOT_EXIST);
        }
    }

    /**
     * 내부 DB 조회 후 해당 회원 정보 세팅 서비스
     * */
    @Override
    public HcCommonUserVo getCommonUserInfo(Map<String, Object> params) {
        /* 임시 */
        HcCommonUserVo vo = new HcCommonUserVo();

        vo.setCommonUserNo("회원번호");
        vo.setUserName("회원이름");
        vo.setUserId("회원아이디");

        return vo;
    }


    /**
     * access token 발급
     *
     * @param request redirect data
     * */
    public SSOAccessTokenResponse getAccessToken(SSOAccessTokenRequest request) throws SSOException {
        String uri = request.getTokenUri();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", request.getGrantType());
        params.add("code", request.getCode());
        params.add("redirect_uri", request.getRedirectUri());
        params.add("client_id", request.getClientId());
        params.add("client_secret", request.getClientSecret());

        return sendRequest(uri,params,SSOAccessTokenResponse.class,headers);
    }

    /**
     * 전송하는 유틸리티 메서드
     *
     * @param <T>          응답 타입
     * @param url          요청 URL
     * @param request      요청 객체
     * @param responseType 응답 타입 objectMapper.readValue
     * @return NicePayResponse<T>
     */
    private static <M, T> T sendRequest(String url, M request, Class<T> responseType,HttpHeaders headers) throws SSOException {
        try {
            HttpEntity<M> entity = new HttpEntity<>(request, headers);

            log.info("[sso] request url: {}", url);
            log.info("[sso] request entity: {}", entity);

            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            log.info("[sso] responseEntity: {}", responseEntity);

            String responseBody = responseEntity.getBody();

            return objectMapper.readValue(responseBody, responseType);
        } catch (Exception e) {
            log.error("[sso] api 요청 실패 : ", e);
            throw new SSOException(SSOCode.SERVER_ERROR);
        }
    }

    /**
     * micro 인증 oauth 요청
     *
     * @param request SSOSiemensAccessTokenRequest
     * @return token info
     * */
    @Override
    public SSOMicroTokenResponse getSSOMicroAccessToken(SSOMicroAccessTokenRequest request) throws SSOException {
        String uri = request.getMicrosoftUrl() + "/" + request.getTenant() + request.getTokenUri();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", request.getClientId());
//        params.add("scope", request.getScope());
        params.add("code", request.getCode());
        params.add("redirect_uri", request.getRedirectUri());
        params.add("grant_type", request.getGrantType());
        params.add("code_verifier", request.getCodeVerifier());
        params.add("client_secret", request.getClientSecret());

        SSOMicroTokenResponse response = sendRequest(uri,params, SSOMicroTokenResponse.class,headers);

        /* error check */
        if (StringUtils.isNotBlank(response.getError())) {
            log.error("[sso siemens] token error cd : {}, error msg : {}", response.getError(), response.getErrorDescription());
            throw new SSOException(response.getError(),response.getErrorDescription());
        }

        /* validate check */
        if (StringUtils.isBlank(response.getAccessToken()) || StringUtils.isBlank(response.getIdToken())) {
            log.error("[sso siemens] token error accessToken : {}, idToken, {}", response.getAccessToken(), response.getIdToken());
            throw new SSOException(SSOCode.TOKEN_DATA_NULL);
        }

        return response;
    }

    /**
     * idToken 내부 데이터 Map 으로 파싱 후 전달 해주는 서비스
     *
     * @param idToken ID TOKEN
     * */
    @Override
    public Map<String, Object> getIdTokenInfo(String idToken) throws SSOException {
        try {
            Map<String,Object> idTokenInfo = SSOUtil.getTokenMap(idToken);

            /* required param check */
            if (ObjectUtils.isEmpty(idTokenInfo.get("PK"))) {
                log.error("[sso micro] 존재하지 않는 PK 값");
                throw new SSOException(SSOCode.COMMON_USER_NOT_EXIST);
            }

            return idTokenInfo;
        } catch (SSOException se) {
            throw se;
        }catch (Exception e) {
            log.error("[sso siemens] id token 조회 오류 ", e);
            throw new SSOException(SSOCode.SERVER_ERROR);
        }
    }
}