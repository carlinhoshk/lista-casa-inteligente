package br.com.casalista.lista.dto;

import br.com.casalista.lista.model.Morador;

import java.util.List;

/**
 * Representação pública do morador.
 *
 * <p>IMPORTANTE (privacidade): expõe apenas os RÓTULOS públicos das restrições
 * ("sem glúten"). O motivo privado jamais entra nesta DTO — é o equivalente,
 * no nosso estudo, às sharing rules do Muse Network.</p>
 */
public record MoradorResponse(Long id, String nome, List<String> restricoesPublicas) {

    public static MoradorResponse de(Morador morador) {
        return new MoradorResponse(morador.getId(), morador.getNome(), morador.getRotulosPublicosDeRestricoes());
    }
}
