package com.mycom.aispringboot.util;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mycom.aispringboot.common.ResultCode;
import com.mycom.aispringboot.config.SecurityConfig;
import com.mycom.aispringboot.dto.response.UserLoginResponseDTO;
import com.mycom.aispringboot.enumClass.UserStatus;
import com.mycom.aispringboot.service.UserService;

import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtAuthticationFilter extends OncePerRequestFilter{
    @Resource
    private UserService userService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String requestUrl = request.getRequestURI();
        // 检查是否为公开路径
        return SecurityConfig.isPublicPath(requestUrl);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        // 获取请求的URI和方法
        String requestUri = request.getRequestURI();
        String method = request.getMethod();
        System.out.println(requestUri + " " + method);
        // 1. 提取 JWT Token
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        if(StringUtils.hasText(token)){
            // 2. 验证token并获取用户信息
            JwtTokenUtil.TokenValidationResult validationResult = JwtTokenUtil.validateToken(token);
            if(validationResult != null && validationResult.isValid()){
                // 3. 查询用户信息验证用户的状态
                UserLoginResponseDTO.UserDetailResponseDTO user = userService.getUserById(validationResult.getUserId());
                if(user != null && UserStatus.NORMAL.getCode().equals(user.getStatus())){
                    // 4. 创建Spring Security认证对象
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + validationResult.getRoleType())
                    );

                    // 5.创建UsernamePasswordAuthenticationToken对象
                    UsernamePasswordAuthenticationToken authcation = new UsernamePasswordAuthenticationToken(
                        validationResult.getUsername(), // 用户名作为主体
                        null,
                        authorities
                    );

                    // 6. 设置认证信息到Spring Security上下文
                    SecurityContextHolder.getContext().setAuthentication(authcation);

                    // 7. 将token存储到请求属性中
                    request.setAttribute("jwtToken", token);
                }else{
                    clearSecurityContext();
                    ResponseUtil.writeError(response, ResultCode.TOKEN_ACCESS_FORBIDDEN);
                }
            } else {
                // 清理上下文
                clearSecurityContext();
                ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
                return;
            }
        } else {
            // 清理上下文
            clearSecurityContext();
            ResponseUtil.writeError(response, ResultCode.ACCESS_UNAUTHORIZED);
            return;
        }
        // 继续过滤器链
        chain.doFilter(request, response);
    }

    // 清理Spring Security上下文
    private void clearSecurityContext(){
        SecurityContextHolder.clearContext();
    }
}
