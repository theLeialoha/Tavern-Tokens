package com.traverse.taverntokens.networking.backend;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandler;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.traverse.taverntokens.TavernTokens;
import com.traverse.taverntokens.utils.Version;

public class ServerConnection {

    protected static final HttpClient CLIENT = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    protected static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private static CompletableFuture<Void> requests;
    private static final ConcurrentLinkedQueue<Request<HttpAPI>> API_CALLS = new ConcurrentLinkedQueue<>();

    public static final BodyHandler<String> bodyHandlerUtf8 = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);

    private static HttpAPI api = new HttpAPI(null);

    private static String disconnectedReason;

    public static Version newestVersion; 


    public static void tick() {
        if (isConnected()) processRequests();
    }

    public static void complete(Runnable request) {
        if (requests == null || requests.isDone())
            requests = CompletableFuture.runAsync(request);
        else requests.thenRun(request);
    }

    private static void processRequests() {
        while (!API_CALLS.isEmpty()) {
            Request<HttpAPI> request = API_CALLS.poll();
            if (request == null) continue;
            complete(() -> request.consumer.accept(api));
        }
    }

    public static boolean isConnected() {
        return api != null;
    }

    public static boolean isConnectedToAPI() {
        return api != null && api.hasToken();
    }

    public static void authenticate() {
        TavernTokens.LOGGER.info("Authenticating...");
        MinecraftAuthHander.authenticate(false);
    }

    public static void reauthenticate() {
        TavernTokens.LOGGER.info("Reauthenticating...");
        MinecraftAuthHander.authenticate(true);
    }

    public static void connect(String token) {
        if (isConnected()) disconnect(null);
        connectToAPI(token);
    }

    public static void disconnect(String reason) {
        if (requests != null) requests.cancel(true);
        disconnectedReason = reason;
        disconnectFromAPI();
    }

    protected static void completeAuth(String token) {
        TavernTokens.LOGGER.info("Successfully Authenticated!");
        disconnectedReason = null;
        connect(token);
    }

    protected static void failAuth(String reason) {
        TavernTokens.LOGGER.info("Failed to Authenticate! {}", reason == null ? "" : reason);
        disconnect(reason);
    }

    private static void connectToAPI(String token) {
        api = new HttpAPI(token);
        fetchVersion();
    }

    private static void disconnectFromAPI() {
        api = new HttpAPI(null);
    }

    private static void requestApiCall(Function<HttpAPI, HttpRequest> request, BiConsumer<Integer, String> consumer) {
        API_CALLS.add(new Request<>(api -> HttpAPI.processRequest(request.apply(api), consumer)));
    }

    private static void fetchVersion() {
        requestApiCall(HttpAPI::getVersion, (code, body) -> {
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();

            JsonObject versionsGroup = json.get("versions").getAsJsonObject();
            JsonObject versionFromGameVersion = versionsGroup.get(TavernTokens.MC_VERSION.toString()).getAsJsonObject();
            JsonObject latestVersion = versionFromGameVersion.get("latest").getAsJsonObject();
            String versionString = latestVersion.get("version").getAsString();

            newestVersion = Version.of(versionString);
        });
    }

    record Request<T>(Consumer<T> consumer) {}
}
