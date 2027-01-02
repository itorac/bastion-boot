package com.bastion.framework.security;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.ConcurrentSessionControlAuthenticationStrategy;
import org.springframework.security.web.authentication.session.RegisterSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import com.bastion.common.utils.StringUtils;
import com.bastion.framework.security.filter.CsrfValidateFilter;
import com.bastion.framework.security.filter.RememberMeSessionFilter;

/**
 * Spring Security 7 配置（Session 会话认证 + 可选 CSRF 校验）
 *
 * @author itorac
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig
{
    @Value("${bastion.security.login-url:/manage/login}")
    private String loginUrl;

    @Value("${bastion.security.max-session:-1}")
    private int maxSession;

    @Value("${bastion.security.remember-me-enabled:true}")
    private boolean rememberMeEnabled;

    @Value("${bastion.security.remember-me-key:}")
    private String rememberMeKey;

    @Value("${bastion.security.remember-me-validity-days:30}")
    private int rememberMeValidityDays;

    @Value("${bastion.security.require-remember-me-key:false}")
    private boolean requireRememberMeKey;

    @Value("${bastion.security.hsts-enabled:false}")
    private boolean hstsEnabled;

    @Value("${csrf.enabled:true}")
    private boolean csrfEnabled;

    @Value("${csrf.whites:/druid}")
    private String csrfWhites;

    @Autowired
    private BastionAuthenticationProvider authenticationProvider;

    @Autowired
    private BastionAuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    private BastionAccessDeniedHandler accessDeniedHandler;

    @Autowired
    private BastionLogoutHandler logoutHandler;

    @Autowired
    private BastionUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SessionRegistry sessionRegistry,
            SecurityContextRepository securityContextRepository, RememberMeServices rememberMeServices) throws Exception
    {
        http.csrf(AbstractHttpConfigurer::disable);

        http.headers(headers -> headers
                .frameOptions(frame -> frame.sameOrigin())
                .referrerPolicy(referrer -> referrer.policy(
                        org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .permissionsPolicyHeader(policy -> policy.policy("camera=(), microphone=(), geolocation=()"))
                .httpStrictTransportSecurity(hsts -> {
                    if (hstsEnabled)
                    {
                        hsts.includeSubDomains(true).maxAgeInSeconds(31536000);
                    }
                    else
                    {
                        hsts.disable();
                    }
                }));

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/favicon.ico", "/manage/favicon.ico", "/bastion.png**", "/html/**", "/css/**", "/docs/**",
                        "/fonts/**", "/img/**", "/ajax/**", "/js/**", "/bastion/**",
                        "/druid/**", "/error", "/actuator/health",
                        "/manage/captcha/**", "/manage/login", "/manage/register", "/manage/unauth")
                .permitAll()
                .anyRequest().authenticated());

        http.formLogin(AbstractHttpConfigurer::disable);
        http.httpBasic(AbstractHttpConfigurer::disable);

        http.securityContext(context -> context.securityContextRepository(securityContextRepository));

        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionFixation(fixation -> fixation.changeSessionId())
                .maximumSessions(maxSession > 0 ? maxSession : -1)
                .maxSessionsPreventsLogin(false)
                .expiredUrl(loginUrl + "?kickout=1")
                .sessionRegistry(sessionRegistry));

        http.logout(logout -> logout
                .logoutRequestMatcher(request -> "/manage/logout".equals(request.getServletPath())
                        && "POST".equalsIgnoreCase(request.getMethod()))
                .addLogoutHandler(logoutHandler)
                .logoutSuccessUrl(loginUrl)
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID", "SESSION", "bastion-boot-remember-me"));

        if (rememberMeEnabled)
        {
            http.rememberMe(remember -> remember.rememberMeServices(rememberMeServices));
        }

        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler));

        if (csrfEnabled)
        {
            List<String> whites = StringUtils.str2List(csrfWhites, ",");
            http.addFilterBefore(new CsrfValidateFilter(whites), AuthorizationFilter.class);
        }

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager()
    {
        return new ProviderManager(List.of(authenticationProvider));
    }

    @Bean
    public SecurityContextRepository securityContextRepository()
    {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy(SessionRegistry sessionRegistry)
    {
        List<SessionAuthenticationStrategy> delegates = new ArrayList<>();
        ConcurrentSessionControlAuthenticationStrategy concurrent = new ConcurrentSessionControlAuthenticationStrategy(sessionRegistry);
        concurrent.setMaximumSessions(maxSession > 0 ? maxSession : -1);
        concurrent.setExceptionIfMaximumExceeded(false);
        delegates.add(concurrent);
        delegates.add(new ChangeSessionIdAuthenticationStrategy());
        delegates.add(new RegisterSessionAuthenticationStrategy(sessionRegistry));
        return new CompositeSessionAuthenticationStrategy(delegates);
    }

    @Bean
    public RememberMeServices rememberMeServices()
    {
        if (requireRememberMeKey && StringUtils.isEmpty(rememberMeKey))
        {
            throw new IllegalStateException("生产环境必须配置 bastion.security.remember-me-key（BASTION_REMEMBER_ME_KEY）");
        }
        String key = StringUtils.isNotEmpty(rememberMeKey) ? rememberMeKey : LocalRememberMeKeyStore.loadOrCreate();
        TokenBasedRememberMeServices services = new TokenBasedRememberMeServices(key, userDetailsService);
        services.setParameter("rememberMe");
        services.setCookieName("bastion-boot-remember-me");
        services.setTokenValiditySeconds(rememberMeValidityDays * 24 * 3600);
        return services;
    }

    @Bean
    public ServletListenerRegistrationBean<HttpSessionEventPublisher> httpSessionEventPublisher()
    {
        return new ServletListenerRegistrationBean<>(new HttpSessionEventPublisher());
    }
}
