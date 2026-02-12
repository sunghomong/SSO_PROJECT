package com.sso.api.sso.service.impl;

import com.sso.api.common.model.SSOResponse;
import com.sso.api.common.util.SSOUtil;
import com.sso.api.common.util.ServerConnector;
import com.sso.api.sso.model.request.SSOMicroAccessTokenRequest;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import com.sso.api.sso.service.ClientMicroService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClientMicroServiceImpl implements ClientMicroService {

    private final ServerConnector conn;

    private String redirectUri;
    private String state;
    private String codeVerifier;
    @Value("${micro.client-id}")
    String clientId;
    @Value("${micro.tenant-id}")
    String tenantId;
    @Value("${micro.client-secret}")
    String clientSecret;
    @Value("${micro.redirect-urn}")
    String redirectUrn;
    @Value("${micro.microsoft-url}")
    String microsoftUrl;
    @Value("${micro.token-urn}")
    String tokenUri;
    @Value("${micro.microsoft-scope}")
    String scope;
    @Value("${micro.response-mode}")
    String responseMode;
    @Value("${micro.response-type}")
    String responseType;
    @Value("${micro.grant_type}")
    String grantType;
    @Value("${micro.code-challenge-method}")
    String codeChallengeMethod;
    @Value("${micro.auth-urn}")
    String authUrn;

    /* redirectUri, state 세팅 */
    private void setMicroSSOAuthSetting(String uri, String state,String codeVerifier) {
        this.redirectUri = uri;
        this.state = state;
        this.codeVerifier = codeVerifier;
    }

    /**
     * 지멘스 SSO 인증 정보 url 전달
     * */
    @Override
    public String getMicroAzureSSOLoginRedirectUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {
         String redirectUrl = SSOUtil.getBaseUrl(request) + redirectUrn;

         String codeVerifier = SSOUtil.generateCodeVerifier64Byte();
         String codeChallenge = SSOUtil.generateCodeChallenge(codeVerifier);

         setMicroSSOAuthSetting(redirectUrl,getState(request,response),codeVerifier);
         String encodedScope = URLEncoder.encode(scope, StandardCharsets.UTF_8).replace("+", "%20");

         String authUrl = microsoftUrl + "/"
                 + tenantId + authUrn
                 + "?client_id=" + clientId
                 + "&response_type=" + responseType
                 + "&redirect_uri=" + redirectUri
                 + "&response_mode=" + responseMode
                 + "&scope=" + encodedScope
                 + "&state=" + state
                 + "&code_challenge=" + codeChallenge
                 + "&code_challenge_method=" + codeChallengeMethod;

         log.debug("authUrl : {}", authUrl);
         return authUrl;
    }

    /**
     * state 세팅
     *
     * @param response HttpServletResponse
     * @return state
     * */
    private String getState(HttpServletRequest request,HttpServletResponse response) {
        /* 기존 쿠키 삭제 */
        SSOUtil.clearCookie(request,response,"state");

        /* 새로 state 값 설정 */
        String text = SSOUtil.generateRandomValue(10);
        String stateText = URLEncoder.encode("secret=" + text, StandardCharsets.UTF_8);

        /* 새로운 쿠키 생성 */
        Cookie cookie = new Cookie("state", stateText);
        cookie.setMaxAge(60*60);
        cookie.setPath("/");
        response.addCookie(cookie);
        log.debug("state : {} ", stateText);

        return stateText;
    }

    /**
     * ssoLogin 정보 조회
     *
     * @param code private code
     * @return SSOLoginInfoResponse
     * */
    @Override
    public SSOResponse<SSOLoginInfoResponse> getMicroSSOLoginInfo(String code) {
        SSOMicroAccessTokenRequest request = new SSOMicroAccessTokenRequest();

        request.setTenant(tenantId);
        request.setClientId(clientId);
        request.setCode(code);
        request.setClientSecret(clientSecret);
        request.setRedirectUri(redirectUri);
        request.setGrantType(grantType);
        request.setScope(scope);
        request.setTokenUri(tokenUri);
        request.setMicrosoftUrl(microsoftUrl);
        request.setCodeVerifier(codeVerifier);

        return conn.sendRequest(
                "/ssoSiemensAuth/getMicroSSOLoginInfo",
                request,
                new ParameterizedTypeReference<SSOResponse<SSOLoginInfoResponse>>() {}
        );
    }

    /**
     * client session 세팅 서비스 default
     *
     * @param data SSO 인증 후 내부 DB 조회 값
     * */
    @Override
    public void setSessionMicroSSOLoginInfo(SSOLoginInfoResponse data, HttpSession session) {
        session.setAttribute("commonUserNo", data.getCommonUserNo());
        session.setAttribute("ssoAccessToken", data.getAccessToken());
        session.setAttribute("ssoIdToken", data.getIdToken());
        session.setAttribute("userName", data.getUserName());
        session.setAttribute("userId", data.getUserId());
    }
}
