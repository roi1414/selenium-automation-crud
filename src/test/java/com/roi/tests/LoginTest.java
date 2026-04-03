package com.roi.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

import org.testng.annotations.Listeners;
import utils.TestListener;

@Listeners(TestListener.class)
public class LoginTest extends BaseTest {

    WebDriverWait wait;

    public void esperar() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void login() {
        esperar();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("admin");
        driver.findElement(By.name("password")).sendKeys("1234");
        driver.findElement(By.cssSelector("button")).click();

        // 🔥 esperar dashboard SIEMPRE
        wait.until(ExpectedConditions.presenceOfElementLocated(By.name("name")));
    }

    @Test
    public void loginExitoso() {
        login();

        Assert.assertTrue(driver.getPageSource().contains("Dashboard"));
    }

    @Test
    public void loginFallido() {
        esperar();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("admin");
        driver.findElement(By.name("password")).sendKeys("wrong");
        driver.findElement(By.cssSelector("button")).click();

        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h2")));

        Assert.assertTrue(driver.getPageSource().contains("Login incorrecto"));
    }

    @Test
    public void crearUsuarioExitoso() {
        login();

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("name"))
        );

        input.sendKeys("Juan");
        driver.findElement(By.cssSelector("button")).click();

        Assert.assertTrue(driver.getPageSource().contains("Juan"));
    }

    @Test
    public void crearUsuarioVacio() {
        login();

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("name"))
        );

        input.clear();
        input.sendKeys(" "); // forzar error

        driver.findElement(By.cssSelector("button")).click();

        // 🔥 esperar mensaje de error
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h2")));

        Assert.assertTrue(driver.getPageSource().contains("Campo vacío"));
    }

    @Test
    public void nombreMuyCorto() {
        login();

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("name"))
        );

        input.sendKeys("ab");
        driver.findElement(By.cssSelector("button")).click();

        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h2")));

        Assert.assertTrue(driver.getPageSource().contains("mínimo 3 caracteres"));
    }

    @Test
    public void editarUsuario() {
        login();

        WebElement input = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("name"))
        );

        input.sendKeys("Pedro");
        driver.findElement(By.cssSelector("button")).click();

        WebElement editBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("edit-0"))
        );
        editBtn.click();

        WebElement campo = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("name"))
        );

        campo.clear();
        campo.sendKeys("PedroEditado");

        driver.findElement(By.cssSelector("button")).click();

        Assert.assertTrue(driver.getPageSource().contains("PedroEditado"));
    }
}