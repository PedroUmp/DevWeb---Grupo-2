package com.carlosribeiro.apirestful.selenium;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
public class LoginTest {
    private WebDriver driver;
    @BeforeEach
    void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }
    @AfterEach
    void finish() {
        if (driver != null) {
            driver.quit();
        }
    }
    @Test
    void deveExibirErroAoTentarLoginComCredenciaisInvalidas() throws Exception {
        driver.get("http://localhost:5173/login");
        driver.findElement(By.cssSelector("input[placeholder='Informe seu email']"))
                .sendKeys("teste@teste.com");
        driver.findElement(By.cssSelector("input[placeholder='Informe sua senha']"))
                .sendKeys("123456");
        driver.findElement(By.xpath("//button[contains(text(),'Entrar')]"))
                .click();
        Thread.sleep(3000);
        System.out.println("======================================");
        System.out.println("URL ATUAL:");
        System.out.println(driver.getCurrentUrl());
        System.out.println("HTML DA PÁGINA:");
        System.out.println(driver.getPageSource());
        System.out.println("======================================");
    }
}