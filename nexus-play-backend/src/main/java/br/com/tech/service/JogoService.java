package br.com.tech.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.com.tech.dto.request.AdicionarJogoColecoesRequest;
import br.com.tech.mapper.JogoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.tech.entity.ColecaoGamer;
import br.com.tech.entity.Jogo;
import br.com.tech.repository.ColecaoGamerRepository;
import br.com.tech.repository.JogoRepository;

@Service
public class JogoService {
    private static final Logger log = LoggerFactory.getLogger(JogoService.class);

    private final JogoRepository jogoRepository;
    private final ColecaoGamerRepository colecaoGamerRepository;

    @Autowired
    public JogoService(JogoRepository jogoRepository, ColecaoGamerRepository colecaoGamerRepository) {
        this.jogoRepository = jogoRepository;
        this.colecaoGamerRepository = colecaoGamerRepository;
    }

    @Transactional
    public List<ColecaoGamer> persistirJogoNasColecoesGamer(AdicionarJogoColecoesRequest dto) {
        List<Integer> idColecoesGamerSelecionados = dto.listaIdColecoesGamer();

        Jogo jogo = JogoMapper.toEntity(dto.jogo());

        List<ColecaoGamer> colecoesGamer = new ArrayList<>();

        Optional<Jogo> optional = jogoRepository.findById(jogo.getId());

        if (optional.isEmpty()) {
            jogo = jogoRepository.saveAndFlush(jogo);
            
            log.info("Jogo cadastrado no banco: id={}, nome='{}'", jogo.getId(), jogo.getNome());

        } else {
            jogo = optional.get();
        }

        for (int idColecaoGamer : idColecoesGamerSelecionados) {
            ColecaoGamer colecao = colecaoGamerRepository.findById(idColecaoGamer).orElseThrow();

            boolean colecaoGamerContemJogo = colecao.getJogos().contains(jogo);

            if(!colecaoGamerContemJogo) {
                colecao.getJogos().add(jogo);

                ColecaoGamer colecaoGamerSalva = colecaoGamerRepository.saveAndFlush(colecao);

                colecoesGamer.add(colecaoGamerSalva);

                log.info("Jogo id={} adicionado à coleção id={} (usuarioId={})", jogo.getId(), idColecaoGamer, dto.idUsuario());
            }
        }

        return colecoesGamer;
    }

    @Transactional
    public void atualizarJogoNasColecoesGamer(AdicionarJogoColecoesRequest dto) {
        List<Integer> idColecoesGamerSelecionados = dto.listaIdColecoesGamer();

        int jogoId = dto.jogo().getId();

        String idUsuario = dto.idUsuario();

        if (idColecoesGamerSelecionados.isEmpty()) {
            List<ColecaoGamer> colecoesGamer = colecaoGamerRepository.buscarColecoesGamerContemJogoIdUsuarioId(jogoId, idUsuario);

            for (ColecaoGamer colecao : colecoesGamer) {
                colecao.getJogos().removeIf((jogo) -> jogo.getId() == jogoId);

                colecaoGamerRepository.saveAndFlush(colecao);

                log.info("Jogo id={} removido da coleção id={} (usuarioId={})", jogoId, colecao.getId(), idUsuario);
            }

        } else {
            Jogo jogo = jogoRepository.findById(jogoId).orElseThrow();

            List<ColecaoGamer> colecoesGamerUsuario = colecaoGamerRepository.findByUsuarioIdOrderByNomeAsc(idUsuario);

            for (int idColecoesGamerSelecionadoFrontEnd : idColecoesGamerSelecionados) {
                for (ColecaoGamer colecaoGamer : colecoesGamerUsuario) {
                    boolean colecaoGamerContemJogo = colecaoGamer.getJogos().contains(jogo);

                    if (!colecaoGamerContemJogo) {
                        colecaoGamer.getJogos().add(jogo);

                        colecaoGamerRepository.saveAndFlush(colecaoGamer);

                        log.info("Jogo id={} adicionado à coleção id={} (usuarioId={})", jogoId, colecaoGamer.getId(), idUsuario);

                    } else {
                        boolean colecaoFoiSelecionada = idColecoesGamerSelecionados.contains(colecaoGamer.getId());

                        if (!colecaoFoiSelecionada) {
                            boolean removeuJogo = colecaoGamer.getJogos().removeIf((j) -> j.getId() == jogoId && colecaoGamer.getId() != idColecoesGamerSelecionadoFrontEnd);

                            if (removeuJogo) {
                                colecaoGamerRepository.saveAndFlush(colecaoGamer);

                                log.info("Jogo id={} removido da coleção id={} (usuarioId={})", jogoId, colecaoGamer.getId(), idUsuario);
                            }
                        }
                    }
                }
            }
        }
    }
}