package br.com.casalista.lista.balcao;

import br.com.casalista.lista.dto.ImportarNotaResponse;
import br.com.casalista.lista.dto.ValidarChaveResponse;
import br.com.casalista.lista.exception.NotaFiscalException;
import br.com.casalista.lista.model.CategoriaItem;
import br.com.casalista.lista.model.CompraImportada;
import br.com.casalista.lista.model.ItemDespensa;
import br.com.casalista.lista.repository.CompraImportadaRepository;
import br.com.casalista.lista.repository.ItemDespensaRepository;
import br.com.casalista.lista.service.CasaService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adaptação do Balcão para o <b>rodapé da NFC-e</b> (Foto 1) — sem OCR de itens.
 *
 * <p>A foto do corpo da nota tem letra miúda, desbotada e girada: OCR ali é frágil.
 * O rodapé, não: a <b>chave de 44 dígitos</b> é grande e legível, e o <b>QR</b> leva à
 * consulta resumida oficial da SEFAZ, que devolve nome/código/quantidade/unidade/preço
 * de cada item em HTML estruturado. Este serviço usa só essas duas fontes:</p>
 * <ul>
 *   <li><b>Chave</b> → valida formato + dígito verificador (módulo 11) e devolve a URL
 *       oficial. Só por chave a SEFAZ exige captcha — o backend não finge resolver isso;</li>
 *   <li><b>Link completo do QR</b> (`ConsultaQRCode.aspx?p=...`) → o backend busca a página
 *       oficial (com User-Agent de navegador, senão o WAF rejeita) e importa os itens:
 *       soma ao estoque, casa por código da loja/nome, guarda o último preço.</li>
 * </ul>
 *
 * <p>Para o idoso em casa, o fluxo pensado é: um familiar (ou o Muse com navegador)
 * abre o QR/consulta uma vez e cola o link; a chave garante anti-duplicidade —
 * importar a mesma nota duas vezes é recusado (409), sem duplicar estoque.</p>
 */
@Service
public class NotaFiscalRodapeService {

    static final String URL_CONSULTA_PUBLICA =
            "https://www.nfce.fazenda.sp.gov.br/NFCeConsultaPublica/Paginas/ConsultaPublica.aspx";
    private static final String USER_AGENT_NAVEGADOR =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/130.0 Safari/537.36";

    private static final Pattern PADRAO_ITEM_INICIO = Pattern.compile("<tr id=\"Item \\+");
    private static final Pattern PADRAO_NOME = Pattern.compile("class=\"txtTit\">(.*?)</span>", Pattern.DOTALL);
    private static final Pattern PADRAO_CODIGO = Pattern.compile("\\(Código:\\s*([0-9]+)");
    private static final Pattern PADRAO_QTDE = Pattern.compile("class=\"Rqtd\">.*?<strong>Qtde\\.?:</strong>\\s*([0-9.,]+)", Pattern.DOTALL);
    private static final Pattern PADRAO_UNIDADE = Pattern.compile("class=\"RUN\">.*?<strong>UN:\\s*</strong>\\s*([A-Za-z]+)", Pattern.DOTALL);
    private static final Pattern PADRAO_PRECO_UNIT = Pattern.compile("class=\"RvlUnit\">.*?<strong>Vl\\. Unit\\.?:</strong>\\s*([0-9.,]+)", Pattern.DOTALL);
    private static final Pattern PADRAO_TOTAL_ITEM = Pattern.compile("<span class=\"valor\">\\s*([0-9.,-]+)");
    private static final Pattern PADRAO_EMITENTE = Pattern.compile("class=\"txtTopo\">(.*?)</div>", Pattern.DOTALL);

    private final CasaService casaService;
    private final ItemDespensaRepository itemDespensaRepository;
    private final CompraImportadaRepository compraImportadaRepository;

    public NotaFiscalRodapeService(CasaService casaService,
                                   ItemDespensaRepository itemDespensaRepository,
                                   CompraImportadaRepository compraImportadaRepository) {
        this.casaService = casaService;
        this.itemDespensaRepository = itemDespensaRepository;
        this.compraImportadaRepository = compraImportadaRepository;
    }

    /** Item extraído da consulta resumida oficial. */
    record ItemNota(String nome, String codigo, BigDecimal quantidade, String unidade,
                    BigDecimal precoUnitario) {
    }

    /** Nota parseada da página oficial (sem a chave — ela vem do parâmetro `p` do link). */
    record NotaParseada(String emitente, List<ItemNota> itens,
                        BigDecimal valorTotal, BigDecimal desconto, BigDecimal valorPago) {
    }

    /**
     * Valida a chave impressa no rodapé (44 dígitos + módulo 11).
     * Não consulta a SEFAZ: só chave não passa do captcha oficial — ver {@code instrucao}.
     */
    @Transactional(readOnly = true)
    public ValidarChaveResponse validarChave(Long casaId, String chaveEntrada) {
        casaService.buscarOuFalhar(casaId);
        String chave = normalizarChave(chaveEntrada);
        if (!digitoConfere(chave)) {
            throw new NotaFiscalException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Chave invalida: esperados 44 digitos com digito verificador correto (conferir os numeros do rodape).");
        }
        return new ValidarChaveResponse(chave, true, URL_CONSULTA_PUBLICA,
                "Chave valida. Para importar os itens sem OCR: abra a consulta oficial, "
                        + "escaneie/copie o link completo do QR do rodape (ConsultaQRCode.aspx?p=...) "
                        + "e envie esse link para POST /api/casas/" + casaId + "/notas/importar-url.");
    }

    /**
     * Importa a nota a partir do link completo da consulta resumida (QR do rodapé).
     * Idempotente por chave: a mesma nota nunca entra duas vezes na despensa.
     */
    @Transactional
    public ImportarNotaResponse importarPorUrl(Long casaId, String urlConsulta) {
        var casa = casaService.buscarOuFalhar(casaId);
        String chave = extrairChaveDaUrl(urlConsulta);

        if (compraImportadaRepository.existsByCasaIdAndChave(casaId, chave)) {
            throw new NotaFiscalException(HttpStatus.CONFLICT,
                    "Esta nota (chave " + chave + ") ja foi importada para esta casa.");
        }

        NotaParseada nota = parseHtml(buscarHtml(urlConsulta));
        if (nota.itens().isEmpty()) {
            throw new NotaFiscalException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "A consulta oficial nao devolveu itens legiveis. Use o link completo gerado pelo QR do rodape.");
        }

        int criados = 0;
        int atualizados = 0;
        for (ItemNota item : nota.itens()) {
            var existente = buscarExistente(casaId, item);
            if (existente.isPresent()) {
                ItemDespensa estoque = existente.get();
                BigDecimal atual = estoque.getQuantidade() != null ? estoque.getQuantidade() : BigDecimal.ZERO;
                estoque.setQuantidade(atual.add(item.quantidade()));
                if (item.unidade() != null) {
                    estoque.setUnidade(normalizarUnidade(item.unidade()));
                }
                estoque.setUltimoPrecoUnitario(item.precoUnitario());
                if ((estoque.getCodigoExterno() == null || estoque.getCodigoExterno().isBlank()) && item.codigo() != null) {
                    estoque.setCodigoExterno(item.codigo());
                }
                if (estoque.getCategoria() == CategoriaItem.OUTROS) {
                    estoque.setCategoria(inferirCategoria(item.nome()));
                }
                itemDespensaRepository.save(estoque);
                atualizados++;
            } else {
                ItemDespensa novo = new ItemDespensa();
                novo.setNome(item.nome());
                novo.setQuantidade(item.quantidade());
                novo.setUnidade(normalizarUnidade(item.unidade()));
                novo.setCategoria(inferirCategoria(item.nome()));
                novo.setCodigoExterno(item.codigo());
                novo.setUltimoPrecoUnitario(item.precoUnitario());
                novo.setCasa(casa);
                itemDespensaRepository.save(novo);
                criados++;
            }
        }

        CompraImportada compra = new CompraImportada();
        compra.setChave(chave);
        compra.setEmitente(nota.emitente());
        compra.setTotalItens(nota.itens().size());
        compra.setValorTotal(nota.valorTotal());
        compra.setDesconto(nota.desconto());
        compra.setValorPago(nota.valorPago());
        compra.setCasa(casa);
        compraImportadaRepository.save(compra);

        return new ImportarNotaResponse(chave, nota.emitente(), nota.itens().size(),
                criados, atualizados, nota.valorTotal(), nota.desconto(), nota.valorPago());
    }

    /** Casa o item da nota com o estoque: primeiro pelo código da loja, depois pelo nome. */
    private java.util.Optional<ItemDespensa> buscarExistente(Long casaId, ItemNota item) {
        if (item.codigo() != null && !item.codigo().isBlank()) {
            var porCodigo = itemDespensaRepository.findByCasaIdAndCodigoExterno(casaId, item.codigo());
            if (porCodigo.isPresent()) {
                return porCodigo;
            }
        }
        return itemDespensaRepository.findByCasaIdAndNomeIgnoreCase(casaId, item.nome())
                .stream().findFirst();
    }

    /**
     * Busca a página oficial. O WAF da SEFAZ rejeita cliente sem cara de navegador
     * (foi o que aconteceu no teste manual sem User-Agent) — daí o header explícito.
     * Protegido para testes substituírem por HTML fixo, sem rede.
     */
    protected String buscarHtml(String urlConsulta) {
        var fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(5));
        fabrica.setReadTimeout(Duration.ofSeconds(15));
        RestClient cliente = RestClient.builder().requestFactory(fabrica).build();
        try {
            String corpo = cliente.get()
                    .uri(URI.create(urlConsulta))
                    .header(HttpHeaders.USER_AGENT, USER_AGENT_NAVEGADOR)
                    .header(HttpHeaders.ACCEPT_LANGUAGE, "pt-BR")
                    .retrieve()
                    .body(String.class);
            if (corpo == null || corpo.contains("Request Rejected")) {
                throw new NotaFiscalException(HttpStatus.BAD_GATEWAY,
                        "A SEFAZ rejeitou a consulta (WAF). Tente abrir o link do QR no navegador "
                                + "e envie o link completo novamente.");
            }
            return corpo;
        } catch (NotaFiscalException e) {
            throw e;
        } catch (RestClientException | IllegalArgumentException e) {
            throw new NotaFiscalException(HttpStatus.BAD_GATEWAY,
                    "Nao foi possivel buscar a consulta oficial da nota. Tente novamente em instantes.");
        }
    }

    /** Extrai e valida a chave do parâmetro `p=chave|2|1|1|hash` do link do QR. */
    static String extrairChaveDaUrl(String urlConsulta) {
        URI uri;
        try {
            uri = URI.create(urlConsulta == null ? "" : urlConsulta.trim());
        } catch (IllegalArgumentException e) {
            throw urlInvalida();
        }
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
        String caminho = uri.getPath() == null ? "" : uri.getPath();
        if (!host.endsWith("fazenda.sp.gov.br") || !caminho.contains("ConsultaQRCode")) {
            throw urlInvalida();
        }
        String query = uri.getRawQuery() == null ? "" : uri.getRawQuery();
        for (String par : query.split("&")) {
            if (par.startsWith("p=")) {
                String decodificado = URLDecoder.decode(par.substring(2), StandardCharsets.UTF_8);
                String chave = normalizarChave(decodificado.split("\\|")[0]);
                if (!digitoConfere(chave)) {
                    throw new NotaFiscalException(HttpStatus.UNPROCESSABLE_ENTITY,
                            "A chave embutida no link do QR nao confere (44 digitos/modulo 11).");
                }
                return chave;
            }
        }
        throw urlInvalida();
    }

    private static NotaFiscalException urlInvalida() {
        return new NotaFiscalException(HttpStatus.UNPROCESSABLE_ENTITY,
                "URL invalida: use o link completo da consulta resumida gerado pelo QR do rodape "
                        + "(.../ConsultaQRCode.aspx?p=...).");
    }

    /** Interpreta o HTML da consulta resumida oficial (estrutura por item, sem OCR). */
    static NotaParseada parseHtml(String html) {
        List<ItemNota> itens = new ArrayList<>();
        Matcher inicio = PADRAO_ITEM_INICIO.matcher(html);
        List<Integer> cortes = new ArrayList<>();
        while (inicio.find()) {
            cortes.add(inicio.start());
        }
        for (int i = 0; i < cortes.size(); i++) {
            int fim = i + 1 < cortes.size() ? cortes.get(i + 1) : html.length();
            String trecho = html.substring(cortes.get(i), fim);
            String nome = extrair(PADRAO_NOME, trecho);
            String quantidade = extrair(PADRAO_QTDE, trecho);
            if (nome == null || quantidade == null) {
                continue; // linha de desconto/rodapé de item: não é produto
            }
            itens.add(new ItemNota(limparEspacos(nome), extrair(PADRAO_CODIGO, trecho),
                    parseNumero(quantidade), limparEspacos(extrair(PADRAO_UNIDADE, trecho)),
                    parseNumero(extrair(PADRAO_PRECO_UNIT, trecho))));
        }

        String emitente = limparEspacos(extrair(PADRAO_EMITENTE, html));
        String texto = limparEspacos(html.replaceAll("<[^>]+>", " "));
        return new NotaParseada(emitente, itens,
                parseNumero(extrairValor(texto, "Valor total R\\$:?")),
                parseNumero(extrairValor(texto, "Descontos R\\$:")),
                parseNumero(extrairValor(texto, "Valor a pagar R\\$:")));
    }

    private static String extrair(Pattern padrao, String texto) {
        if (texto == null) {
            return null;
        }
        Matcher m = padrao.matcher(texto);
        return m.find() ? m.group(1) : null;
    }

    private static String extrairValor(String texto, String rotuloRegex) {
        Matcher m = Pattern.compile(rotuloRegex + "\\s*([0-9.,-]+)").matcher(texto);
        return m.find() ? m.group(1) : null;
    }

    /** "1.234,56" → 1234.56; "0,486" → 0.486; null/vazio → null. */
    static BigDecimal parseNumero(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpo = texto.trim().replaceAll("[^0-9,.-]", "");
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(limpo);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static String normalizarChave(String entrada) {
        return entrada == null ? "" : entrada.replaceAll("\\D", "");
    }

    /** Dígito verificador módulo 11 da chave NF-e/NFC-e (pesos 2..9 da direita para a esquerda). */
    static boolean digitoConfere(String chave) {
        if (chave == null || chave.length() != 44 || !chave.chars().allMatch(Character::isDigit)) {
            return false;
        }
        int soma = 0;
        int peso = 2;
        for (int i = 42; i >= 0; i--) {
            soma += Character.getNumericValue(chave.charAt(i)) * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int resto = soma % 11;
        int esperado = resto == 0 || resto == 1 ? 0 : 11 - resto;
        return esperado == Character.getNumericValue(chave.charAt(43));
    }

    private String normalizarUnidade(String unidade) {
        if (unidade == null || unidade.isBlank()) {
            return null;
        }
        String u = unidade.trim().toLowerCase();
        return u;
    }

    private static String limparEspacos(String texto) {
        if (texto == null) {
            return null;
        }
        String limpo = texto.replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return limpo.isEmpty() ? null : limpo;
    }

    /** Categoria aproximada pelo nome abreviado da nota (o humano pode corrigir depois). */
    static CategoriaItem inferirCategoria(String nome) {
        String n = semAcento(nome == null ? "" : nome.toLowerCase());
        if (contem(n, "deterg", "sabao", "desinfet", "alvej", "limpador")) return CategoriaItem.LIMPEZA;
        if (contem(n, "shampoo", "sabonete", "pasta dental", "hidratante")) return CategoriaItem.HIGIENE;
        if (contem(n, "cervej", "cerv.", "refrig", "coca", "guarana", "itubain", "suco", "vinho", "energetico")) return CategoriaItem.BEBIDAS;
        if (contem(n, "leite", "iogurte", "iog.", "queijo", "manteiga", "requeijao", "ninho", "actimel", "beb.lac", "beb lac")) return CategoriaItem.LATICINIOS;
        if (contem(n, "carne", "frango", "peixe", "presunto", "mortadela", "salame", "bacon", "linguica", "atum")) return CategoriaItem.ACOUGUE_E_PEIXARIA;
        if (contem(n, "banana", "manga", "melao", "maca", "fruta", "tomate", "cebola", "batata", "alface", "verdura")) return CategoriaItem.HORTIFRUTI;
        if (contem(n, "pao", "cafe", "bisco", "massa", "macarrao", "arroz", "feijao", "farinha", "acucar", "focaccia", "mel ", "cereal")) return CategoriaItem.MERCEARIA;
        return CategoriaItem.OUTROS;
    }

    private static boolean contem(String texto, String... trechos) {
        for (String trecho : trechos) {
            if (texto.contains(trecho)) {
                return true;
            }
        }
        return false;
    }

    private static String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
