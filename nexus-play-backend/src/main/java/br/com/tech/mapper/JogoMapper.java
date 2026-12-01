package br.com.tech.mapper;

import br.com.tech.api.rawg.model.JogoRawg;
import br.com.tech.entity.*;

import java.time.LocalDate;
import java.util.ArrayList;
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
}
