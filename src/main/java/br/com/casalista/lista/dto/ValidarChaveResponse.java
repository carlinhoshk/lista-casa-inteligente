package br.com.casalista.lista.dto;

/**
 * Resultado da validação da chave do rodapé.
 * A consulta só por chave tem captcha na SEFAZ — este retorno devolve a URL oficial
 * para um humano (ou o navegador do Muse) abrir e copiar o link completo do QR.
 */
public record ValidarChaveResponse(
        String chaveNormalizada,
        boolean valida,
        String urlConsultaPublica,
        String instrucao
) {
}
