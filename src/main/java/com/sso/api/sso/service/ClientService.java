package com.sso.api.sso.service;

import com.sso.api.common.model.SSOResponse;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * ClientService
 * Desc : interface
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-21
 */

public interface ClientService {

    String getSSOLoginRedirectUrl(HttpServletRequest request, HttpServletResponse response) throws Exception;

    SSOResponse<SSOLoginInfoResponse> getSSOLoginInfo(String code);

    void setSSOLoginSession(HttpSession session, SSOLoginInfoResponse responseData);
}
