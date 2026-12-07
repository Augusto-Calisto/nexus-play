package br.com.tech.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
	private final ColecaoGamerRepository colecaoGamerRepository;
	private final UsuarioRepository usuarioRepository;

	public ColecaoGamerService(ColecaoGamerRepository colecaoGamerRepository, UsuarioRepository usuarioRepository) {
		this.colecaoGamerRepository = colecaoGamerRepository;
		this.usuarioRepository = usuarioRepository;
	}
	
	public Page<ColecaoGamer> buscarColecoesGamerUsuario(String usuarioId, Pageable pageable) {
		return colecaoGamerRepository.buscarColecoesUsuarioId(usuarioId, pageable);
	}
	
	public List<ColecaoGamer> buscarColecaoGamerPertenceJogoIdDoUsuarioId(int idJogo, String idUsuario) {
		return colecaoGamerRepository.buscarColecoesGamerContemJogoIdUsuarioId(idJogo, idUsuario);
	}

	@Transactional(readOnly = true)
	public List<JogoDTO> buscarJogosPorColecaoId(int colecaoId) {
		ColecaoGamer colecaoGamer = colecaoGamerRepository.findById(colecaoId).orElseThrow();

		return colecaoGamer.getJogos()
					.stream()
					.map(JogoMapper::toDTO)
					.toList();
	}
	
	public ColecaoGamer persistirColecao(PersistirColecaoGamer persistirColecao) {
		ColecaoGamer colecaoGamer = new ColecaoGamer();
		
		if (persistirColecao.idColecao() > 0) {
			colecaoGamer.setId(persistirColecao.idColecao());
			
			Optional<Usuario> optional = usuarioRepository.findById(persistirColecao.idUsuario());
			
			Usuario usuario = optional.orElseThrow(() -> new UsernameNotFoundException("Usuario não encontrado"));
			
			colecaoGamer.setUsuario(usuario);
			
		} else {
			Usuario usuario = new Usuario();
			
			usuario.setId(persistirColecao.idUsuario());
			
			colecaoGamer.setUsuario(usuario);
		}
		
		colecaoGamer.setNome(persistirColecao.nome());
		
		colecaoGamer.setDescricao(persistirColecao.descricao());
		
		return colecaoGamerRepository.save(colecaoGamer);
	}
	
	public void excluirColecaoGamerId(int colecaoId) {
        colecaoGamerRepository.deleteById(colecaoId);
	}
}