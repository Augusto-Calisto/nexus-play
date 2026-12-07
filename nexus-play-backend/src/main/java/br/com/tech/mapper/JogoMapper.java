package br.com.tech.mapper;

import br.com.tech.api.rawg.model.JogoRawg;
import br.com.tech.dto.response.JogoDTO;
import br.com.tech.entity.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JogoMapper {

    public static Jogo toEntity(JogoRawg jogoDTO) {
        Jogo jogo = new Jogo();

        jogo.setId(jogoDTO.getId());

        jogo.setNome(jogoDTO.getNome());

        jogo.setDataLancamento(LocalDate.parse(jogoDTO.getDataLancamento()));

        jogo.setDescricao(jogoDTO.getDescricao());

        jogo.setQuantidadeAvaliacao(jogoDTO.getQuantidadeAvaliacao());

        jogo.setQuantidadeConquistas(jogoDTO.getQuantidadeConquistas());

        jogo.setWebsite(jogoDTO.getWebsite());

        jogo.setUrlImagem(jogoDTO.getUrlImagem());

        jogo.setTempo(jogoDTO.getTempo());

        jogo.setMedia(jogoDTO.getMedia());


        List<EmpresaDesenvolvedora> desenvolvedores = new ArrayList<>();

        jogoDTO.getDesenvolvedores().forEach((desenvolvedorDTO) -> {
            EmpresaDesenvolvedora desenvolvedor = new EmpresaDesenvolvedora();

            desenvolvedor.setId(desenvolvedorDTO.getId());

            desenvolvedor.setNome(desenvolvedorDTO.getNome());

            desenvolvedores.add(desenvolvedor);
        });

        jogo.setDesenvolvedores(desenvolvedores);


        List<EmpresaFornecedora> fornecedores = new ArrayList<>();

        jogoDTO.getFornecedores().forEach((fornecedorDTO) -> {
            EmpresaFornecedora fornecedor = new EmpresaFornecedora();

            fornecedor.setId(fornecedorDTO.getId());

            fornecedor.setIdLoja(fornecedorDTO.getLoja().getId());

            fornecedor.setNome(fornecedorDTO.getLoja().getNome());

            fornecedor.setUrlDominio(fornecedorDTO.getLoja().getUrlDominio());

            fornecedor.setUrlImagemLoja(fornecedorDTO.getLoja().getUrlImagemLoja());

            fornecedores.add(fornecedor);
        });

        jogo.setFornecedores(fornecedores);


        List<Genero> generos = new ArrayList<>();

        jogoDTO.getGeneros().forEach((generoDTO) -> {
            Genero genero = new Genero();

            genero.setId(generoDTO.getId());

            genero.setNome(generoDTO.getNome());

            generos.add(genero);
        });

        jogo.setGeneros(generos);


        List<Modo> modos = new ArrayList<>();

        jogoDTO.getModos().forEach((modoDTO) -> {
            Modo modo = new Modo();

            modo.setId(modoDTO.getId());

            modo.setNome(modoDTO.getNome());

            modos.add(modo);
        });

        jogo.setModos(modos);


        List<Plataforma> plataformas = new ArrayList<>();

        jogoDTO.getPlataformas().forEach((plataformaDTO) -> {
            Plataforma plataforma = new Plataforma();

            plataforma.setId(plataformaDTO.getPlataforma().getId());

            plataforma.setNome(plataformaDTO.getPlataforma().getNome());

            plataformas.add(plataforma);
        });

        jogo.setPlataformas(plataformas);


        List<EmpresaPublicadora> publicadores = new ArrayList<>();

        jogoDTO.getPublicadores().forEach((publicadorDTO) -> {
            EmpresaPublicadora publicador = new EmpresaPublicadora();

            publicador.setId(publicadorDTO.getId());

            publicador.setNome(publicadorDTO.getNome());

            publicador.setUrlImagemEmpresa(publicadorDTO.getUrlImagemEmpresa());

            publicadores.add(publicador);
        });

        jogo.setPublicadores(publicadores);

        return jogo;
    }

    public static JogoDTO toDTO(Jogo jogo) {
        List<JogoDTO.ItemNomeDTO> generos = jogo.getGeneros() != null
                ? jogo.getGeneros().stream()
                        .map(g -> new JogoDTO.ItemNomeDTO(g.getId(), g.getNome()))
                        .toList()
                : Collections.emptyList();

        List<JogoDTO.ItemNomeDTO> modos = jogo.getModos() != null
                ? jogo.getModos().stream()
                        .map(m -> new JogoDTO.ItemNomeDTO(m.getId(), m.getNome()))
                        .toList()
                : Collections.emptyList();

        List<JogoDTO.PlataformaItemDTO> plataformas = jogo.getPlataformas() != null
                ? jogo.getPlataformas().stream()
                        .map(p -> new JogoDTO.PlataformaItemDTO(new JogoDTO.ItemNomeDTO(p.getId(), p.getNome())))
                        .toList()
                : Collections.emptyList();

        List<JogoDTO.ItemNomeDTO> desenvolvedores = jogo.getDesenvolvedores() != null
                ? jogo.getDesenvolvedores().stream()
                        .map(d -> new JogoDTO.ItemNomeDTO(d.getId(), d.getNome()))
                        .toList()
                : Collections.emptyList();

        List<JogoDTO.ItemNomeDTO> publicadoras = jogo.getPublicadores() != null
                ? jogo.getPublicadores().stream()
                        .map(pub -> new JogoDTO.ItemNomeDTO(pub.getId(), pub.getNome()))
                        .toList()
                : Collections.emptyList();

        List<JogoDTO.FornecedoraItemDTO> fornecedoras = jogo.getFornecedores() != null
                ? jogo.getFornecedores().stream()
                        .map(f -> new JogoDTO.FornecedoraItemDTO(
                                f.getId(),
                                new JogoDTO.LojaItemDTO(
                                        f.getIdLoja() != null ? f.getIdLoja() : 0,
                                        f.getNome(),
                                        f.getUrlDominio(),
                                        f.getUrlImagemLoja()
                                )
                        ))
                        .toList()
                : Collections.emptyList();

        List<JogoDTO.ImagemItemDTO> imagens = jogo.getImagens() != null
                ? jogo.getImagens().stream()
                        .map(img -> new JogoDTO.ImagemItemDTO(img.getId(), img.getUrlImagem()))
                        .toList()
                : Collections.emptyList();

        return new JogoDTO(
                jogo.getId(),
                jogo.getNome(),
                jogo.getWebsite(),
                jogo.getDataLancamento() != null ? jogo.getDataLancamento().toString() : null,
                jogo.getDescricao(),
                jogo.getUrlImagem(),
                jogo.getMedia(),
                jogo.getTempo(),
                jogo.getQuantidadeConquistas(),
                jogo.getQuantidadeAvaliacao(),
                generos,
                modos,
                plataformas,
                desenvolvedores,
                publicadoras,
                fornecedoras,
                imagens
        );
    }
}
