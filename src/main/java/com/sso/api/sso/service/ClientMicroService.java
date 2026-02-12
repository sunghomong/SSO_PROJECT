package com.sso.api.sso.service;

import com.sso.api.common.model.SSOResponse;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * ClientMicroService
 * Desc : Interface
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-21
 */
public interface ClientMicroService {

    String getMicroAzureSSOLoginRedirectUrl(HttpServletRequest request, HttpServletResponse response) throws Exception;

    SSOResponse<SSOLoginInfoResponse> getMicroSSOLoginInfo(String code);

    void setSessionMicroSSOLoginInfo(SSOLoginInfoResponse responseData, HttpSession session);
}
