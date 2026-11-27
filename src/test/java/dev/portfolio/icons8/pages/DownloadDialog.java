package dev.portfolio.icons8.pages;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import io.qameta.allure.Allure;

public final class DownloadDialog {
    private final Page page;
    public DownloadDialog(Page page) { this.page = page; }
    public Locator root() { return page.getByTestId("i8-modal"); }
    public Locator size96() { return root().getByRole(AriaRole.CHECKBOX, new Locator.GetByRoleOptions().setName("96×96 Бесплатно").setExact(true)); }
    public Locator preview96() { return root().locator("img[alt='Кошка'][width='96'][height='96']"); }
    public Locator snippet() { return root().getByTestId("i8-code-snippet--code"); }

    public void select96() {
        Allure.step("Выбрать дополнительный бесплатный размер 96×96", () -> size96().check());
    }

    public void showCdnLink() {
        Allure.step("Получить прямую ссылку на иконку через Link (CDN)", () -> {
            root().getByText("Link (CDN)", new Locator.GetByTextOptions().setExact(true)).click();
            root().getByRole(AriaRole.TAB, new Locator.GetByRoleOptions().setName("Link").setExact(true)).click();
        });
    }
}
