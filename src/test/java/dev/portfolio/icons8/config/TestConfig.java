package dev.portfolio.icons8.config;

public final class TestConfig {
    private TestConfig() { }

    public static String baseUrl() { return value("baseUrl", "BASE_URL", "https://icons8.ru"); }
    public static String apiBaseUrl() { return value("apiBaseUrl", "API_BASE_URL", "https://api-icons.icons8.com"); }
    public static String searchBaseUrl() { return value("searchBaseUrl", "SEARCH_BASE_URL", "https://search.icons8.com"); }
    public static String popularBaseUrl() { return value("popularBaseUrl", "POPULAR_BASE_URL", "https://search-app.icons8.com"); }
    public static boolean headless() { return Boolean.parseBoolean(value("headless", "HEADLESS", "true")); }
    public static double timeout() { return Double.parseDouble(value("timeout", "TIMEOUT", "20000")); }
    public static double navigationTimeout() { return Double.parseDouble(value("navigationTimeout", "NAVIGATION_TIMEOUT", "60000")); }
    public static String browserChannel() { return value("browserChannel", "BROWSER_CHANNEL", ""); }

    private static String value(String property, String environment, String fallback) {
        String result = System.getProperty(property);
        if (result == null || result.isBlank()) result = System.getenv(environment);
        return result == null || result.isBlank() ? fallback : result;
    }
}
