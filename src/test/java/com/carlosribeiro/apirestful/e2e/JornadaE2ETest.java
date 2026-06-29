package com.carlosribeiro.apirestful.e2e;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.*;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Testes E2E - Hortifruti (Front + API + Banco REAIS, com Playwright)")
class JornadaE2ETest extends BaseE2ETest {

    private static final String ADMIN_EMAIL = "admin@mail.com";
    private static final String ADMIN_SENHA = "desweb";

    // -------- Cenário 1: LEITURA ponta-a-ponta (sem login) --------
    @Test @Order(1)
    @DisplayName("1) A lista exibe os produtos que vem do banco de dados")
    void deveListarProdutosVindosDoBanco() {
        System.out.println("\n=== [E2E 1] Lendo produtos do banco pela tela ===");

        page.navigate(URL_FRONT + "/produtos-sem-paginacao");

        // Playwright AUTO-ESPERA o elemento aparecer (nada de sleep)
        assertThat(linkProduto("Banana")).isVisible();
        assertThat(linkProduto("Cenoura")).isVisible();

        print("01-lista-do-banco");
        System.out.println("OK -> Front buscou na API, que leu o MySQL, e os produtos apareceram.");
    }

    // -------- Cenário 2: AUTENTICACAO ponta-a-ponta (caminho feliz) --------
    @Test @Order(2)
    @DisplayName("2) Login com credenciais validas autentica o usuario (JWT real)")
    void deveLogarComCredenciaisValidas() {
        System.out.println("\n=== [E2E 2] Login valido (admin) ===");

        logarComo(ADMIN_EMAIL, ADMIN_SENHA);

        // Login OK -> a API devolve o token JWT e o menu passa a exibir "Sair"
        assertThat(page.getByTestId("nav-auth")).hasText("Sair");

        print("02-login-ok");
        System.out.println("OK -> Spring Security validou no banco, devolveu o token e a tela reagiu.");
    }

    // -------- Cenário 3: AUTENTICACAO ponta-a-ponta (caminho triste) --------
    @Test @Order(3)
    @DisplayName("3) Login com senha errada mostra erro (401 real da API)")
    void deveRecusarLoginInvalido() {
        System.out.println("\n=== [E2E 3] Login invalido ===");

        logarComo(ADMIN_EMAIL, "senha-errada");

        assertThat(page.getByTestId("login-erro")).isVisible();
        assertThat(page.getByTestId("login-erro")).containsText("inv"); // "inválido(s)"

        print("03-login-invalido");
        System.out.println("OK -> A API devolveu 401 e o front mostrou a mensagem de erro.");
    }

    // -------- Cenário 4 (DESTAQUE): ESCRITA autenticada ponta-a-ponta --------
    @Test @Order(4)
    @DisplayName("4) Admin remove um produto e ele some da lista (DELETE + role ADMIN + banco)")
    void deveRemoverProdutoComoAdmin() {
        System.out.println("\n=== [E2E 4] Admin remove o produto 'Abacate' ===");

        // 1. Loga (a API gera o token JWT; o front guarda em memoria)
        logarComo(ADMIN_EMAIL, ADMIN_SENHA);
        assertThat(page.getByTestId("nav-auth")).hasText("Sair");

        // 2. Navega SEMPRE clicando nos links do app (NAO recarrega a pagina),
        //    senao o token (que fica em memoria) se perde e o DELETE volta 401.
        abrirListaDeProdutos();
        linkProduto("Abacate").click();

        // 3. Na pagina do produto, clica em Remover
        page.getByTestId("produto-remover").click();

        // 4. O front confirma a remocao (fluxo de sucesso da API)
        assertThat(page.getByTestId("produto-mensagem")).containsText("removido");
        print("04a-removido");
        System.out.println("OK -> DELETE autorizado (role ADMIN) chegou na API e apagou no MySQL.");

        // 5. Volta para a lista (in-app) e confirma que 'Abacate' sumiu
        abrirListaDeProdutos();
        assertThat(linkProduto("Abacate")).hasCount(0);
        print("04b-lista-sem-abacate");
        System.out.println("OK -> A lista recarregou do banco e o 'Abacate' realmente sumiu.");
    }

    // ===================== auxiliares (deixam o teste legivel) =====================

    private void logarComo(String email, String senha) {
        page.navigate(URL_FRONT + "/login"); // recarrega -> garante comecar deslogado
        page.getByTestId("login-email").fill(email);
        page.getByTestId("login-senha").fill(senha);
        page.getByTestId("login-entrar").click();
    }

    private void abrirListaDeProdutos() {
        // clique no menu = navegacao interna (SPA), sem reload -> preserva o token
        page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName("Produtos sem Paginação")).click();
        page.waitForURL("**/produtos-sem-paginacao");
    }

    private com.microsoft.playwright.Locator linkProduto(String nome) {
        return page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName(nome).setExact(true));
    }

    private void print(String nome) {
        page.screenshot(new Page.ScreenshotOptions()
                .setPath(Paths.get("target/e2e-prints/" + nome + ".png")).setFullPage(true));
    }
}
