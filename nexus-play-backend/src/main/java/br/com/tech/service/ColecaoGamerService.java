package br.com.tech.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.tech.dto.request.PersistirColecaoGamer;
import br.com.tech.dto.response.JogoDTO;
import br.com.tech.entity.ColecaoGamer;
import br.com.tech.entity.Usuario;
import br.com.tech.mapper.JogoMapper;
import br.com.tech.repository.ColecaoGamerRepository;
import br.com.tech.repository.UsuarioRepository;

@Service
public class ColecaoGamerService {
	private static final Logger log = LoggerFactory.getLogger(ColecaoGamerService.class);

	private final ColecaoGamerRepository colecaoGamerRepository;
	private final UsuarioRepository usuarioRepository;

	public ColecaoGamerService(ColecaoGamerRepository colecaoGamerRepository, UsuarioRepository usuarioRepository) {
		this.colecaoGamerRepository = colecaoGamerRepository;
		this.usuarioRepository = usuarioRepository;
	}
	
	public Page<ColecaoGamer> buscarColecoesGamerUsuario(String usuarioId, Pageable pageable) {
		log.debug("Buscando coleções do usuário id={} (página={}, tamanho={})", usuarioId, pageable.getPageNumber(), pageable.getPageSize());
		
		return colecaoGamerRepository.buscarColecoesUsuarioId(usuarioId, pageable);
	}
	
	public List<ColecaoGamer> buscarColecaoGamerPertenceJogoIdDoUsuarioId(int idJogo, String idUsuario) {
		log.debug("Buscando coleções do usuário id={} que contêm o jogo id={}", idUsuario, idJogo);
		
		return colecaoGamerRepository.buscarColecoesGamerContemJogoIdUsuarioId(idJogo, idUsuario);
	}

	@Transactional(readOnly = true)
	public List<JogoDTO> buscarJogosPorColecaoId(int colecaoId) {
		log.info("Buscando jogos da coleção id={}", colecaoId);
		
		ColecaoGamer colecaoGamer = colecaoGamerRepository.findById(colecaoId).orElseThrow();

		List<JogoDTO> jogos = colecaoGamer.getJogos()
					.stream()
					.map(JogoMapper::toDTO)
					.toList();

		log.debug("Encontrados {} jogo(s) na coleção id={}", jogos.size(), colecaoId);
		
		return jogos;
	}
	
	public ColecaoGamer persistirColecao(PersistirColecaoGamer persistirColecao) {
		ColecaoGamer colecaoGamer = new ColecaoGamer();
		
		boolean isAlteracao = persistirColecao.idColecao() > 0;
		
		if (isAlteracao) {
			colecaoGamer.setId(persistirColecao.idColecao());
			
			Optional<Usuario> optional = usuarioRepository.findById(persistirColecao.idUsuario());
			
			Usuario usuario = optional.orElseThrow(() -> {
				log.warn("Tentativa de alterar coleção id={} com usuário inexistente id={}", persistirColecao.idColecao(), persistirColecao.idUsuario());
				
				return new UsernameNotFoundException("Usuario não encontrado");
			});
			
			colecaoGamer.setUsuario(usuario);
			
		} else {
			Usuario usuario = new Usuario();
			
			usuario.setId(persistirColecao.idUsuario());
			
			colecaoGamer.setUsuario(usuario);
		}
		
		colecaoGamer.setNome(persistirColecao.nome());
		
		colecaoGamer.setDescricao(persistirColecao.descricao());
		
		ColecaoGamer colecaoSalva = colecaoGamerRepository.save(colecaoGamer);

		if (isAlteracao) {
			log.info("Coleção alterada com sucesso: id={}, nome='{}', usuarioId={}", colecaoSalva.getId(), colecaoSalva.getNome(), persistirColecao.idUsuario());
		
		} else {
			log.info("Coleção cadastrada com sucesso: id={}, nome='{}', usuarioId={}", colecaoSalva.getId(), colecaoSalva.getNome(), persistirColecao.idUsuario());
		}

		return colecaoSalva;
	}
	
	public void excluirColecaoGamerId(int colecaoId) {
		log.info("Excluindo coleção id={}", colecaoId);
        
		colecaoGamerRepository.deleteById(colecaoId);
	}
}