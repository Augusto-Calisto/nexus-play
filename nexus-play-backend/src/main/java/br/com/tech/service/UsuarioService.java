package br.com.tech.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Service;

import br.com.tech.dto.request.CadastroUsuario;
import br.com.tech.entity.Regra;
import br.com.tech.entity.Usuario;
import br.com.tech.exception.RegraNaoExisteException;
import br.com.tech.exception.UsuarioExistenteException;
import br.com.tech.repository.RegraRepository;
import br.com.tech.repository.UsuarioRepository;

@Service
public class UsuarioService implements UserDetailsService, AuthenticationSuccessHandler {
	private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

	private final UsuarioRepository usuarioRepository;
	private final RegraRepository regraRepository;
	private final JwtService jwtService;
	private final AuthCookieFactory cookieFactory;
	private final PasswordEncoder passwordEncoder;

	public UsuarioService(UsuarioRepository usuarioRepository, RegraRepository regraRepository, JwtService jwtService, AuthCookieFactory cookieFactory, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.regraRepository = regraRepository;
		this.jwtService = jwtService;
		this.cookieFactory = cookieFactory;
		this.passwordEncoder = passwordEncoder;
	}
	
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		Usuario usuario = (Usuario) authentication.getPrincipal();
 	    
		Set<String> regras = usuario.getRegras().stream()
						        		.map(Regra::getAuthority)
						        		.collect(Collectors.toSet());
		
		String jwt = jwtService.gerarToken(usuario.getEmail(), regras);
				
		ResponseCookie cookie = cookieFactory.criar(jwt);
		
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

		log.info("Token JWT emitido com sucesso para o usuário '{}'", usuario.getEmail());
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		log.debug("Buscando usuário pelo email '{}'", username);
		
		Optional<Usuario> optional = usuarioRepository.findByEmail(username);
		
		if(optional.isPresent()) {
			return optional.get();
		}
		
		log.warn("Usuário não encontrado para o email '{}'", username);
		
		throw new UsernameNotFoundException("Usuario e/ou senha inválidos");
	}
	
	public Usuario cadastrarNovoUsuario(CadastroUsuario cadastroUsuario) {
		String username = cadastroUsuario.username();
		
		String email = cadastroUsuario.email().toLowerCase();

		log.info("Iniciando cadastro de novo usuário: username='{}', email='{}'", username, email);
		
		Optional<Usuario> optionalUsuario = usuarioRepository.findByUsernameOrEmail(username, email);
		
		if(optionalUsuario.isPresent()) {
			String mensagemErro = "";
			
			Usuario usuario = optionalUsuario.get();
			
			if (usuario.getUsername().equalsIgnoreCase(username)) {
				mensagemErro = "Username '" + username + "' já existe. Utilize outro username";
				
			} else {
				mensagemErro = "Email '" + email + "' já existe. Utilize outro email";
			}
			
			log.warn("Cadastro rejeitado para username='{}', email='{}': {}", username, email, mensagemErro);
			
			throw new UsuarioExistenteException(mensagemErro);
		}
		
		String nome = cadastroUsuario.nome().toUpperCase();
		
		String senhaCriptografada = passwordEncoder.encode(cadastroUsuario.senha());
		
		Optional<Regra> optionalRegra = regraRepository.findByNome("ROLE_USUARIO_LOCAL");
		
		Regra regra = optionalRegra.orElseThrow(() -> {
			log.error("Regra padrão 'ROLE_USUARIO_LOCAL' não encontrada no banco de dados");
			
			return new RegraNaoExisteException("Regra 'ROLE_USUARIO_LOCAL' não existe");
		});
						
		Usuario usuario = new Usuario(nome, username, email, senhaCriptografada, List.of(regra));
					
		Usuario usuarioSalvo = usuarioRepository.saveAndFlush(usuario);
		
		log.info("Usuário cadastrado com sucesso: id={}, username='{}', email='{}'", usuarioSalvo.getId(), usuarioSalvo.getUsername(), usuarioSalvo.getEmail());

		return usuarioSalvo;
	}
}