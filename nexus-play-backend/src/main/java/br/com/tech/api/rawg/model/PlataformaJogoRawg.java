package br.com.tech.api.rawg.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonAlias;

public class PlataformaJogoRawg implements Serializable {
    
    @JsonAlias(value = "platform")
    private PlataformaInfo plataforma;
    
    public PlataformaJogoRawg() {
    	this.plataforma = new PlataformaInfo();
    }

	public PlataformaInfo getPlataforma() {
		return plataforma;
	}

	public void setPlataforma(PlataformaInfo plataforma) {
		this.plataforma = plataforma;
	}
}