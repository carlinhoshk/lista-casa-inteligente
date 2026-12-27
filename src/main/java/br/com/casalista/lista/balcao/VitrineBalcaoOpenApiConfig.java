package br.com.casalista.lista.balcao;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Vitrine do <b>Balcão da Casa</b>: publica o OpenAPI da REST em {@code /v3/api-docs}
 * (Swagger UI em {@code /swagger-ui}).
 *
 * <p>É esta especificação que cada morador aponta na criação do seu <i>custom connector</i>
 * privado no Muse — todos os Muses da família nascem iguais, sem copiar endpoints na mão.
 * O Sino do Portal (MCP, pacote `mcp/`) não aparece aqui: são canais diferentes.</p>
 */
@Configuration
public class VitrineBalcaoOpenApiConfig {

    @Bean
    public OpenAPI balcaoOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Balcão da Casa — REST da Lista Inteligente")
                        .description("""
                                API REST da lista de compras compartilhada da casa.
                                Envie a chave da casa no header X-API-Key (ou Authorization: Bearer).
                                GET /api/saude é público; todo o resto de /api/** exige a chave.
                                Para o portal oficial de connectors, use o canal MCP (Sino do Portal).
                                """)
                        .version("0.1.0"))
                .components(new Components().addSecuritySchemes("CasaApiKey",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-API-Key")
                                .description("Chave compartilhada da casa (variável CASA_API_KEY do servidor)")))
                .addSecurityItem(new SecurityRequirement().addList("CasaApiKey"));
    }
}
