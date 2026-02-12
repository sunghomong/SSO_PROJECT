package com.sso.api.config.interceptor;

import com.sso.api.common.util.SSOUtil;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

/**
 * LoginInterceptor for client
 * Desc : 로그인 인터셉터
 * @apiNote :
 * 1 dept : ajax 요청 제외
 * 2 dept : 특정 url 제외
 * 3 dept : session null check -> sso check
 * 4 dept : common user, user session check -> sso
 * 5 dept : customer userNo session check -> 예약 방식 선택 페이지
 * 필요 시 login type 추가
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-12
 */

@Slf4j
@Component
public class SSOInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        try {
            String requestURI = request.getRequestURI();

            log.debug("Intercepted request URI: {}", requestURI);

            String requestUrl = SSOUtil.getBaseUrl(request);

            /* 1 dept : ajax 모든 요청은 제외 */
            String requestedWith = request.getHeader("X-Requested-With");
            String contentType = request.getHeader("Content-Type");

            if ("XMLHttpRequest".equals(requestedWith) ||
                    (contentType != null && contentType.contains("application/json"))) {
                log.debug("AJAX request sso interceptor pass");
                return true;
            }

            /* 2 dept : 내부 세션 모두 무시하는 url 정보 */
            if (checkAllPassUrl(requestURI)) {
                // TODO  (2025-02-06) 내부 세션 모두 무시하는 url 정보 -> 추 후 수정 필요함
                return true;
            }

            /* 3 dept : session check */
            HttpSession session = request.getSession(false);

            if (session == null) {
                log.error("Session is null. Redirecting to login.");
                response.sendRedirect(requestUrl + "/login/ssoLogin?msg=sessionCheck");
                return false;
            }

            String commonUserNo = (String) session.getAttribute("commonUserNo");

            /* 4 dept : sso user check */
            if (StringUtils.isBlank(commonUserNo)) {
                log.debug("UserNo and CommonUserNo are empty. ssoLogin check...");
                response.sendRedirect(requestUrl + "/login/ssoLogin?msg=sessionCheck");
                return false;
            }

            return true;
        } catch (Exception e) {
            log.error("LoginInterceptor error : ", e);
            response.sendRedirect("/error");
            return false;
        }
    }

    /**
     * 내부 세션 무시하고 호출 가능한 url
     *
     * @apiNote
     * /resultpage/reserveResult : 예약 내역 조회 페이지
     * /login/selectReservationMethod : 수검자 모달 페이지
     * */
    private static boolean checkAllPassUrl(String url) {
        List<String> checkAllPassUrlList = Arrays.asList(
                "/resultpage/reserveResult",
                "/login/selectReservationMethod");
        return checkAllPassUrlList.contains(url);
    }
}
