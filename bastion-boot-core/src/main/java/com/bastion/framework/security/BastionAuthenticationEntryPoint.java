package com.bastion.framework.security;

import java.io.IOException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.bastion.common.utils.ServletUtils;

/**
 * 未登录处理：Ajax 返回 JSON，页面请求重定向到登录页
 *
 * @author itorac
 */
@Component
public class BastionAuthenticationEntryPoint implements AuthenticationEntryPoint
{
    @Value("${bastion.security.login-url:/manage/login}")
    private String loginUrl;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException
    {
        if (request.getServletPath() != null && request.getServletPath().startsWith("/manage/api/"))
        {
            // 前端分离接口：返回标准 401 JSON，便于 SPA 拦截器识别并跳转登录页
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            ServletUtils.renderString(response, "{\"code\":401,\"msg\":\"未登录或登录超时，请重新登录\"}");
            return;
        }
        if (ServletUtils.isAjaxRequest(request))
        {
            ServletUtils.renderString(response, "{\"code\":\"1\",\"msg\":\"未登录或登录超时。请重新登录\"}");
        }
        else
        {
            response.sendRedirect(request.getContextPath() + loginUrl);
        }
    }
}
