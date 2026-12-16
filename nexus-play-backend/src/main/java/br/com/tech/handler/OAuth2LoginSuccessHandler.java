package br.com.tech.handler;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import br.com.tech.entity.Regra;
import br.com.tech.entity.Usuario;
import br.com.tech.service.AuthCookieFactory;
import br.com.tech.service.JwtService;
import br.com.tech.service.UsuarioService;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {
	private static final Logger log = LoggerFactory.getLogger(OAuth2LoginSuccessHandler.class);

	private final UsuarioService usuarioService;
	private final JwtService jwtService;
	private final AuthCookieFactory authCookieFactory;

    @Value("${app.frontend.url}")
    private String frontEndUrl;
    
    @Value("${app.jwt.expiracao-ms}")
    private long expiracaoMs;
    
    public OAuth2LoginSuccessHandler(UsuarioService usuarioService, JwtService jwtService, AuthCookieFactory authCookieFactory) {
		this.usuarioService = usuarioService;
		this.jwtService = jwtService;
		this.authCookieFactory = authCookieFactory;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
    	OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
                
        String email = oauthUser.getAttribute("email");
                
        Usuario usuario = (Usuario) usuarioService.loadUserByUsername(email);

        Set<String> regras = usuario.getRegras().stream()
		                		.map(Regra::getAuthority)
		                		.collect(Collectors.toSet());

        String jwt = jwtService.gerarToken(email, regras);

        ResponseCookie cookie = authCookieFactory.criar(jwt);
        
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

		log.info("Login OAuth2 concluído com sucesso para '{}'", email);

        response.sendRedirect(frontEndUrl + "/oauth-callback");  // redireciona sem NENHUM dado sensível na URL
    }
}