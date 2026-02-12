package com.sso.api.common.util;

import com.sso.api.common.exception.SSOCode;
import com.sso.api.common.model.SSOResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * serverConnector
 * Desc : SSO API CONN
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-09-04
 */

@Component
@Slf4j
public class ServerConnector {

    private static final RestTemplate restTemplate = new RestTemplate();
    private static final String apiUrl = "http://localhost:8080/";

    /**
     * 전송하는 유틸리티 메서드
     *
     * @param url 요청 URL
     * @param request 요청 객체
     * @param responseType 응답 타입 (ParameterizedTypeReference<NicePayResponse<T>>) 고정
     * @param <T> 응답 타입
     * @return NicePayResponse<T>
     */
    public  <M, T> SSOResponse<T> sendRequest(String url, M request, ParameterizedTypeReference<SSOResponse<T>> responseType) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<M> entity = new HttpEntity<>(request, headers);

        log.info("[sso] request url: {}", url);
        log.info("[sso] request entity: {}", entity);

        try {
            ResponseEntity<SSOResponse<T>> responseEntity = restTemplate.exchange(
                    apiUrl + "/" + url,
                    HttpMethod.POST,
                    entity,
                    responseType
            );
            log.info("[sso] response: {}", responseEntity);

            return responseEntity.getBody();
        } catch (Exception e) {
            log.error("[sso] api 요청 실패 : ", e);
            return new SSOResponse<>(SSOCode.SERVER_ERROR, null);
        }
    }
}
