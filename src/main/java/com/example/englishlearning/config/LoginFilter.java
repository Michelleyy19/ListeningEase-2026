package com.example.englishlearning.config;

import com.example.englishlearning.entity.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 基于原生 Servlet Filter 的登录访问控制
 * 拦截后台管理、收藏本与评论接口，未登录时跳转登录页
 */
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        String path = req.getRequestURI();
        String contextPath = req.getContextPath();
        String relativePath = path.substring(contextPath.length());

        if (relativePath.startsWith("/admin")) {
            if (user == null) {
                resp.sendRedirect(contextPath + "/login?redirect=" + relativePath);
                return;
            }
            if (!"admin".equals(user.getRole())) {
                resp.sendRedirect(contextPath + "/?error=forbidden");
                return;
            }
        } else if (relativePath.startsWith("/wordbook") || relativePath.startsWith("/comment")) {
            if (user == null) {
                resp.sendRedirect(contextPath + "/login?redirect=" + relativePath);
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
