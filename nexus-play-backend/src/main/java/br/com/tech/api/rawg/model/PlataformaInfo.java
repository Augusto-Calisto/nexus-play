package br.com.tech.api.rawg.model;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.io.Serializable;

public class PlataformaInfo implements Serializable {

    @JsonAlias(value = "id")
    private int id;

    @JsonAlias(value = "name")
    private String nome;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
