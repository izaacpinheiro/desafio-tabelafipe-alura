package br.com.izaacpinheiro.TabelaFIPE.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ModeloRequestDTO(List<Dados> modelos) {
}
