package com.bastion.framework.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;
import com.bastion.common.constant.Constants;
import com.bastion.common.core.domain.entity.SysUser;
import com.bastion.common.utils.AuthUtils;
import com.bastion.common.utils.MessageUtils;
import com.bastion.framework.manager.AsyncManager;
import com.bastion.framework.manager.factory.AsyncFactory;

/**
 * 退出登录处理器：记录退出日志（在 Spring Security 清理上下文前执行）
 *
 * @author itorac
 */
@Component
public class BastionLogoutHandler implements LogoutHandler
{
    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
    {
        SysUser user = AuthUtils.getSysUser();
        if (user != null)
        {
            String loginName = user.getLoginName();
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.LOGOUT, MessageUtils.message("user.logout.success")));
        }
    }
}
