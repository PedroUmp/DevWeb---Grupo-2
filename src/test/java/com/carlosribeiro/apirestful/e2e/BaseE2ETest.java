package com.carlosribeiro.apirestful.e2e;

import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.junit.jupiter.api.*;

import java.nio.file.Paths;

/** Sobe o Playwright/navegador uma vez; cada teste roda em um contexto isolado
 *  (estado limpo) com gravação de vídeo e trace. */
public abstract class BaseE2ETest {

    static Playwright playwright;
    static Browser browser;
    BrowserContext context;
    Page page;

    // É pela URL do FRONTEND que o "usuário" entra. O front é quem chama a API.
    protected static final String URL_FRONT = "http://localhost:5173";

    @BeforeAll
    static void abrirNavegador() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(false)   // janela visível para a apresentação
                .setSlowMo(400));     // desacelera p/ dar para ver/gravar
        // asserts esperam até 15s antes de falhar
        PlaywrightAssertions.setDefaultAssertionTimeout(15000);
    }

    @AfterAll
    static void fecharNavegador() {
        if (playwright != null) playwright.close();
    }

    @BeforeEach
    void novoContexto() {
        context = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1366, 768)
                .setRecordVideoDir(Paths.get("target/e2e-videos")));  // grava vídeo
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true).setSnapshots(true).setSources(true));
        page = context.newPage();
        page.setDefaultTimeout(15000);
    }

    @AfterEach
    void fecharContexto(TestInfo info) {
        String nome = info.getTestMethod().map(java.lang.reflect.Method::getName).orElse("teste");

        // Print do ESTADO FINAL da tela. Roda sempre (o @AfterEach executa mesmo
        // quando o teste FALHA), entao serve de evidencia do "vermelho" -- ex.: no
        // caso do Tomate, mostra a lista sem o Tomate no instante em que o assert desistiu.
        try {
            page.screenshot(new Page.ScreenshotOptions()
                    .setPath(Paths.get("target/e2e-prints/99-estado-final-" + nome + ".png"))
                    .setFullPage(true));
        } catch (Exception ignorado) {
            // pagina ja pode ter sido fechada; ignorar
        }

        context.tracing().stop(new Tracing.StopOptions()
                .setPath(Paths.get("target/e2e-traces/" + nome + ".zip")));
        context.close();  // finaliza o arquivo de vídeo
    }
}
