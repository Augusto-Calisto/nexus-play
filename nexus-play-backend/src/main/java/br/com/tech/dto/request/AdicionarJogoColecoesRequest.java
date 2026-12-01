package br.com.tech.dto.request;

import br.com.tech.api.rawg.model.JogoRawg;

import java.util.List;

public record AdicionarJogoColecoesRequest(
    List<Integer> listaIdColecoesGamer,
    JogoRawg jogo,
    String idUsuario
){}