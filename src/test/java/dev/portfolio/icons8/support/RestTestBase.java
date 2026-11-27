package dev.portfolio.icons8.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import dev.portfolio.icons8.config.TestConfig;
import io.qameta.allure.Allure;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public abstract class RestTestBase {
    private Playwright playwright;
    private APIRequestContext request;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void createRequestContext() throws Exception {
        AllureSupport.writeEnvironment();
        playwright = Playwright.create();
        request = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setExtraHTTPHeaders(Map.of("Accept", "application/json"))
                .setTimeout(TestConfig.timeout()));
    }

    protected JsonNode getJson(String url, Map<String, ?> parameters, int expectedStatus) {
        return Allure.step("GET " + url + " → " + expectedStatus, () -> {
            RequestOptions options = RequestOptions.create();
            parameters.forEach((name, value) -> options.setQueryParam(name, value.toString()));
            Allure.addAttachment("HTTP request", "text/plain", "GET " + url + "\nQuery: " + new TreeMap<>(parameters));
            APIResponse response = request.get(url, options);
            try {
                byte[] body = response.body();
                Allure.addAttachment("HTTP status and headers", "text/plain", response.status() + "\n" + response.headers());
                AllureSupport.attach("HTTP response", "application/json", body, ".json");
                assertEquals(expectedStatus, response.status(), "Unexpected HTTP status for " + response.url());
                assertTrue(response.headers().getOrDefault("content-type", "").contains("application/json"), "Response must be JSON");
                JsonNode json = mapper.readTree(body);
                assertNotNull(json, "JSON response must not be empty");
                assertTrue(json.path("success").isBoolean(), "success must be a boolean");
                assertEquals(expectedStatus < 400, json.path("success").booleanValue(), "success must agree with HTTP status");
                return json;
            } finally {
                response.dispose();
            }
        });
    }

    @AfterEach
    void closeRequestContext() {
        try { if (request != null) request.dispose(); }
        finally { if (playwright != null) playwright.close(); }
    }
}
