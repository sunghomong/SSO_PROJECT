package com.sso.api.sso.controller;

import com.sso.api.sso.service.ClientMicroService;
import com.sso.api.sso.service.ClientService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SSOAjaxController
 * Desc : Client ajax 전용 컨트롤러 예시
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-12
 */

@RestController
@RequestMapping("/testAjaxController")
@Slf4j
public class ClientAjaxController {

    private final ClientService clientService;

    private final ClientMicroService clientMicroService;

    public ClientAjaxController(ClientService clientService, ClientMicroService clientMicroService) {
        this.clientService = clientService;
        this.clientMicroService = clientMicroService;
    }

    /**
     * KeyCloak 통합 로그인 redirect url 전달 server -> client
     * @apiNote :
     * 해당 url 이 정상일 경우 해당 keycloak 로그인 페이지로 이동 (redirect url 등록 요청 필요 -> keycloak)
     * 로그인 성공 시 authUrn(return Url) 로그인 정보 회신
     * 해당 authUrn 에서 최종 컨트롤
     */
    @PostMapping(value = "/getSSOKmiLoginRedirectUrl")
    public ResponseEntity<String> getSSOKmiLoginRedirectUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {
        try {
            return ResponseEntity.ok(clientService.getSSOLoginRedirectUrl(request, response));
        } catch (Exception e) {
            log.error("로그인 중 에러 발생 : ", e);
            throw e;
        }
    }

    /**
     * micro azure 통합 로그인 redirect url 전달 server -> client
     * */
    @PostMapping(value = "/getMicroAzureSSOLoginRedirectUrl")
    public ResponseEntity<String> getMicroAzureSSOLoginRedirectUrl(HttpServletRequest request, HttpServletResponse response) throws Exception {
        try {
            return ResponseEntity.ok(clientMicroService.getMicroAzureSSOLoginRedirectUrl(request,response));
        }catch (Exception e) {
            log.error("로그인 중 에러 발생 : ", e);
            throw e;
        }
    }
}
