package ie.setu.selenium

import ie.setu.helpers.ServerContainer
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.openqa.selenium.By
import org.openqa.selenium.WebDriver
import org.openqa.selenium.chrome.ChromeDriver
import org.openqa.selenium.chrome.ChromeOptions
import java.time.Duration

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LoginTestSelenium {

    private lateinit var driver: WebDriver
    private lateinit var origin: String

    @BeforeAll
    fun setup() {
        val app = ServerContainer.instance
        origin = "http://localhost:5173"
        val options = ChromeOptions()
        options.addArguments("--headless=new")
        options.addArguments("--no-sandbox")
        options.addArguments("--disable-dev-shm-usage")
        driver = ChromeDriver(options)
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5))
    }

    @AfterAll
    fun teardown() {
        driver.quit()
    }

    @Test
    fun `login form elements are present`() {
        driver.get("$origin/login")
        val email = driver.findElement(By.id("email"))
        val password = driver.findElement(By.id("password"))
        val remember = driver.findElement(By.id("rememberMe"))
        val button = driver.findElement(By.cssSelector("button[type='submit']"))
        assertTrue(email.isDisplayed)
        assertTrue(password.isDisplayed)
        assertTrue(remember.isDisplayed)
        assertTrue(button.isDisplayed)
    }
}