package cn.campusjob.interceptor;

import cn.campusjob.common.Dto.Principal;
import cn.campusjob.common.JobTypes.Role;
import cn.campusjob.exception.ApiException;
import cn.campusjob.util.JwtTokens;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String PRINCIPAL = "campusPrincipal";
    private final JwtTokens tokens;

    public AuthInterceptor(JwtTokens tokens) {
        this.tokens = tokens;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        Principal principal;
        try {
            principal = tokens.read(authorization.substring(7));
        } catch (JwtException | IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "登录已失效，请重新登录");
        }
        String path = request.getServletPath();
        Role required = path.startsWith("/api/employer") ? Role.EMPLOYER : Role.SEEKER;
        if (principal.role() != required) {
            throw new ApiException(HttpStatus.FORBIDDEN, "当前身份无权执行此操作");
        }
        request.setAttribute(PRINCIPAL, principal);
        return true;
    }
}
