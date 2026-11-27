package dev.portfolio.icons8.pages;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitUntilState;
import dev.portfolio.icons8.config.TestConfig;
import io.qameta.allure.Allure;
import java.util.regex.Pattern;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public final class EmojiCatalogPage {
    public static final String PATH = "/icons/set/%D1%8D%D0%BC%D0%BE%D0%B4%D0%B7%D0%B8--style-emoji";
    private final Page page;

    public EmojiCatalogPage(Page page) { this.page = page; }

    public EmojiCatalogPage open() {
        Allure.step("Открыть каталог Emoji и дождаться готовности приложения", () -> {
            Response response = page.navigate(TestConfig.baseUrl() + PATH,
                    new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
            assertNotNull(response);
            assertTrue(response.ok(), "Catalog must load successfully");
            // This element appears after hydration; SSR-only controls can ignore early clicks.
            assertThat(page.getByTestId("i8-header-login")).isVisible();
            assertThat(page.locator(".grid-icons[data-hydrated]").first()).isVisible();
            assertThat(heading()).hasText("Иконки Emoji");
            assertThat(cards().first()).isVisible();
        });
        return this;
    }

    public Locator heading() { return page.locator("h1"); }
    public Locator noResultsHeading() { return page.getByRole(AriaRole.HEADING,
            new Page.GetByRoleOptions().setName(Pattern.compile("Иконки .* не найдены"))); }
    public Locator cards() { return page.getByTestId("grid-icon"); }
    public Locator searchInput() { return page.getByTestId("search-input"); }
    public Locator catCard() { return page.locator("[data-test='grid-icon'][data-icon='120341']").first(); }
    public Locator groupsTab() { return page.getByTestId("emoji-view-groups"); }
    public Locator iconsTab() { return page.getByTestId("emoji-view-icons"); }
    public Locator compactTab() { return page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("compact").setExact(true)); }
    public Locator detailedTab() { return page.getByRole(AriaRole.TAB, new Page.GetByRoleOptions().setName("detailed").setExact(true)); }
    public Locator previewImage() { return page.locator(".app-preview__image-origin[alt='Кошка icon']"); }
    public Locator downloadButton() { return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(Pattern.compile("Скачать\\.\\.\\."))); }

    public void search(String term) {
        Allure.step("Найти иконки: " + term, () -> {
            searchInput().fill(term);
            searchInput().press("Enter");
        });
    }

    public void openCat() {
        Allure.step("Открыть иконку «Кошка» из каталога", () -> {
            catCard().click();
            assertThat(previewImage()).isVisible();
            assertThat(downloadButton()).isVisible();
        });
    }

    public void closePreview() {
        Allure.step("Закрыть панель просмотра иконки", () -> page.locator(".app-accordion2__close-btn-wrapper").click());
    }

    public DownloadDialog openDownload() {
        Allure.step("Открыть настройки получения иконки", () -> downloadButton().click());
        DownloadDialog dialog = new DownloadDialog(page);
        assertThat(dialog.root()).isVisible();
        return dialog;
    }
}
