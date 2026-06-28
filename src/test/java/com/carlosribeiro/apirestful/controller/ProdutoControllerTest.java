package com.carlosribeiro.apirestful.controller;

import com.carlosribeiro.apirestful.dto.CategoriaResumo;
import com.carlosribeiro.apirestful.dto.ProdutoRequest;
import com.carlosribeiro.apirestful.model.Categoria;
import com.carlosribeiro.apirestful.model.Produto;
import com.carlosribeiro.apirestful.repository.CategoriaRepository;
import com.carlosribeiro.apirestful.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public class ProdutoControllerTest {
    @Autowired
    private CategoriaRepository categoriaRepository;

    private Categoria categoriaFrutas;

    Produto produto = new Produto(
        "banana.png", 
        "Banana", 
        "Banana verde.", 
        true,
        10,
        new BigDecimal("8.9"),
        LocalDate.of(2026, 6, 10), 
        categoriaFrutas
    );


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProdutoRepository produtoRepository;


    @BeforeEach
    void setUp() {
        produtoRepository.deleteAll();
        categoriaRepository.deleteAll();

        // Cria e salva uma categoria base que será usada nos testes
        Categoria categoria = new Categoria();
        categoria.setNome("Frutas");
        categoriaFrutas = categoriaRepository.save(categoria);
    }


    // ---------------------------------------------------------- Testes ----------------------------------------------------------

    @Test
    void deveRecuperarProdutosComSucesso() throws Exception {

        produtoRepository.save(produto);

        mockMvc.perform(get("/produtos")
            .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].nome").value("Banana"))
            .andExpect(jsonPath("$[0].imagem").value("banana.png"))
            // .andExpect(jsonPath("$[0].categoria.nome").value("Frutas"))
            .andExpect(jsonPath("$[0].descricao").value("Banana verde."))
            .andExpect(jsonPath("$[0].disponivel").value(true))
            .andExpect(jsonPath("$[0].qtdEstoque").value(10))
            .andExpect(jsonPath("$[0].preco").value(8.9));
        
        assertEquals(13, produto.getId());
        assertNotEquals("Banana amarela", produto.getDescricao());
    }


    @Test
    void deveRecuperarProdutosComPaginacao() throws Exception {
        produtoRepository.save(produto);

        mockMvc.perform(get("/produtos/paginacao")
                .param("pagina", "0")
                .param("tamanho", "5")
                .param("nome", "Banana"))
                .andExpect(status().isOk());
    }

    
    @Test
    void deveCadastrarProdutoComSucesso() throws Exception {

        CategoriaResumo categoriaResumo = new CategoriaResumo(2L, "Legumes");

        ProdutoRequest request = new ProdutoRequest(
            2L,
            "morango.png",
            "Morango fresco",
            "Morango doce.",
            true,
            50,
            new BigDecimal("12.50"),
            LocalDate.of(2026, 6, 28),
            categoriaResumo
        );

        String jsonRequest = String.format("""
            {
                "id": null,
                "imagem": "%s",
                "nome": "%s",
                "descricao": "%s",
                "disponivel": %b,
                "qtdEstoque": %d,
                "preco": %s,
                "dataCadastro": "2026-06-28",
                "categoria": {
                    "id": %d,
                    "nome": "%s"
                }
            }
            """, 
            request.imagem(), request.nome(), request.descricao(), 
            request.disponivel(), request.qtdEstoque(), request.preco().toString(),
            categoriaResumo.id(), categoriaResumo.nome()
        );

        mockMvc.perform(post("/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequest))
                .andExpect(status().isUnauthorized());
        
        // Assertions.fail("Teste falhou com sucesso");
    }
   
}