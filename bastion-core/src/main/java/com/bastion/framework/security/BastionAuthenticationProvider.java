package com.bastion.framework.security;

import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import com.bastion.common.core.domain.entity.SysUser;
import com.bastion.common.exception.user.UserBlockedException;
import com.bastion.common.exception.user.UserDeleteException;
import com.bastion.common.exception.user.UserPasswordRetryLimitExceedException;
import com.bastion.common.utils.IpUtils;
import com.bastion.common.utils.ServletUtils;
import com.bastion.common.utils.http.UserAgentUtils;
import com.bastion.framework.security.service.SysLoginService;
import com.bastion.framework.security.service.SysPasswordService;

/**
 * 自定义认证提供者：复用 SysLoginService 的验证码、重试锁定、状态校验与登录日志逻辑
 *
 * @author itorac
 */
@Component
public class BastionAuthenticationProvider implements AuthenticationProvider
{
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private BastionAuthorizationCache authorizationCache;

    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private LoginRateLimiter loginRateLimiter;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException
    {
        String username = authentication.getName();
        String password = authentication.getCredentials() == null ? "" : authentication.getCredentials().toString();

        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        SysUser user;
        try
        {
            loginRateLimiter.check(ip);
            user = loginService.login(username, password);
            loginRateLimiter.clear(ip);
            // 旧版 MD5 密码在登录成功后自动升级为 BCrypt
            passwordService.upgradePasswordIfNeeded(user, password);
        }
        catch (AuthenticationException e)
        {
            loginRateLimiter.recordFailure(ip);
            throw e;
        }
        catch (com.bastion.common.exception.ServiceException e)
        {
            throw new org.springframework.security.authentication.BadCredentialsException(e.getMessage(), e);
        }
        catch (UserBlockedException | UserDeleteException e)
        {
            loginRateLimiter.recordFailure(ip);
            throw new DisabledException(e.getMessage(), e);
        }
        catch (UserPasswordRetryLimitExceedException e)
        {
            loginRateLimiter.recordFailure(ip);
            throw new LockedException(e.getMessage(), e);
        }
        catch (Exception e)
        {
            loginRateLimiter.recordFailure(ip);
            throw new BadCredentialsException(e.getMessage(), e);
        }

        BastionAuthorizationCache.CachedAuthorities cached = authorizationCache.getAuthorities(user);
        LoginUser loginUser = new LoginUser(user, cached.getPermissions(), cached.getRoles(), user.isAdmin());
        loginUser.setLoginTime(new Date());
        HttpServletRequest request = ServletUtils.getRequest();
        if (request != null)
        {
            loginUser.setLoginIp(IpUtils.getIpAddr(request));
            String userAgent = request.getHeader("User-Agent");
            loginUser.setBrowser(UserAgentUtils.getBrowser(userAgent));
            loginUser.setOs(UserAgentUtils.getOperatingSystem(userAgent));
        }
        if (user.getDept() != null)
        {
            loginUser.setDeptName(user.getDept().getDeptName());
        }
        return new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
    }

    @Override
    public boolean supports(Class<?> authentication)
    {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
