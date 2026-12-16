package br.com.tech.filter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.com.tech.service.AuthCookieFactory;
import br.com.tech.service.JwtService;

import io.jsonwebtoken.Claims;

@Component
public class JwtCookieAuthFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(JwtCookieAuthFilter.class);

    private final JwtService jwtService;
    private final AuthCookieFactory authCookieFactory;

    public JwtCookieAuthFilter(JwtService jwtService, AuthCookieFactory authCookieFactory) {
        this.jwtService = jwtService;
        this.authCookieFactory = authCookieFactory;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        
        return 
            "/auth/login".equals(path) || 
            "/usuario/cadastrar".equals(path) || 
            path.startsWith("/oauth2/") || 
            path.startsWith("/login/oauth2/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = extrairTokenCookie(request);

            if (token != null && !token.isBlank()) {
                try {
                    Claims claims = jwtService.tokenExpirado(token);
                    
                    String email = claims.getSubject();

                    if (email != null && !email.isBlank()) {
                        Set<String> roles = jwtService.extrairRoles(claims);

                        List<SimpleGrantedAuthority> authorities = roles.stream()
                                .map(SimpleGrantedAuthority::new)
                                .toList();

                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(email, null, authorities);
                        
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }

                } catch (Exception e) {
                    SecurityContextHolder.clearContext();

                    log.warn("Token JWT inválido ou expirado na requisição {} {}: {}", request.getMethod(), request.getRequestURI(), e.getMessage());

                    // Token inválido/expirado: limpa o cookie e segue sem autenticar (endpoint protegido devolve 401)
                    response.addHeader(HttpHeaders.SET_COOKIE, authCookieFactory.limpar().toString());
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extrairTokenCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;

        return Arrays.stream(request.getCookies())
                .filter(c -> AuthCookieFactory.NOME_COOKIE.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }
}