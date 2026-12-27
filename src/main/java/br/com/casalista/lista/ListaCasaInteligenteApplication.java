package br.com.casalista.lista;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação.
 *
 * <p>Projeto de estudo: "Lista de Compras Inteligente da Casa". A ideia é simular,
 * em Spring, o comportamento de dois assistentes pessoais (Muse de cada morador)
 * negociando uma lista de compras comum sem expor dados privados um ao outro.</p>
 *
 * <p>Na VM Oracle Free Tier (2 GB), rode o jar gerado com heap limitado, por exemplo:</p>
 * <pre>java -XX:+UseSerialGC -Xmx512m -jar lista-casa-inteligente.jar</pre>
 */
@SpringBootApplication
public class ListaCasaInteligenteApplication {

    public static void main(String[] args) {
        SpringApplication.run(ListaCasaInteligenteApplication.class, args);
    }
}
