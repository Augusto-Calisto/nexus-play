package br.com.tech.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.tech.dto.request.PersistirColecaoGamer;
import br.com.tech.dto.response.ColecaoGamerDTO;
import br.com.tech.dto.response.JogoDTO;
import br.com.tech.dto.response.PaginacaoColecaoGamer;
import br.com.tech.entity.ColecaoGamer;
import br.com.tech.mapper.ColecaoGamerMapper;
import br.com.tech.service.ColecaoGamerService;

@RestController
@RequestMapping(value = "/colecao")
public class ColecaoGamerController {	
	private final ColecaoGamerService colecaoGamerService;

	public ColecaoGamerController(ColecaoGamerService colecaoGamerService) {
		this.colecaoGamerService = colecaoGamerService;
	}
	
	@GetMapping(value = "/usuario/{id}")
	public ResponseEntity<PaginacaoColecaoGamer> buscarTodasColecoesGamerUsuario(@PathVariable(value="id") String usuarioId, @RequestParam(value="numero-pagina", defaultValue="0") int numeroPagina, @RequestParam(value="quantidade-pagina", defaultValue="5") int quantidadePagina) {		
		Page<ColecaoGamer> pageColecoes = colecaoGamerService.buscarColecoesGamerUsuario(usuarioId, PageRequest.of(numeroPagina, quantidadePagina));
		
		List<ColecaoGamerDTO> colecoesGamerDTO = pageColecoes.getContent().stream()
														.map(ColecaoGamerMapper::toDTO)
														.collect(Collectors.toList());
		
		PaginacaoColecaoGamer paginacao = new PaginacaoColecaoGamer();
		
		paginacao.setColecoes(colecoesGamerDTO);
		
		paginacao.setNumeroPagina(pageColecoes.getNumber());
		
		paginacao.setQuantidadePagina(pageColecoes.getNumberOfElements());
		
		paginacao.setTotal(pageColecoes.getTotalElements());
		
		paginacao.setTotalPaginas(pageColecoes.getTotalPages());
		
		return ResponseEntity.status(HttpStatus.OK).body(paginacao);
	}
	
	@GetMapping(value = "/buscar/jogo/{idJogo}/usuario/{idUsuario}")
	public ResponseEntity<List<ColecaoGamerDTO>> buscarColecoesGamerDoJogoUsuario(@PathVariable(value="idJogo") int jogoId, @PathVariable(value="idUsuario") String usuarioId) {
		List<ColecaoGamer> colecoes = colecaoGamerService.buscarColecaoGamerPertenceJogoIdDoUsuarioId(jogoId, usuarioId);

		List<ColecaoGamerDTO> colecoesGamerDTO = colecoes.stream()
														.map(ColecaoGamerMapper::toDTO)
														.collect(Collectors.toList());

		return ResponseEntity.status(HttpStatus.OK).body(colecoesGamerDTO);
	}

	@GetMapping(value = "/{id}/jogos")
	public ResponseEntity<List<JogoDTO>> buscarJogosDaColecao(@PathVariable(value="id") int colecaoId) {
		List<JogoDTO> jogos = colecaoGamerService.buscarJogosPorColecaoId(colecaoId);

		return ResponseEntity.status(HttpStatus.OK).body(jogos);
	}
	
	@PostMapping(value = "/criar")
	public ResponseEntity<String> cadastrarColecaoGamer(@RequestBody PersistirColecaoGamer colecaoGamer) {		
		ColecaoGamer colecaoGamerCadastrada = colecaoGamerService.persistirColecao(colecaoGamer);
				
		return ResponseEntity.status(HttpStatus.CREATED).body("Coleção '" + colecaoGamerCadastrada.getNome() + "' criada com sucesso");
	}
	
	@PutMapping(value = "/alterar")
	public ResponseEntity<String> alterarColecaoGamer(@RequestBody PersistirColecaoGamer colecaoGamer) {		
		colecaoGamerService.persistirColecao(colecaoGamer);
		
		return ResponseEntity.status(HttpStatus.OK).body("Coleção alterada com sucesso");
	}
	
	@DeleteMapping(value = "/excluir/{id}")
	public ResponseEntity<String> excluirColecaoGamer(@PathVariable(value="id") int colecaoId) {
		colecaoGamerService.excluirColecaoGamerId(colecaoId);
		
		return ResponseEntity.status(HttpStatus.OK).body("Coleção excluída");
	}
}