package com.traverse.taverntokens.networking.backend;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.function.BiConsumer;

import com.traverse.taverntokens.TavernTokens;

import net.minecraft.client.multiplayer.resolver.ServerAddress;

public class HttpAPI {

    private final String token;

    protected HttpAPI(String token) {
        this.token = token;
    }

    protected static URI getUri(String url) {
        return URI.create(getBackendAddress() + "/" + url);
    }

    protected static String getBackendAddress() {
        return getBackendAddressWithPort() + "/api/v1";
    }

    private static String getBackendAddressWithPort() {
        String backendIpAddress = TavernTokens.CONFIG.backendServer.get();
        ServerAddress backendIP = ServerAddress.parseString(backendIpAddress);

        // A valid port range is from 0 to 65533
        boolean hasValidPort = backendIpAddress.matches("[^:]+:(6553[0-5]|655[0-2]\\d|65[0-4]\\d{2}|6[0-4]\\d{3}|[1-5]?\\d{1,4})(?!\\d)");

        // Has to 127.0.0.1 (localhost) to be HTTP instead of HTTPS
        String protocol = backendIP.getHost().equalsIgnoreCase("127.0.0.1") ? "http" : "https";

        return protocol + "://" + backendIP.getHost() + (hasValidPort ? ":" + backendIP.getPort() : "");
    }

    protected HttpRequest.Builder header(URI uri) {
        return HttpRequest
                .newBuilder(uri)
                .header("user-agent", TavernTokens.MOD_NAME + "/" + TavernTokens.VERSION)
                .header("authorization", "Bearer " + token);
    }

    protected static void processRequest(HttpRequest request, BiConsumer<Integer, String> consumer) {
        try {
            HttpResponse<String> response = ServerConnection.CLIENT.send(request, ServerConnection.bodyHandlerUtf8);
            
            int statusCode = response.statusCode();
            if (statusCode == 401) ServerConnection.reauthenticate();

            consumer.accept(statusCode, response.body());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean hasToken() {
        return token != null;
    }

    public HttpRequest getFirstHundreds() {
        return header(getUri("hundred")).POST(HttpRequest.BodyPublishers.ofString("null"))
                .header("Content-Type", "application/json").build();
    }

    public HttpRequest getVersion() {
        URI uri = URI.create("https://update.leialoha.dev/check/" + TavernTokens.MOD_LOADER.getName() +  "/" + TavernTokens.MOD_ID );
        return header(uri).build();
    }

}
