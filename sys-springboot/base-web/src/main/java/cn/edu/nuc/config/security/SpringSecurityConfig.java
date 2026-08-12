package cn.edu.nuc.config.security;

import cn.edu.nuc.config.security.detailservice.CustomerUserDetailService;
import cn.edu.nuc.config.security.handler.CustomAccessDeineHandler;
import cn.edu.nuc.config.security.handler.LoginFailureHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @Configuration: 表明SpringSecurityConfig类是一个配置类
 * @EnableWebSecurity：启动springsecurity
 * @EnableMethodSecurity(prePostEnabled = true) : 启用springsecurity的注解
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SpringSecurityConfig {
    @Autowired
    private CustomerUserDetailService customerUserDetailService;
    @Autowired
    private LoginFailureHandler loginFailureHandler;
    @Autowired
    private CustomAccessDeineHandler customAccessDeineHandler;


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // 临时跳过token校验，方便前端测试，不再注册CheckTokenFilter
        http
                //解决跨域
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .headers((headers) -> headers.frameOptions((HeadersConfigurer.FrameOptionsConfig::disable)))
                //无状态
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 鉴权白名单, 配置绕过鉴权的接口
                .authorizeHttpRequests((authorized ) ->authorized
                        // 这里过滤一些 不需要token的接口地址
                        .requestMatchers("/api/sysUser/getImage", "/api/sysUser/login","/api/upload/uploadImage","/images/**").permitAll()
                        // 临时全部放行，跳过鉴权，方便前端测试
                        .anyRequest().permitAll()
                )
                //指定 登录鉴权时 查询用户信息的实现类
                .userDetailsService(customerUserDetailService)
                // 自定义异常处理
                .exceptionHandling((exceptionHandling) -> exceptionHandling
                        .authenticationEntryPoint(loginFailureHandler) // 匿名处理
                        .accessDeniedHandler(customAccessDeineHandler)  // 无权限处理
                );
        // 构建过滤链并返回
        return http.build();
    }

    //注入AuthenticationManager
    @Bean
    public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

}
