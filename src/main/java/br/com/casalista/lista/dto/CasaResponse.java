package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.Casa;

import java.math.BigDecimal;

/** Representação pública da casa na API. */
public record CasaResponse(Long id, String nome, BigDecimal orcamentoMensal) {

    public static CasaResponse de(Casa casa) {
        return new CasaResponse(casa.getId(), casa.getNome(), casa.getOrcamentoMensal());
    }
}
