package dev.leialoha.mods.taverntokens.gametest;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import dev.leialoha.mods.taverntokens.TavernTokens;

import dev.leialoha.backend.LeialohaBackend;
import dev.silentsean.mod.testkit.ClientGameTests;
import dev.silentsean.mod.testkit.ClientSteps;
import dev.silentsean.mod.testkit.GameTestCase;
import dev.silentsean.mod.testkit.TestCleanup;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;

@ClientGameTests(TavernTokens.MOD_ID)
public final class AccountClientGameTests {

    private static final int BACKEND_PORT = 25589;
    private static final int MOJANG_PORT = 25590;
    private static final String CODE = "0123456789abcdef0123456789abcdef01234567";
    private static final String TOKEN = "test-token";

    private AccountClientGameTests() {}

    @GameTestCase(template = "testkit/floor_9x6x9", batch = "taverntokens.client.account", timeoutTicks = 1200)
    public static void registersThenUsesTheApi(GameTestHelper helper) throws IOException {
        Map<String, String> joined = new ConcurrentHashMap<>();
        Map<String, String> answers = new ConcurrentHashMap<>();
        HttpServer mojang = startMojang(joined);
        TestCleanup.after(helper, () -> mojang.stop(0));
        HttpServer backend = startBackend(joined);
        TestCleanup.after(helper, () -> backend.stop(0));

        GameTestSequence sequence = helper.startSequence();
        ClientSteps.onClient(sequence, minecraft -> LeialohaBackend.get().logout());
        login(sequence, false);
        waitFor(sequence, "the missing account", () -> LeialohaBackend.get().isAccountMissing());
        login(sequence, true);
        waitFor(sequence, "the login", () -> LeialohaBackend.get().isLoggedIn());
        request(sequence, answers, "get", "minecraft/me");
        request(sequence, answers, "patch", "/echo");
        waitFor(sequence, "both answers", () -> answers.size() == 2);
        sequence.thenExecute(() -> {
            helper.assertTrue(answers.get("get").startsWith("200 "), "Expected my account but got " + answers.get("get"));
            helper.assertTrue(answers.get("patch").equals("200 {\"method\":\"PATCH\"}"), "Expected PATCH but got " + answers.get("patch"));
        });
        sequence.thenSucceed();
    }

    private static void login(GameTestSequence sequence, boolean register) {
        ClientSteps.onClient(sequence, minecraft -> LeialohaBackend.get().login(register, connected -> {}));
    }

    private static void request(GameTestSequence sequence, Map<String, String> answers, String method, String path) {
        ClientSteps.onClient(sequence, minecraft -> LeialohaBackend.get().request(method, path, "null",
            (code, body) -> answers.put(method, code + " " + body)));
    }

    private static void waitFor(GameTestSequence sequence, String name, BooleanSupplier condition) {
        sequence.thenWaitUntil(() -> {
            if (!condition.getAsBoolean())
                throw new GameTestAssertException("Still waiting for " + name + ", last failure: " + LeialohaBackend.get().getFailure());
        });
    }

    private static HttpServer startMojang(Map<String, String> joined) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", MOJANG_PORT), 0);
        server.createContext("/session/minecraft/join", exchange -> {
            JsonObject body = readJson(exchange);
            joined.put(body.get("serverId").getAsString(), body.get("selectedProfile").getAsString());
            answer(exchange, 204, "");
        });
        server.start();
        return server;
    }

    private static HttpServer startBackend(Map<String, String> joined) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", BACKEND_PORT), 0);
        server.createContext("/api/minecraft/code", exchange -> answer(exchange, 200, "{\"code\":\"" + CODE + "\",\"expires_in\":120}"));
        server.createContext("/api/minecraft/login", exchange -> {
            JsonObject body = readJson(exchange);
            if (!joined.containsKey(body.get("code").getAsString()))
                answer(exchange, 401, "{\"error\":\"Mojang does not know about this login\"}");
            else if (!body.get("register").getAsBoolean())
                answer(exchange, 404, "{\"error\":\"There is no account for this player\"}");
            else answer(exchange, 200, "{\"token\":\"" + TOKEN + "\",\"expires_in\":86400,\"account\":{}}");
        });
        server.createContext("/api/minecraft/me", exchange -> {
            boolean known = ("Bearer " + TOKEN).equals(exchange.getRequestHeaders().getFirst("authorization"));
            answer(exchange, known ? 200 : 401, "{}");
        });
        server.createContext("/api/echo", exchange -> answer(exchange, 200, "{\"method\":\"" + exchange.getRequestMethod() + "\"}"));
        server.start();
        return server;
    }

    private static JsonObject readJson(HttpExchange exchange) throws IOException {
        return JsonParser.parseString(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private static void answer(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
