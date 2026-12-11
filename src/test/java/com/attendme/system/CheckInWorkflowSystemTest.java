package com.attendme.system;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("system")
class CheckInWorkflowSystemTest {

    private static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    private static final String STUDENT_NAME = "ريم الحربي";
    private static final int ENROLLED_IN_SECTION_1 = 7;

    private WebDriver instructor;
    private WebDriver student;

    private static WebDriver newBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1366,900", "--no-sandbox", "--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }

    private static WebDriverWait waitFor(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    private static void login(WebDriver driver, String email, String password, String expectedPage) {
        driver.get(BASE_URL + "/index.html");
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("loginBtn")).click();
        waitFor(driver).until(ExpectedConditions.urlContains(expectedPage));
    }

    @BeforeEach
    void startBrowsers() {
        instructor = newBrowser();
        student = newBrowser();
    }

    @AfterEach
    void stopBrowsers() {
        if (instructor != null) instructor.quit();
        if (student != null) student.quit();
    }

    @Test
    @DisplayName("ST-01 سير عمل الحضور الكامل: فتح جلسة، تسجيل حضور، منع التكرار، إغلاق، وعرض السجل")
    void fullAttendanceWorkflow() {
        login(instructor, "sarah@attendme.local", "Teach@1234", "/instructor/sections.html");
        waitFor(instructor).until(ExpectedConditions.elementToBeClickable(By.id("open-1"))).click();
        waitFor(instructor).until(ExpectedConditions.urlContains("/instructor/session.html"));
        WebElement codeEl = instructor.findElement(By.id("sessionCode"));
        waitFor(instructor).until(d -> codeEl.getText().matches("\\d{6}"));
        String code = codeEl.getText();
        String sessionId = instructor.getCurrentUrl().replaceAll(".*id=(\\d+).*", "$1");

        login(student, "student1@attendme.local", "Stud@1234", "/student/checkin.html");
        WebElement codeInput = waitFor(student).until(ExpectedConditions.visibilityOfElementLocated(By.id("code-" + sessionId)));
        codeInput.sendKeys(code);
        student.findElement(By.id("btn-" + sessionId)).click();
        By result = By.id("res-" + sessionId);
        waitFor(student).until(ExpectedConditions.textToBePresentInElementLocated(result, "حاضر"));

        student.findElement(By.id("btn-" + sessionId)).click();
        waitFor(student).until(ExpectedConditions.textToBePresentInElementLocated(result, "مسبقاً"));

        instructor.findElement(By.id("closeBtn")).click();
        waitFor(instructor).until(ExpectedConditions.textToBePresentInElementLocated(By.id("sessionStatus"), "مغلقة"));
        WebElement row = instructor.findElement(By.cssSelector("tr[data-student='" + STUDENT_NAME + "']"));
        assertTrue(row.getText().contains("حاضر"), "يجب أن تكون حالة الطالب حاضر");
        List<WebElement> absent = instructor.findElements(By.cssSelector("#attBody .badge.absent"));
        assertEquals(ENROLLED_IN_SECTION_1 - 1, absent.size());

        student.get(BASE_URL + "/student/attendance.html");
        waitFor(student).until(ExpectedConditions.textToBePresentInElementLocated(By.id("courses"), "CS3809"));
    }
}
