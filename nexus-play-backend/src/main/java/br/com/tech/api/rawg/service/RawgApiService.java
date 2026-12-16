package br.com.tech.api.rawg.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import br.com.tech.api.rawg.model.JogoRawg;
import br.com.tech.api.rawg.model.PaginacaoJogoRawg;

@Service
public class RawgApiService {	
	private static final Logger log = LoggerFactory.getLogger(RawgApiService.class);

	private final RestTemplate restTemplate;
	
	@Value(value = "${rawg.api-key}")
	private String apiKey;
	
	public RawgApiService(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	@Cacheable(value = "jogos")
	public PaginacaoJogoRawg buscarTodosJogos(int numeroDaPagina, int quantidadeJogosPorPagina) {
		log.info("Buscando jogos na API RAWG (página={}, quantidade={})", numeroDaPagina, quantidadeJogosPorPagina);
		String urlJogos = String.format("/games?key=%s&page=%d&page_size=%d", apiKey, numeroDaPagina, quantidadeJogosPorPagina);
		
		ResponseEntity<PaginacaoJogoRawg> respostaRawg = restTemplate.getForEntity(urlJogos, PaginacaoJogoRawg.class);
		
		return respostaRawg.getBody();
	}

	@Cacheable(value = "jogo-id")
	public JogoRawg buscarJogoPeloId(int id) {
		log.info("Buscando detalhes do jogo na API RAWG (id={})", id);
		String urlJogos = String.format("/games/%d?key=%s", id, apiKey);
		
		ResponseEntity<JogoRawg> respostaRawg = restTemplate.getForEntity(urlJogos, JogoRawg.class);
		
		return respostaRawg.getBody();
	}

	public PaginacaoJogoRawg buscarJogoPeloNome(String nomeJogo, int numeroDaPagina, int quantidadeJogosPorPagina) {
		log.info("Buscando jogos por nome na API RAWG (termo='{}', página={}, quantidade={})", nomeJogo, numeroDaPagina, quantidadeJogosPorPagina);
		String urlJogos = String.format("/games?key=%s&search=%s&search_precise=%s&page=%d&page_size=%d", apiKey, nomeJogo, "true", numeroDaPagina, quantidadeJogosPorPagina);
		
		ResponseEntity<PaginacaoJogoRawg> respostaRawg = restTemplate.getForEntity(urlJogos, PaginacaoJogoRawg.class);
		
		return respostaRawg.getBody();
	}
}