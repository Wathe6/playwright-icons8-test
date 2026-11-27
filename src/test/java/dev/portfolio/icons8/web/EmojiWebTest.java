package dev.portfolio.icons8.web;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import dev.portfolio.icons8.pages.DownloadDialog;
import dev.portfolio.icons8.pages.EmojiCatalogPage;
import dev.portfolio.icons8.support.AllureSupport;
import dev.portfolio.icons8.support.WebTestBase;
import io.qameta.allure.*;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@Tag("web")
@Epic("Icons8")
@Feature("Каталог Emoji в Chromium")
@DisplayName("Веб Icons8 — 10 сценариев")
class EmojiWebTest extends WebTestBase {
    private EmojiCatalogPage catalog;

    @BeforeEach
    void openCatalog() { catalog = new EmojiCatalogPage(page).open(); }

    @Test @AllureId("WEB-01") @DisplayName("WEB-01 — Каталог Emoji показывает загруженные иконки")
    void loadsCatalog() {
        Allure.step("Проверить выбранный стиль и загрузку изображения", () -> {
            assertThat(catalog.heading()).hasText("Иконки Emoji");
            assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Emoji").setExact(true))).isVisible();
            Locator image = catalog.cards().first().locator("img");
            assertThat(image).isVisible();
            page.waitForFunction("() => { const image = document.querySelector('[data-test=grid-icon] img'); return image && image.complete && image.naturalWidth > 0; }");
            assertTrue(catalog.cards().count() > 1, "Catalog must contain multiple icons");
        });
    }

    @Test @AllureId("WEB-02") @DisplayName("WEB-02 — Из групп можно перейти в Animals & Nature")
    void navigatesToEmojiGroup() {
        Allure.step("Выбрать группу Animals & Nature", () -> {
            catalog.groupsTab().click();
            assertThat(catalog.groupsTab()).hasAttribute("aria-selected", "true");
            page.locator("a[href$='/animals-nature']").click();
            assertThat(page).hasURL(Pattern.compile(".*/animals-nature$"));
            assertThat(catalog.cards().first()).isVisible();
            assertThat(catalog.heading()).hasText(Pattern.compile("Иконки Animals & nature emoji", Pattern.CASE_INSENSITIVE));
        });
    }

    @Test @AllureId("WEB-03") @DisplayName("WEB-03 — Компактный и подробный виды сохраняют каталог")
    void switchesGridView() {
        Allure.step("Переключить вид и сохранить выбранные иконки", () -> {
            String catHref = catalog.catCard().getAttribute("href");
            catalog.compactTab().click();
            assertThat(catalog.compactTab()).hasAttribute("aria-selected", "true");
            assertThat(catalog.detailedTab()).hasAttribute("aria-selected", "false");
            assertThat(page.locator("body")).hasAttribute("data-grid-mode", "compact");
            assertThat(catalog.catCard()).hasAttribute("href", catHref);
            catalog.detailedTab().click();
            assertThat(catalog.detailedTab()).hasAttribute("aria-selected", "true");
            assertThat(page.locator("body")).hasAttribute("data-grid-mode", "detailed");
            assertThat(catalog.catCard()).isVisible();
        });
    }

    @Test @AllureId("WEB-04") @DisplayName("WEB-04 — Поиск кошки сохраняет стиль Emoji")
    void searchesByRussianTerm() {
        catalog.search("кошка");
        Allure.step("Проверить выдачу и поисковый маршрут", () -> {
            assertThat(catalog.heading()).hasText("Иконки Кошка");
            assertThat(catalog.catCard()).isVisible();
            assertThat(catalog.searchInput()).hasValue("кошка");
            assertTrue(URLDecoder.decode(page.url(), StandardCharsets.UTF_8).endsWith("/кошка--style-emoji"));
            assertThat(catalog.catCard().locator("img")).hasAttribute("alt", Pattern.compile(".*emoji.*"));
        });
    }

    @Test @AllureId("WEB-05") @DisplayName("WEB-05 — Несуществующий запрос показывает сообщение пустой выдачи")
    void showsNoResultsMessage() {
        String query = "zzzxqvnonexistenticon7349";
        catalog.search(query);
        Allure.step("Проверить явное сообщение об отсутствии результатов", () -> {
            assertThat(catalog.noResultsHeading()).isVisible();
            assertThat(catalog.searchInput()).hasValue(query);
            assertTrue(page.url().contains(query));
            // Recommended icons below the message are allowed; total grid count need not be zero.
        });
    }

    @Test @AllureId("WEB-06") @DisplayName("WEB-06 — Новый запрос заменяет предыдущую поисковую выдачу")
    void replacesSearchQuery() {
        catalog.search("кошка");
        assertThat(catalog.heading()).hasText("Иконки Кошка");
        catalog.search("собака");
        Allure.step("Проверить выдачу по второму запросу", () -> {
            assertThat(catalog.heading()).hasText("Иконки Собака");
            assertThat(catalog.searchInput()).hasValue("собака");
            assertThat(page.locator("[data-test='grid-icon'][data-icon='120353']").first()).isVisible();
            assertTrue(URLDecoder.decode(page.url(), StandardCharsets.UTF_8).endsWith("/собака--style-emoji"));
        });
    }

    @Test @AllureId("WEB-07") @DisplayName("WEB-07 — Карточка открывает просмотр выбранной иконки")
    void opensIconPreview() {
        catalog.openCat();
        Allure.step("Проверить данные выбранной иконки", () -> {
            assertThat(catalog.previewImage()).hasAttribute("srcset", Pattern.compile(".*id=120341.*"));
            assertThat(catalog.downloadButton()).isEnabled();
            assertThat(page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(Pattern.compile("Цвет фона")))).isVisible();
        });
    }

    @Test @AllureId("WEB-08") @DisplayName("WEB-08 — Закрытие просмотра возвращает доступ к каталогу")
    void closesIconPreview() {
        catalog.openCat();
        catalog.closePreview();
        Allure.step("Проверить каталог после закрытия панели", () -> {
            assertThat(catalog.previewImage()).not().isVisible();
            assertThat(catalog.catCard()).isVisible();
            assertThat(catalog.heading()).hasText("Иконки Emoji");
            assertThat(catalog.searchInput()).isEditable();
        });
    }

    @Test @AllureId("WEB-09") @DisplayName("WEB-09 — Выбор размера 96×96 обновляет PNG-превью")
    void selectsFreePngSize() {
        catalog.openCat();
        DownloadDialog dialog = catalog.openDownload();
        dialog.select96();
        Allure.step("Проверить размер и источник превью", () -> {
            assertThat(dialog.size96()).isChecked();
            assertThat(dialog.preview96()).isVisible();
            assertThat(dialog.preview96()).hasAttribute("srcset", Pattern.compile(".*size=96&id=120341&format=png.*"));
        });
    }

    @Test @AllureId("WEB-10") @DisplayName("WEB-10 — Полученная через интерфейс CDN-ссылка отдаёт корректный PNG")
    void obtainsWorkingCdnLink() {
        catalog.openCat();
        DownloadDialog dialog = catalog.openDownload();
        dialog.showCdnLink();
        Allure.step("Проверить CDN-ссылку и фактически полученное изображение", () -> {
            assertThat(dialog.snippet()).hasText(Pattern.compile("https://img\\.icons8\\.(ru|com)/emoji/48/cat-emoji\\.png"));
            String url = dialog.snippet().innerText().trim();
            URI uri = URI.create(url);
            assertEquals("https", uri.getScheme());
            assertTrue(uri.getHost().equals("img.icons8.ru") || uri.getHost().equals("img.icons8.com"));
            Allure.addAttachment("CDN URL из интерфейса", "text/plain", url);
            APIResponse response = context.request().get(url);
            try {
                assertEquals(200, response.status());
                assertTrue(response.headers().getOrDefault("content-type", "").contains("image/png"));
                byte[] bytes = response.body();
                AllureSupport.attach("Полученная иконка", "image/png", bytes, ".png");
                var image = ImageIO.read(new ByteArrayInputStream(bytes));
                assertNotNull(image, "Response must decode as an image");
                assertEquals(48, image.getWidth());
                assertEquals(48, image.getHeight());
            } finally {
                response.dispose();
            }
        });
    }
}
