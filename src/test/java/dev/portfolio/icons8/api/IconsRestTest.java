package dev.portfolio.icons8.api;

import com.fasterxml.jackson.databind.JsonNode;
import dev.portfolio.icons8.config.TestConfig;
import dev.portfolio.icons8.support.RestTestBase;
import io.qameta.allure.*;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Tag("api")
@Epic("Icons8")
@Feature("Анонимный JSON REST API сайта")
@DisplayName("REST API Icons8 — 10 сценариев")
class IconsRestTest extends RestTestBase {
    private static final String CAT_ID = "120341";
    private String iconEndpoint() { return TestConfig.apiBaseUrl() + "/siteApi/icons/icon"; }
    private String autocompleteEndpoint() { return TestConfig.searchBaseUrl() + "/api/iconsets/autocomplete/v2"; }

    @Test @AllureId("API-01") @DisplayName("API-01 — Получение метаданных иконки по ID")
    void returnsIconMetadata() {
        JsonNode icon = getJson(iconEndpoint(), Map.of("id", CAT_ID), 200).path("icon");
        assertAll(
                () -> assertEquals(CAT_ID, icon.path("id").asText()),
                () -> assertEquals("emoji", icon.path("platform").asText()),
                () -> assertEquals("Cat", icon.path("name").asText()),
                () -> assertTrue(icon.path("isColor").isBoolean()),
                () -> assertTrue(icon.path("url").asText().startsWith("/icon/" + CAT_ID + "/")),
                () -> assertTrue(icon.path("formats").isArray() && icon.path("formats").toString().contains("\"png\"")),
                () -> assertTrue(icon.path("pngSize").asInt() > 0));
    }

    @Test @AllureId("API-02") @DisplayName("API-02 — Русская локализация сохраняет идентичность иконки")
    void localizesIconMetadata() {
        JsonNode english = getJson(iconEndpoint(), Map.of("id", CAT_ID), 200).path("icon");
        JsonNode russian = getJson(iconEndpoint(), Map.of("id", CAT_ID, "language", "ru-RU"), 200).path("icon");
        assertAll(
                () -> assertEquals(english.path("id"), russian.path("id")),
                () -> assertEquals(english.path("commonId"), russian.path("commonId")),
                () -> assertEquals(english.path("platform"), russian.path("platform")),
                () -> assertEquals("Кошка", russian.path("name").asText()),
                () -> assertTrue(russian.path("url").asText().endsWith("/кошка")));
    }

    @Test @AllureId("API-03") @DisplayName("API-03 — Список вариантов содержит запрошенную иконку")
    void returnsIconVariants() {
        JsonNode variants = getJson(iconEndpoint() + "/" + CAT_ID + "/variants", Map.of(), 200).path("variants");
        assertTrue(variants.isArray() && !variants.isEmpty(), "variants must be a nonempty array");
        boolean containsOriginal = false;
        for (JsonNode variant : variants) {
            assertFalse(variant.path("id").asText().isBlank());
            assertFalse(variant.path("name").asText().isBlank());
            assertEquals("emoji", variant.path("platform").asText());
            containsOriginal |= CAT_ID.equals(variant.path("id").asText());
        }
        assertTrue(containsOriginal, "Original icon must be included");
    }

    @Test @AllureId("API-04") @DisplayName("API-04 — Отсутствующий обязательный ID отклоняется")
    void rejectsMissingId() {
        JsonNode error = getJson(iconEndpoint(), Map.of(), 400);
        assertTrue(error.path("error").asText().contains("id"));
        assertFalse(error.has("icon"), "Error response must not contain an icon");
    }

    @Test @AllureId("API-05") @DisplayName("API-05 — Несуществующая иконка возвращает 404")
    void returnsNotFound() {
        JsonNode error = getJson(iconEndpoint(), Map.of("id", "999999999999999"), 404);
        assertEquals("PUBLIC_API_ICON_NOT_FOUND", error.path("code").asText());
        assertFalse(error.path("error").asText().isBlank());
        assertFalse(error.has("icon"));
    }

    @Test @AllureId("API-06") @DisplayName("API-06 — Неподдерживаемая локаль возвращает 400")
    void rejectsUnsupportedLanguage() {
        JsonNode error = getJson(iconEndpoint(), Map.of("id", CAT_ID, "language", "zz-ZZ"), 400);
        assertTrue(error.path("error").asText().contains("language"));
    }

    @Test @AllureId("API-07") @DisplayName("API-07 — Автодополнение понимает кириллический запрос")
    void autocompletesRussianQuery() {
        JsonNode data = getJson(autocompleteEndpoint(), Map.of("term", "кошка", "limit", 3, "lang", "ru", "platform", "emoji"), 200).path("data");
        JsonNode icons = data.path("icons");
        assertTrue(icons.isArray() && !icons.isEmpty());
        assertTrue(icons.size() <= 3);
        assertEquals("кошка", icons.get(0).path("name").asText());
        for (JsonNode icon : icons) {
            assertFalse(icon.path("name").asText().isBlank());
            assertFalse(icon.path("previewId").asText().isBlank());
        }
        assertTrue(data.path("styles").isArray());
        assertTrue(data.path("categories").isArray());
    }

    @Test @AllureId("API-08") @DisplayName("API-08 — Автодополнение соблюдает limit=1")
    void respectsAutocompleteLimit() {
        JsonNode icons = getJson(autocompleteEndpoint(), Map.of("term", "cat", "limit", 1, "lang", "en", "platform", "emoji"), 200).path("data").path("icons");
        assertTrue(icons.isArray());
        assertEquals(1, icons.size());
        assertEquals("cat", icons.get(0).path("name").asText());
        assertFalse(icons.get(0).path("previewId").asText().isBlank());
    }

    @Test @AllureId("API-09") @DisplayName("API-09 — Автодополнение отклоняет limit=0")
    void rejectsZeroLimit() {
        JsonNode error = getJson(autocompleteEndpoint(), Map.of("term", "cat", "limit", 0, "lang", "en", "platform", "emoji"), 400);
        assertTrue(error.path("message").asText().contains("limit"));
        assertFalse(error.has("data"));
    }

    @Test @AllureId("API-10") @DisplayName("API-10 — Популярные запросы возвращают ограниченный список")
    void returnsPopularQueries() {
        JsonNode data = getJson(TestConfig.popularBaseUrl() + "/api/iconsets/popularRequests", Map.of("lang", "en", "limit", 3), 200).path("data");
        assertTrue(data.isArray() && !data.isEmpty());
        assertTrue(data.size() <= 3);
        for (JsonNode item : data) {
            assertFalse(item.path("name").asText().isBlank());
            assertFalse(item.path("previewId").asText().isBlank());
        }
    }
}
