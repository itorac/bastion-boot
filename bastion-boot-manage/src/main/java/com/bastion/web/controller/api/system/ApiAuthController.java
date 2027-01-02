package com.bastion.web.controller.api.system;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bastion.common.config.BastionConfig;
import com.bastion.common.constant.SecurityConstants;
import com.bastion.common.core.domain.AjaxResult;
import com.bastion.common.core.domain.entity.SysDept;
import com.bastion.common.core.domain.entity.SysUser;
import com.bastion.common.core.text.Convert;
import com.bastion.common.utils.AuthUtils;
import com.bastion.common.utils.DateUtils;
import com.bastion.common.utils.ServletUtils;
import com.bastion.common.utils.StringUtils;
import com.bastion.framework.security.LoginUser;
import com.bastion.framework.web.service.I18nHelper;
import com.bastion.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;

/**
 * 前端分离（Vue）认证与当前用户信息接口。
 *
 * <p>与旧后台 Thymeleaf 页面并存：同一会话（JSESSIONID / bastion-remember-me），
 * 只读复用现有 Service 与配置项，不改变旧接口行为。所有接口位于 /manage/api/**，需登录后访问。</p>
 *
 * @author itorac
 */
@RestController
@RequestMapping("/manage/api/auth")
@RequiredArgsConstructor
public class ApiAuthController
{
    private final ISysConfigService configService;

    private final I18nHelper i18nHelper;

    /**
     * 当前登录用户、角色、权限码与界面配置。
     *
     * <p>Vue 登录后调用一次即可完成：用户信息、按钮权限（permissions）、
     * 菜单风格 / 标签页 / 页脚等界面配置、密码过期与锁屏状态。</p>
     */
    @GetMapping("/info")
    public AjaxResult info(HttpServletRequest request)
    {
        LoginUser loginUser = AuthUtils.getLoginUser();
        if (loginUser == null || loginUser.getUser() == null)
        {
            return AjaxResult.error(401, "未登录或登录超时，请重新登录");
        }
        SysUser user = loginUser.getUser();

        Map<String, Object> userMap = new LinkedHashMap<>();
        userMap.put("userId", user.getUserId());
        userMap.put("loginName", user.getLoginName());
        userMap.put("userName", user.getUserName());
        userMap.put("avatar", user.getAvatar());
        userMap.put("email", user.getEmail());
        userMap.put("phonenumber", user.getPhonenumber());
        userMap.put("sex", user.getSex());
        userMap.put("deptId", user.getDeptId());
        SysDept dept = user.getDept();
        userMap.put("deptName", dept != null ? dept.getDeptName() : loginUser.getDeptName());
        userMap.put("status", user.getStatus());
        userMap.put("admin", loginUser.isAdmin());

        Map<String, Object> config = new LinkedHashMap<>();
        String title = configService.selectConfigByKey("sys.index.title");
        config.put("title", StringUtils.isEmpty(title) ? "Bastion管理后台" : title);
        config.put("footer", Convert.toBool(configService.selectConfigByKey("sys.index.footer"), true));
        config.put("tagsView", Convert.toBool(configService.selectConfigByKey("sys.index.tagsView"), true));
        config.put("menuStyle", configService.selectConfigByKey("sys.index.menuStyle"));
        config.put("initPasswordModify", initPasswordIsModify(user.getPwdUpdateDate()));
        config.put("passwordExpired", passwordIsExpiration(user.getPwdUpdateDate()));

        Map<String, Object> info = new LinkedHashMap<>();
        info.put("user", userMap);
        info.put("roles", loginUser.getRoles());
        info.put("permissions", loginUser.getPermissions());
        info.put("admin", loginUser.isAdmin());
        info.put("config", config);
        info.put("lang", i18nHelper.lang());
        info.put("version", BastionConfig.getVersion());
        info.put("copyrightYear", BastionConfig.getCopyrightYear());
        info.put("lockscreen", Boolean.TRUE.equals(request.getSession().getAttribute(SecurityConstants.LOCK_SCREEN)));
        info.put("serverTime", System.currentTimeMillis());
        return AjaxResult.success(info);
    }

    /**
     * 当前会话的 CSRF 令牌。
     *
     * <p>Vue 发 POST/PUT/DELETE 请求时，把 token 放入 {@code X-CSRF-Token} 请求头；
     * 与旧后台页面共用同一个会话令牌（{@code SecurityConstants.CSRF_TOKEN}）。</p>
     */
    @GetMapping("/csrf")
    public AjaxResult csrf(HttpServletRequest request)
    {
        HttpSession session = request.getSession();
        Object token = session.getAttribute(SecurityConstants.CSRF_TOKEN);
        if (token == null || StringUtils.isEmpty(token.toString()))
        {
            token = ServletUtils.generateToken();
            session.setAttribute(SecurityConstants.CSRF_TOKEN, token);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("header", SecurityConstants.X_CSRF_TOKEN);
        return AjaxResult.success(data);
    }

    /**
     * 与 SysIndexController 相同口径：是否提醒修改初始密码
     */
    private boolean initPasswordIsModify(Date pwdUpdateDate)
    {
        Integer initPasswordModify = Convert.toInt(configService.selectConfigByKey("sys.account.initPasswordModify"));
        return initPasswordModify != null && initPasswordModify == 1 && pwdUpdateDate == null;
    }

    /**
     * 与 SysIndexController 相同口径：密码是否过期
     */
    private boolean passwordIsExpiration(Date pwdUpdateDate)
    {
        Integer passwordValidateDays = Convert.toInt(configService.selectConfigByKey("sys.account.passwordValidateDays"));
        if (passwordValidateDays != null && passwordValidateDays > 0)
        {
            if (StringUtils.isNull(pwdUpdateDate))
            {
                return true;
            }
            Date nowDate = DateUtils.getNowDate();
            return DateUtils.differentDaysByMillisecond(nowDate, pwdUpdateDate) > passwordValidateDays;
        }
        return false;
    }
}
