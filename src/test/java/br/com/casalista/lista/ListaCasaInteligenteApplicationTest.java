package br.com.casalista.lista;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste de fumaça: garante que o contexto Spring sobe sem nenhuma chave de IA configurada.
 * É esse comportamento que queremos na VM Oracle econômica (perfil padrão, sem Spring AI carregado).
 */
@SpringBootTest
class ListaCasaInteligenteApplicationTest {

    @Test
    void contextoSobeSemChaveDeIa() {
        // Se o contexto subir, o teste passa. A ausência de exceção aqui é a asserção.
    }
}
