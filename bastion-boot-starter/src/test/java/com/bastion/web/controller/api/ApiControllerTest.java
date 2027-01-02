package com.bastion.web.controller.api;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bastion.common.constant.SecurityConstants;
import com.bastion.common.core.domain.entity.SysDictData;
import com.bastion.common.core.domain.entity.SysMenu;
import com.bastion.common.core.domain.entity.SysUser;
import com.bastion.common.exception.ServiceException;
import com.bastion.framework.security.BastionAccessDeniedHandler;
import com.bastion.framework.security.BastionAuthenticationEntryPoint;
import com.bastion.framework.security.LoginUser;
import com.bastion.framework.security.filter.CsrfValidateFilter;
import com.bastion.framework.web.service.DictService;
import com.bastion.framework.web.service.I18nHelper;
import com.bastion.system.service.ISysConfigService;
import com.bastion.system.service.ISysMenuService;
import com.bastion.web.controller.api.system.ApiAuthController;
import com.bastion.web.controller.api.system.ApiDictController;
import com.bastion.web.controller.api.system.ApiMenuController;

/**
 * /manage/api/** 前端分离接口与 401/403/CSRF 响应形态测试。
 */
class ApiControllerTest
{
    private ISysConfigService configService;

    private ISysMenuService menuService;

    private DictService dictService;

    private I18nHelper i18nHelper;

    private MockMvc mockMvc;

    private SysUser user;

    @BeforeEach
    void setUp()
    {
        configService = mock(ISysConfigService.class);
        menuService = mock(ISysMenuService.class);
        dictService = mock(DictService.class);
        i18nHelper = mock(I18nHelper.class);

        when(i18nHelper.lang()).thenReturn("zh");
        when(configService.selectConfigByKey("sys.index.title")).thenReturn("测试管理后台");
        when(configService.selectConfigByKey("sys.index.footer")).thenReturn("true");
        when(configService.selectConfigByKey("sys.index.tagsView")).thenReturn("false");
        when(configService.selectConfigByKey("sys.index.menuStyle")).thenReturn("topnav");
        when(configService.selectConfigByKey("sys.account.initPasswordModify")).thenReturn("0");
        when(configService.selectConfigByKey("sys.account.passwordValidateDays")).thenReturn("0");

        user = new SysUser();
        user.setUserId(2L);
        user.setLoginName("tester");
        user.setUserName("测试员");
        Set<String> perms = new LinkedHashSet<>();
        perms.add("system:user:list");
        perms.add("system:user:edit");
        Set<String> roles = new LinkedHashSet<>();
        roles.add("common");
        LoginUser loginUser = new LoginUser(user, perms, roles, false);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities()));

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ApiAuthController(configService, i18nHelper),
                        new ApiMenuController(menuService), new ApiDictController(dictService))
                .setControllerAdvice(new ApiExceptionAdvice())
                .build();
    }

    @AfterEach
    void tearDown()
    {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authInfoReturnsUserPermissionsAndConfig() throws Exception
    {
        mockMvc.perform(get("/manage/api/auth/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.user.userId").value(2))
                .andExpect(jsonPath("$.data.user.loginName").value("tester"))
                .andExpect(jsonPath("$.data.permissions[0]").value("system:user:list"))
                .andExpect(jsonPath("$.data.roles[0]").value("common"))
                .andExpect(jsonPath("$.data.admin").value(false))
                .andExpect(jsonPath("$.data.config.title").value("测试管理后台"))
                .andExpect(jsonPath("$.data.config.tagsView").value(false))
                .andExpect(jsonPath("$.data.lang").value("zh"))
                .andExpect(jsonPath("$.data.lockscreen").value(false));
    }

    @Test
    void csrfCreatesTokenInSession() throws Exception
    {
        mockMvc.perform(get("/manage/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.token").value(notNullValue()))
                .andExpect(jsonPath("$.data.header").value(SecurityConstants.X_CSRF_TOKEN))
                .andExpect(request().sessionAttribute(SecurityConstants.CSRF_TOKEN, notNullValue()));
    }

    @Test
    void menuRoutersReturnsTree() throws Exception
    {
        SysMenu menu = new SysMenu();
        menu.setMenuId(100L);
        menu.setMenuName("用户管理");
        menu.setUrl("/manage/system/user");
        when(menuService.selectMenusByUser(any(SysUser.class))).thenReturn(List.of(menu));

        mockMvc.perform(get("/manage/api/menu/routers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].menuName").value("用户管理"))
                .andExpect(jsonPath("$.data[0].url").value("/manage/system/user"));
    }

    @Test
    void dictReturnsListAndBatchMap() throws Exception
    {
        SysDictData dict = new SysDictData();
        dict.setDictLabel("正常");
        dict.setDictValue("0");
        when(dictService.getType("sys_normal_disable")).thenReturn(List.of(dict));

        mockMvc.perform(get("/manage/api/dict/sys_normal_disable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].dictLabel").value("正常"));

        mockMvc.perform(get("/manage/api/dict/batch").param("types", "sys_normal_disable,unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sys_normal_disable[0].dictValue").value("0"))
                .andExpect(jsonPath("$.data.unknown").isArray());
    }

    @Test
    void apiAdviceReturns403And500Json() throws Exception
    {
        MockMvc apiMockMvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(new ApiExceptionAdvice())
                .build();

        apiMockMvc.perform(get("/boom/denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));

        apiMockMvc.perform(get("/boom/biz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("业务校验失败"));

        apiMockMvc.perform(get("/boom/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void entryPointAndAccessDeniedReturnJsonForApiPaths() throws Exception
    {
        BastionAuthenticationEntryPoint entryPoint = new BastionAuthenticationEntryPoint();
        ReflectionTestUtils.setField(entryPoint, "loginUrl", "/manage/login");

        MockHttpServletRequest apiRequest = new MockHttpServletRequest("GET", "/manage/api/auth/info");
        apiRequest.setServletPath("/manage/api/auth/info");
        MockHttpServletResponse apiResponse = new MockHttpServletResponse();
        entryPoint.commence(apiRequest, apiResponse, new InsufficientAuthenticationException("not login"));
        assertEquals(401, apiResponse.getStatus());
        assertTrue(apiResponse.getContentAsString().contains("\"code\":401"));

        MockHttpServletRequest pageRequest = new MockHttpServletRequest("GET", "/manage/index");
        pageRequest.setServletPath("/manage/index");
        MockHttpServletResponse pageResponse = new MockHttpServletResponse();
        entryPoint.commence(pageRequest, pageResponse, new InsufficientAuthenticationException("not login"));
        assertEquals(302, pageResponse.getStatus());
        assertTrue(pageResponse.getRedirectedUrl().endsWith("/manage/login"));

        BastionAccessDeniedHandler handler = new BastionAccessDeniedHandler();
        ReflectionTestUtils.setField(handler, "unauthorizedUrl", "/manage/unauth");
        MockHttpServletRequest denyRequest = new MockHttpServletRequest("GET", "/manage/api/menu/routers");
        denyRequest.setServletPath("/manage/api/menu/routers");
        MockHttpServletResponse denyResponse = new MockHttpServletResponse();
        handler.handle(denyRequest, denyResponse, new AccessDeniedException("deny"));
        assertEquals(403, denyResponse.getStatus());
        assertTrue(denyResponse.getContentAsString().contains("\"code\":403"));
    }

    @Test
    void csrfFilterReturns403ForApiPostWithoutToken() throws Exception
    {
        CsrfValidateFilter filter = new CsrfValidateFilter(List.of("/druid"));
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/manage/api/auth/logout");
        req.setServletPath("/manage/api/auth/logout");
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain());
        assertEquals(403, res.getStatus());
        assertTrue(res.getContentAsString().contains("\"code\":403"));
    }

    @RestController
    static class ThrowingController
    {
        @GetMapping("/boom/denied")
        public Object denied()
        {
            throw new AccessDeniedException("denied");
        }

        @GetMapping("/boom/biz")
        public Object biz()
        {
            throw new ServiceException("业务校验失败");
        }

        @GetMapping("/boom/unexpected")
        public Object unexpected()
        {
            throw new IllegalStateException("boom");
        }
    }
}
