package br.com.tech.api.rawg.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonAlias;

public class EmpresaFornecedoraJogoRawg implements Serializable {

	@JsonAlias(value = "id")
	private int id;
	
	@JsonAlias(value = "store")
	private Loja loja;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Loja getLoja() {
		return loja;
	}

	public void setLoja(Loja loja) {
		this.loja = loja;
	}
}