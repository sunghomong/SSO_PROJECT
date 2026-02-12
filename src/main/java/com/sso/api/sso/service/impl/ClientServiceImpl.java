package com.sso.api.sso.service.impl;

import com.sso.api.common.model.SSOResponse;
import com.sso.api.common.util.SSOUtil;
import com.sso.api.common.util.ServerConnector;
import com.sso.api.sso.model.request.SSOAccessTokenRequest;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import com.sso.api.sso.service.ClientService;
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

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientServiceImpl implements ClientService {

    private static final String apiUrl = "http://localhost:8080/";

    private static final RestTemplate restTemplate = new RestTemplate();

    private String redirectUri;
    private String state;
    @Value("${keycloak.client-id}")
    private String clientId;
    @Value("${keycloak.client-secret}")
    private String clientSecret;
    @Value("${keycloak.authorization-uri}")
    private String authorizationUri;
    @Value("${keycloak.token-uri}")
    private String tokenUri;
    @Value("${keycloak.user-info-uri}")
    private String userInfoUri;
    @Value("${keycloak.jwk-set-uri}")
    private String jwkSetUri;
    @Value("${keycloak.issuer-uri}")
    private String issuerUri;
    @Value("${keycloak.scope}")
    private String scope;
    @Value("${keycloak.logout-uri}")
    private String logoutUrl;
    @Value("${keycloak.auth-urn}")
    private String authUrn;

    private final ServerConnector conn;

    /* redirectUri, state 세팅 */
    private void setSSOAuthSetting(String redirectUri, String state) {
        this.redirectUri = redirectUri;
        this.state = state;
    }

    /**
     * KeyCloak SSO 인증을 위한 url 세팅 서비스
     *
     * @param response HttpServletResponse */
    @Override
    public String getSSOLoginRedirectUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String requestURI = request.getParameter("requestURI");
        String baseUrl = SSOUtil.getBaseUrl(request);
        String url = baseUrl + authUrn;
        String bridgeUrl = baseUrl + "/testController/ssoLogin";

        setSSOAuthSetting(url,getState(request,response, url,requestURI,bridgeUrl));

        String authUrl = authorizationUri
                + "?client_id=" + clientId
                + "&redirect_uri=" + redirectUri
                + "&response_type=code"
                + "&scope=" + scope
                + "&nonce=" + SSOUtil.generateRandomValue(20)
                + "&state=" + state;

        log.debug("authUrl : {}", authUrl);
        return authUrl;
    }

    /**
     * state 세팅
     *
     * @param response HttpServletResponse
     * @param returnUrl redirect Url
     * @return state
     * @throws UnsupportedEncodingException 인코딩 ex
     * */
    private String getState(HttpServletRequest request,HttpServletResponse response,String returnUrl,String requestURI,String bridgeUrl) throws Exception {
        /* 기존 쿠키 삭제 */
        SSOUtil.clearCookie(request,response,"state");

        /* 새로 state 값 설정 */
        String text = SSOUtil.generateRandomValue(10);
        log.debug("returnUrl : {} ", returnUrl);
        String stateText = URLEncoder.encode("secret=" + text + "&returnUrl=" + returnUrl + "&bridgeUrl=" + bridgeUrl + "&requestURI=" + requestURI, "UTF-8");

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
    public SSOResponse<SSOLoginInfoResponse> getSSOLoginInfo(String code) {
        SSOAccessTokenRequest request = new SSOAccessTokenRequest();

        request.setCode(code);
        request.setClientId(clientId);
        request.setClientSecret(clientSecret);
        request.setRedirectUri(redirectUri);
        request.setGrantType("authorization_code");
        request.setTokenUri(tokenUri);

        return conn.sendRequest(
                "/ssoAuth/getSSOLoginInfo",
                request,
                new ParameterizedTypeReference<SSOResponse<SSOLoginInfoResponse>>() {}
        );
    }

    /**
     * client session 세팅 서비스 default
     *
     * @param responseData SSO 인증 후 내부 DB 조회 값
     * */
    @Override
    public void setSSOLoginSession(HttpSession session, SSOLoginInfoResponse responseData) {
        session.setAttribute("commonUserNo", responseData.getCommonUserNo());
        session.setAttribute("ssoAccessToken", responseData.getAccessToken());
        session.setAttribute("ssoIdToken", responseData.getIdToken());
        session.setAttribute("userName", responseData.getUserName());
        session.setAttribute("userId", responseData.getUserId());
    }
}
