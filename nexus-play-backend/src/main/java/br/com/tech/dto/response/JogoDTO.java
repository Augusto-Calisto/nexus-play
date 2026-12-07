package br.com.tech.dto.response;

import java.util.List;

public record JogoDTO(
    int id,
    String nome,
    String urlWebsite,
    String dataLancamento,
    String descricao,
    String urlImagem,
    double mediaGeral,
    double tempo,
    int totalConquistas,
    int quantidadeAvaliacao,
    List<ItemNomeDTO> generos,
    List<ItemNomeDTO> modos,
    List<PlataformaItemDTO> plataformas,
    List<ItemNomeDTO> desenvolvedores,
    List<ItemNomeDTO> publicadoras,
    List<FornecedoraItemDTO> fornecedoras,
    List<ImagemItemDTO> imagens
) {
    public record ItemNomeDTO(int id, String nome) {}

    public record PlataformaItemDTO(ItemNomeDTO plataforma) {}

    public record LojaItemDTO(int id, String nome, String site, String urlImagem) {}

    public record FornecedoraItemDTO(int id, LojaItemDTO loja) {}

    public record ImagemItemDTO(int id, String url) {}
}
