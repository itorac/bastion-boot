package com.bastion.framework.security.filter;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import com.bastion.common.constant.SecurityConstants;
import com.bastion.common.utils.ServletUtils;
import com.bastion.common.utils.StringUtils;

/**
 * CSRF 校验过滤器（POST 请求校验 X-CSRF-Token 与 Session 中的令牌是否一致）
 *
 * @author itorac
 */
public class CsrfValidateFilter extends OncePerRequestFilter
{
    private final List<String> csrfWhites;

    public CsrfValidateFilter(List<String> csrfWhites)
    {
        this.csrfWhites = csrfWhites;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException
    {
        String path = request.getServletPath();
        boolean exempt = "/manage/login".equals(path) || "/manage/register".equals(path);
        if ("POST".equalsIgnoreCase(request.getMethod())
                && !exempt
                && !StringUtils.matches(path, csrfWhites)
                && !validateResponse(request))
        {
            if (path.startsWith("/manage/api/"))
            {
                // 前端分离接口：返回标准 403 JSON，便于 SPA 统一处理
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                ServletUtils.renderString(response, "{\"code\":403,\"msg\":\"当前请求的安全验证未通过，请刷新页面后重试。\"}");
            }
            else
            {
                ServletUtils.renderString(response, "{\"code\":\"1\",\"msg\":\"当前请求的安全验证未通过，请刷新页面后重试。\"}");
            }
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean validateResponse(HttpServletRequest request)
    {
        Object obj = request.getSession().getAttribute(SecurityConstants.CSRF_TOKEN);
        String sessionToken = obj == null ? "" : obj.toString();
        String requestToken = request.getHeader(SecurityConstants.X_CSRF_TOKEN);
        return StringUtils.isNotEmpty(requestToken) && requestToken.equalsIgnoreCase(sessionToken);
    }
}
