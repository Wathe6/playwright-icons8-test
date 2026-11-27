package dev.portfolio.icons8.support;

import com.microsoft.playwright.*;
import dev.portfolio.icons8.config.TestConfig;
import io.qameta.allure.Allure;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.setDefaultAssertionTimeout;

public abstract class WebTestBase {
    private Playwright playwright;
    private Browser browser;
    protected BrowserContext context;
    protected Page page;
    private final List<String> messages = new ArrayList<>();

    @BeforeEach
    void openBrowser() throws Exception {
        AllureSupport.writeEnvironment();
        playwright = Playwright.create();
        playwright.selectors().setTestIdAttribute("data-test");
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(TestConfig.headless());
        if (!TestConfig.browserChannel().isBlank()) options.setChannel(TestConfig.browserChannel());
        browser = playwright.chromium().launch(options);
        context = browser.newContext(new Browser.NewContextOptions()
                .setLocale("ru-RU").setTimezoneId("Europe/Moscow")
                .setViewportSize(1440, 1000).setAcceptDownloads(true));
        context.setDefaultTimeout(TestConfig.timeout());
        context.setDefaultNavigationTimeout(TestConfig.navigationTimeout());
        setDefaultAssertionTimeout(TestConfig.timeout());
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
        page = context.newPage();
        page.onConsoleMessage(message -> {
            if (messages.size() < 100) messages.add(message.type() + ": " + message.text());
        });
        page.onPageError(error -> {
            if (messages.size() < 100) messages.add("pageerror: " + error);
        });
    }

    @AfterEach
    void saveEvidenceAndClose(TestInfo info) throws Exception {
        String id = info.getDisplayName().split(" — ")[0];
        Path directory = Path.of("build", "artifacts", id);
        try {
            Files.createDirectories(directory);
            if (page != null && !page.isClosed()) {
                try {
                    byte[] screenshot = page.screenshot(new Page.ScreenshotOptions().setPath(directory.resolve("screenshot.png")));
                    AllureSupport.attach("Состояние браузера", "image/png", screenshot, ".png");
                    String html = page.content();
                    Files.writeString(directory.resolve("page.html"), html, StandardCharsets.UTF_8);
                    Allure.addAttachment("DOM страницы", "text/html", html, ".html");
                    Allure.addAttachment("URL", "text/plain", page.url());
                    Allure.addAttachment("Консоль браузера", "text/plain", String.join("\n", messages));
                } catch (PlaywrightException evidenceError) {
                    Allure.addAttachment("Ошибка сбора артефактов", evidenceError.toString());
                }
            }
            if (context != null) {
                Path trace = directory.resolve("trace.zip");
                context.tracing().stop(new Tracing.StopOptions().setPath(trace));
                try (var stream = Files.newInputStream(trace)) {
                    Allure.addAttachment("Playwright trace", "application/zip", stream, ".zip");
                }
            }
        } finally {
            try { if (context != null) context.close(); }
            finally {
                try { if (browser != null) browser.close(); }
                finally { if (playwright != null) playwright.close(); }
            }
        }
    }
}
