package com.sso.api.sso.service;

import com.sso.api.common.exception.SSOException;
import com.sso.api.sso.model.data.HcCommonUserVo;
import com.sso.api.sso.model.request.SSOAccessTokenRequest;
import com.sso.api.sso.model.request.SSOMicroAccessTokenRequest;
import com.sso.api.sso.model.response.SSOLoginInfoResponse;
import com.sso.api.sso.model.response.SSOMicroTokenResponse;

import java.io.IOException;
import java.util.Map;

/**
 * SSOAuthService
 * Desc : interface
 *
 * @author : Sung Ho Cho
 * @version : 1.0
 * Date : 2025-03-21
 */
public interface SSOAuthService {

    SSOLoginInfoResponse getSSOLoginInfo(SSOAccessTokenRequest request) throws SSOException, IOException;

    SSOMicroTokenResponse getSSOMicroAccessToken(SSOMicroAccessTokenRequest request) throws SSOException;

    Map<String, Object> getIdTokenInfo(String idToken) throws SSOException;

    HcCommonUserVo getCommonUserInfo(Map<String, Object> params) throws SSOException;
}
