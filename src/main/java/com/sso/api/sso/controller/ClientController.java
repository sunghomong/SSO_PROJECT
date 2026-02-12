package com.sso.api.sso.controller;

import com.sso.api.common.exception.MicrosoftErrorCode;
import com.sso.api.common.exception.SSOCode;
import com.sso.api.common.model.SSOResponse;
import com.sso.api.common.util.SSOUtil;
import com.sso.api.sso.model.MicroOauth2Info;
import com.sso.api.sso.model.Oauth2Info;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import com.sso.api.sso.service.ClientMicroService;
import com.sso.api.sso.service.ClientService;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/**
 * ClientController (EX : Client)
 * Desc : Call Example controller
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-05
 */

@RestController
@RequestMapping("/testController")
@Slf4j
public class ClientController {

    private final ClientService clientService;

    private static final String SSO_DEFAULT_ERROR_CODE = "9999";
    private final ClientMicroService clientMicroService;

    public ClientController(ClientService clientService, ClientMicroService clientMicroService) {
        this.clientService = clientService;
        this.clientMicroService = clientMicroService;
    }

    /**
     * KMI 통합 로그인 페이지 가기전 경유 페이지
     * @apiNote :
     * 클라이언트 측 rest api 문서
     * msg : msg 를 통한 컨트롤 가능 -> sessionCheck (keyCloak 의 session 살아있는 여부 체크 후 데이터만 반환)
     * requestURI : 인터셉터 부분에서 무한 리다이렉션 방지용
     * EX ) 해당 페이지 인터셉터 부분에서 제외 후 이 페이지 진입시 requestURI 를 통해 해당 페이지로 redirect
     */
    @GetMapping(value = "/ssoLogin")
    public String ssoLoginPage(HttpServletRequest request, Model model) {
        String msg = request.getParameter("msg");
        String requestURI = request.getParameter("requestURI");

        if (!StringUtils.isEmpty(msg)) {
            model.addAttribute("msg", msg);
        }

        if (!StringUtils.isEmpty(requestURI)) {
            model.addAttribute("requestURI", requestURI);
            log.debug("requestURI : {}", requestURI);
        }

        return "login/ssoLogin";
    }

    /**
     * sso keycloak login page -> redirect data
     *
     * @param oauth2Info redirect data
     */
    @GetMapping(value = "/login/oauth2/code/keycloak")
    public String ssoLogin(
            @ModelAttribute Oauth2Info oauth2Info,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {

        log.debug("authInfo : {}", oauth2Info);
        String redirectPage = "redirect:/login";
        String requestURI = "";
        String state = SSOUtil.getCookieValue(request, "state");

        /* 전달해서 다시 전달 받은 state 로 내부 컨트롤 가능 */
        if (!StringUtils.isEmpty(state)) {
            Map<String, String> stateMap = SSOUtil.stateParamParser(state);

            if (stateMap.containsKey("requestURI")) { // 모든 세션 무시후 강제 세션 세팅
                requestURI = stateMap.get("requestURI");
            }
        }

        if (ObjectUtils.isEmpty(oauth2Info)) {
            setRedirectAttributes(redirectAttributes, "잘못된 요청입니다. 로그인 재시도를 부탁드립니다.", "9999");
            return redirectPage;
        }

        /* 외부에서 전달해주는 error 로 컨트롤 가능 */
        if (StringUtils.isNotEmpty(oauth2Info.getError()) && oauth2Info.getError().equals("login_required")) {
            log.debug("[sso session check] sso 로그인이 되어 있지 않음");

            if (StringUtils.isNotBlank(requestURI)) {
                redirectPage = "redirect:/error";
            }

            setRedirectAttributes(redirectAttributes, "잘못된 요청입니다. 로그인 후 이용해주시기 바랍니다.", "9999");
            return redirectPage;
        }

        /* state 와 인증정보 일치한지 확인 */
        if (isInvalidRequest(oauth2Info, state)) {
            log.warn("[sso bad request] sso 요청 대상 불 일치");
            setRedirectAttributes(redirectAttributes, "잘못된 요청입니다. 로그인 재시도를 부탁드립니다.", "9999");
            return redirectPage;
        }

        try {
            SSOResponse<SSOLoginInfoResponse> response = clientService.getSSOLoginInfo(oauth2Info.getCode());

            if (SSOCode.OK.getCode().equals(response.getResultCode())) {
                SSOLoginInfoResponse responseData = response.getData();
                clientService.setSSOLoginSession(session,responseData);

                if (StringUtils.isNotBlank(requestURI)) {
                    return "redirect:" + requestURI;
                }

                redirectPage = "redirect:/main";

//                String customerId = (String) session.getAttribute("customerId");
//                String userNo = (String) session.getAttribute("userNo");

//                if (StringUtils.isEmpty(customerId) || StringUtils.isEmpty(userNo)) {
//                    redirectPage = "redirect:/login/selectReservationMethod";
//                } else {
//                    redirectPage = "redirect:/main";
//                }

                /* SSO 계정은 있지만 내부 계정이 없는 경우 */
            } else if (SSOCode.COMMON_USER_NOT_EXIST.getCode().equals(response.getResultCode())) {
                String joinUrl = "joinUrlEx";
                return "redirect:" + joinUrl;
            } else {
                setRedirectAttributes(redirectAttributes, response.getResultMessage(), SSO_DEFAULT_ERROR_CODE);
            }
            return redirectPage;
        } catch (Exception e) {
            log.error("login 처리 중 에러 발생 (service err) : ", e);
            setRedirectAttributes(redirectAttributes, SSOCode.SERVER_ERROR.getMessage(), SSO_DEFAULT_ERROR_CODE);
            return redirectPage;
        }
    }

    /**
     * siemens micro sso -> redirect data (jwt)
     *
     * @param oauth2Info redirect data
     */
    @GetMapping(value = "/ssoLogin/micro/oauth2/code")
    public String siemensSSOAuth(
            @ModelAttribute MicroOauth2Info oauth2Info,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            HttpServletRequest request) {

        log.debug("MicroOauth2Info : {}", oauth2Info);
        String redirectPage = "redirect:/login";
        String state = SSOUtil.getCookieValue(request, "state");

        if (ObjectUtils.isEmpty(oauth2Info)) {
            setRedirectAttributes(redirectAttributes, "잘못된 요청입니다. 로그인 재시도를 부탁드립니다.", SSO_DEFAULT_ERROR_CODE);
            return redirectPage;
        }

        if (StringUtils.isNotEmpty(oauth2Info.getError())) {
            MicrosoftErrorCode code = MicrosoftErrorCode.fromCode(oauth2Info.getError());
            log.warn("[micro sso] error code : {}", code.getCode());
            log.warn("[micro sso] error msg : {}", code.getMessage());
            setRedirectAttributes(redirectAttributes, "잘못된 요청입니다. 로그인 후 이용해주시기 바랍니다.", SSO_DEFAULT_ERROR_CODE);
            return redirectPage;
        }

        if (isInvalidMicroOauth2Info(oauth2Info, state)) {
            log.warn("[micro sso bad request] sso 요청 대상 불 일치");
            setRedirectAttributes(redirectAttributes, "잘못된 요청입니다. 로그인 재시도를 부탁드립니다.", SSO_DEFAULT_ERROR_CODE);
            return redirectPage;
        }

        try {
            SSOResponse<SSOLoginInfoResponse> response = clientMicroService.getMicroSSOLoginInfo(oauth2Info.getCode());

            if (SSOCode.OK.getCode().equals(response.getResultCode())) {
                SSOLoginInfoResponse responseData = response.getData();
                clientMicroService.setSessionMicroSSOLoginInfo(responseData,session);

                log.debug("로그인 성공");
                redirectPage = "redirect:/main";
            } else if (SSOCode.REQUIRED_JOIN_USER.getCode().equals(response.getResultCode())) { // 회원가입 대상자
                redirectAttributes.addFlashAttribute("MICRO_PK", response.getData().getPk());
                setRedirectAttributes(redirectAttributes, response.getResultMessage(), response.getResultCode());
            } else {
                setRedirectAttributes(redirectAttributes, "잘못된 요청입니다. 로그인 재시도를 부탁드립니다.", SSO_DEFAULT_ERROR_CODE);
            }
            return redirectPage;
        } catch (Exception e) {
            log.error("login 처리 중 에러 발생 (service err) : ", e);
            setRedirectAttributes(redirectAttributes, SSOCode.SERVER_ERROR.getMessage(), SSO_DEFAULT_ERROR_CODE);
            return redirectPage;
        }
    }

    /**
     * micro 로그인 페이지 가기 전 경유 페이지
     */
    @GetMapping(value = "/microSSOLogin")
    public String ssoLoginPage() {
        return "login/microSSOLogin";
    }


    /**
     * micro oauth2 code 값 및 state 일치 여부 판단
     */
    private boolean isInvalidMicroOauth2Info(MicroOauth2Info oauth2Info, String state) {
        return StringUtils.isEmpty(oauth2Info.getCode()) ||
                StringUtils.isEmpty(oauth2Info.getState()) ||
                StringUtils.isEmpty(state) ||
                !state.equals(oauth2Info.getState());
    }

    /**
     * redirect request valid check
     */
    private boolean isInvalidRequest(Oauth2Info oauth2Info, String state) {
        return StringUtils.isEmpty(oauth2Info.getCode()) ||
                StringUtils.isEmpty(oauth2Info.getState()) ||
                StringUtils.isEmpty(state) ||
                !state.equals(oauth2Info.getState());
    }

    /**
     * redirect flash msg and code 세팅
     */
    private void setRedirectAttributes(RedirectAttributes redirectAttributes, String message, String code) {
        redirectAttributes.addFlashAttribute("SSO_MSG", message);
        redirectAttributes.addFlashAttribute("SSO_CODE", code);
    }

}