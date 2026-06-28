package com.carlosribeiro.apirestful.service;

import com.carlosribeiro.apirestful.dto.CategoriaResumo;
import com.carlosribeiro.apirestful.dto.ProdutoRequest;
import com.carlosribeiro.apirestful.dto.ProdutoResponse;
import com.carlosribeiro.apirestful.exception.EntidadeNaoEncontradaException;
import com.carlosribeiro.apirestful.mapper.ProdutoMapper;
import com.carlosribeiro.apirestful.model.Categoria;
import com.carlosribeiro.apirestful.model.Produto;
import com.carlosribeiro.apirestful.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes Unitários - ProdutoService")
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private ProdutoMapper produtoMapper;

    @InjectMocks
    private ProdutoService produtoService;

    private Produto produto;
    private ProdutoResponse produtoResponse;
    private ProdutoRequest produtoRequest;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();

        produto = new Produto(
            "abacate.png",
            "Abacate",
            "Abacate fresco",
            true,
            50,
            new BigDecimal("5.99"),
            LocalDate.of(2025, 1, 10),
            categoria
        );

        CategoriaResumo categoriaResumo = new CategoriaResumo(1L, "Frutas");

        produtoResponse = new ProdutoResponse(
            1L,
            "abacate.png",
            "Abacate",
            "Abacate fresco",
            true,
            50,
            new BigDecimal("5.99"),
            LocalDate.of(2025, 1, 10),
            categoriaResumo
        );

        produtoRequest = new ProdutoRequest(
            null,
            "abacate.png",
            "Abacate",
            "Abacate fresco",
            true,
            50,
            new BigDecimal("5.99"),
            LocalDate.of(2025, 1, 10),
            categoriaResumo
        );
    }

    @Test
    @DisplayName("Deve retornar lista de produtos com sucesso")
    void deveRetornarListaDeProdutos() {
        when(produtoRepository.recuperarProduos()).thenReturn(List.of(produto));
        when(produtoMapper.toProdutosResponse(List.of(produto))).thenReturn(List.of(produtoResponse));

        List<ProdutoResponse> resultado = produtoService.recuperarProdutos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Abacate", resultado.get(0).nome());

        verify(produtoRepository, times(1)).recuperarProduos();
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não há produtos")
    void deveRetornarListaVaziaQuandoNaoHaProdutos() {
        when(produtoRepository.recuperarProduos()).thenReturn(List.of());
        when(produtoMapper.toProdutosResponse(List.of())).thenReturn(List.of());

        List<ProdutoResponse> resultado = produtoService.recuperarProdutos();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }


    @Test
    @DisplayName("Deve retornar produto quando id existe")
    void deveRetornarProdutoQuandoIdExiste() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoMapper.toProdutoResponse(produto)).thenReturn(produtoResponse);

        ProdutoResponse resultado = produtoService.recuperarProdutoPorId(1L);

        assertNotNull(resultado);
        assertEquals("Abacate", resultado.nome());
        assertEquals(new BigDecimal("5.99"), resultado.preco());
    }

    @Test
    @DisplayName("Deve lançar exceção quando produto não encontrado")
    void deveLancarExcecaoQuandoProdutoNaoEncontrado() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        EntidadeNaoEncontradaException excecao = assertThrows(
            EntidadeNaoEncontradaException.class,
            () -> produtoService.recuperarProdutoPorId(99L)
        );

        assertTrue(excecao.getMessage().contains("99"));
        verify(produtoRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Deve cadastrar produto com sucesso")
    void deveCadastrarProdutoComSucesso() {
        when(produtoMapper.toProduto(produtoRequest)).thenReturn(produto);
        when(produtoRepository.save(produto)).thenReturn(produto);
        when(produtoMapper.toProdutoResponse(produto)).thenReturn(produtoResponse);

        ProdutoResponse resultado = produtoService.cadastrarProduto(produtoRequest);

        assertNotNull(resultado);
        assertEquals("Abacate", resultado.nome());

        // Verifica que o save foi chamado
        verify(produtoRepository, times(1)).save(any(Produto.class));
    }


    @Test
    @DisplayName("Deve remover produto quando id existe")
    void deveRemoverProdutoQuandoIdExiste() {
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(produtoMapper.toProdutoResponse(produto)).thenReturn(produtoResponse);
        doNothing().when(produtoRepository).deleteById(1L);

        assertDoesNotThrow(() -> produtoService.removerProdutoPorId(1L));

        verify(produtoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar remover produto inexistente")
    void deveLancarExcecaoAoRemoverProdutoInexistente() {
        when(produtoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
            EntidadeNaoEncontradaException.class,
            () -> produtoService.removerProdutoPorId(99L)
        );

        verify(produtoRepository, never()).deleteById(anyLong());
    }
}
