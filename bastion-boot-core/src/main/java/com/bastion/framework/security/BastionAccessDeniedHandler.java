package com.bastion.framework.security;

import java.io.IOException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import com.bastion.common.utils.ServletUtils;

/**
 * 无权限处理：Ajax 返回 JSON，页面请求跳转到无权限页
 *
 * @author itorac
 */
@Component
public class BastionAccessDeniedHandler implements AccessDeniedHandler
{
    @Value("${bastion.security.unauthorized-url:/manage/unauth}")
    private String unauthorizedUrl;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException
    {
        if (request.getServletPath() != null && request.getServletPath().startsWith("/manage/api/"))
        {
            // 前端分离接口：返回标准 403 JSON
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            ServletUtils.renderString(response, "{\"code\":403,\"msg\":\"没有权限访问该资源\"}");
            return;
        }
        if (ServletUtils.isAjaxRequest(request))
        {
            ServletUtils.renderString(response, "{\"code\":500,\"msg\":\"没有权限访问该资源\"}");
        }
        else
        {
            response.sendRedirect(request.getContextPath() + unauthorizedUrl);
        }
    }
}
