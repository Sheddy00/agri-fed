package mg.hei.prog3.agrifed.api;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste l'API de bout en bout sur PostgreSQL avec le jeu de donnees du 6 mai 2026.
 * La base est videe puis migree au demarrage du contexte.
 */
@Tag("database")
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiIntegrationTest {

    @TestConfiguration
    static class CleanDatabase {
        @Bean
        FlywayMigrationStrategy cleanThenMigrate() {
            return (Flyway flyway) -> {
                flyway.clean();
                flyway.migrate();
            };
        }
    }

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> send(String method, String path, String token, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private JsonNode json(HttpResponse<String> response) {
        return objectMapper.readTree(response.body());
    }

    private String login(String username, String password) throws Exception {
        HttpResponse<String> response = send("POST", "/auth/login", null,
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
        assertEquals(200, response.statusCode(), response.body());
        return json(response).get("accessToken").asString();
    }

    @Test
    void federation_statistics_match_the_expected_results() throws Exception {
        HttpResponse<String> response = send("GET", "/collectivities/statistics?from=2026-01-01&to=2026-05-31", null, null);
        assertEquals(200, response.statusCode());
        JsonNode stats = json(response);
        assertEquals(3, stats.size());
        assertStats(stats.get(0), "col-1", 12, 1, 8.33, 11);
        assertStats(stats.get(1), "col-2", 11, 4, 36.36, 11);
        assertStats(stats.get(2), "col-3", 14, 3, 21.43, 14);
    }

    private static void assertStats(JsonNode s, String id, int active, int upToDate, double percentage, int newMembers) {
        assertEquals(id, s.get("collectivityId").asString());
        assertEquals(active, s.get("activeMembersCount").asInt());
        assertEquals(upToDate, s.get("upToDateMembersCount").asInt());
        assertEquals(percentage, s.get("upToDateMembersPercentage").asDouble(), 0.001);
        assertEquals(newMembers, s.get("newMembersCount").asInt());
    }

    @Test
    void account_balances_match_the_dataset() throws Exception {
        JsonNode accounts = json(send("GET", "/collectivities/col-3/financialAccounts?at=2026-05-31", null, null));
        double total = 0;
        for (JsonNode account : accounts) {
            total += account.get("balance").asDouble();
        }
        assertEquals(4, accounts.size());
        assertEquals(60_000 + 150_000 + 95_000 + 30_000, total, 0.001);
    }

    @Test
    void reads_are_public_but_writes_need_an_admin() throws Exception {
        assertEquals(200, send("GET", "/collectivities", null, null).statusCode());
        assertEquals(401, send("POST", "/collectivities/col-1/membershipFees", null, "[]").statusCode());

        String demo = login("demo", "demo-test-password");
        assertEquals("VIEWER", json(send("GET", "/auth/me", demo, null)).get("role").asString());
        assertEquals(403, send("POST", "/collectivities/col-1/membershipFees", demo, "[]").statusCode());

        assertEquals(401, send("POST", "/auth/login", null, "{\"username\":\"admin\",\"password\":\"wrong\"}").statusCode());
    }

    @Test
    void a_fee_cannot_be_moved_to_another_collectivity() throws Exception {
        String admin = login("admin", "admin-test-password");
        HttpResponse<String> response = send("POST", "/collectivities/col-2/membershipFees", admin,
                "[{\"id\":\"cot-1\",\"label\":\"x\",\"frequency\":\"MONTHLY\",\"eligibleSince\":\"2026-01-01\",\"amount\":1}]");
        assertEquals(409, response.statusCode(), response.body());

        JsonNode col1Fees = json(send("GET", "/collectivities/col-1/membershipFees", null, null));
        boolean stillInCol1 = false;
        for (JsonNode fee : col1Fees) {
            stillInCol1 |= fee.get("id").asString().equals("cot-1");
        }
        assertTrue(stillInCol1);
    }

    @Test
    void client_errors_return_4xx_without_internal_details() throws Exception {
        String admin = login("admin", "admin-test-password");
        HttpResponse<String> malformed = send("POST", "/collectivities/col-1/membershipFees", admin, "[{");
        assertEquals(400, malformed.statusCode());
        assertFalse(malformed.body().contains("Exception"));

        assertEquals(400, send("GET", "/collectivities/col-1/statistics?from=2026-01-01", null, null).statusCode());
        assertEquals(400, send("GET", "/collectivities/col-1/statistics?from=abc&to=2026-05-31", null, null).statusCode());
        assertEquals(404, send("GET", "/collectivities/unknown", null, null).statusCode());
        assertEquals(404, send("GET", "/does-not-exist", null, null).statusCode());
        assertEquals(405, send("DELETE", "/collectivities", admin, null).statusCode());
    }
}
