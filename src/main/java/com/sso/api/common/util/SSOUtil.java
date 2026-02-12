package com.sso.api.common.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * SSOUtil
 * Desc : SSO 인증 유틸 클래스
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-05
 */

@UtilityClass
@Slf4j
public class SSOUtil {

    /**
     * request url 추출
     * */
    public static String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int port = request.getServerPort();

        // 디폴트 port 생략
        boolean isDefaultPort = (port == 80 && "http".equals(scheme)) || (port == 443 && "https".equals(scheme));

        return isDefaultPort || port == -1
                ? scheme + "://" + serverName
                : scheme + "://" + serverName + ":" + port;
    }

    /**
     * 특정 쿠키 삭제 메서드
     *
     * @param cookieName 삭제 할 쿠키 명
     * */
    public static void clearCookie(HttpServletRequest request, HttpServletResponse response, String cookieName) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(cookieName)) {
                    cookie.setValue("");
                    cookie.setMaxAge(0);  // 즉시 삭제
                    cookie.setPath("/");  // 같은 경로로 설정해야 삭제됨
                    response.addCookie(cookie);
                    log.debug("Deleted cookie: {}", cookieName);
                }
            }
        }
    }

    /**
     * 보안성 난수 생성
     *
     * @param length length
     * @return 난수
     * */
    public static String generateRandomValue(int length) {
        final String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        final Random random = new SecureRandom();

        return random.ints(length, 0, characters.length())
                .mapToObj(characters::charAt)
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();
    }

    /**
     * 특정 쿠키 값 가져오기
     *
     * @param cookieName 가져올 쿠키 명
     * */
    public static @Nullable String getCookieValue(HttpServletRequest request, String cookieName){
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(cookieName)) {
                    return URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8);
                }
            }
        }

        return null;
    }

    /**
     * state 정보 가져오기 MAP
     * */
    public static Map<String, String> stateParamParser(String state) {
        Map<String, String> paramMap = new HashMap<>();

        // 각 파라미터 분리
        String[] pairs = state.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2); // '='로 키와 값을 분리
            String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
            String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
            paramMap.put(key, value);
        }

        return paramMap;
    }

    /**
     * 토큰 맵 변환
     *
     * @param token String
     * @return HashMap<String, Object>
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> getTokenMap(String token) throws IOException {

        /* 클라이언트 식별 값, 요청 식별 값 추출을 위한 디코드 */
        String[] splitString = token.split("\\.");
        String base64EncodedBody = splitString[1];
        String tokenBody = new String(Base64.getDecoder().decode(base64EncodedBody));
        log.debug("[getTokenMap] tokenBody : {}", tokenBody);

        /* 맵 변환 */
        return new ObjectMapper().readValue(tokenBody, HashMap.class);
    }

    /**
     * code_verifier 64 바이트 랜덤 생성
     * */
    public static String generateCodeVerifier64Byte() {
        SecureRandom random = new SecureRandom();

        byte[] codeVerifier = new byte[64];
        random.nextBytes(codeVerifier);

        return Base64.getUrlEncoder().withoutPadding().encodeToString(codeVerifier);
    }

    /**
     * code_verifier → code_challenge (SHA256 적용)
     *
     * @param codeVerifier code_verifier 64 byte
     * @return code_challenge 64 byte (SHA256)
     * */
    public static String generateCodeChallenge(String codeVerifier) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    }

}