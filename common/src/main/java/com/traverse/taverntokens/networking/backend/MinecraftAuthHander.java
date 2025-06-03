package com.traverse.taverntokens.networking.backend;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InsufficientPrivilegesException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.exceptions.UserBannedException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.network.chat.Component;

public class MinecraftAuthHander {

    public static void authenticate(boolean relog) {
        authenticate(relog, false);
    }

    public static void authenticate(boolean relog, boolean force) {
        ServerConnection.complete(() -> {
            if (ServerConnection.isConnectedToAPI() && !relog) return;

            Minecraft minecraft = Minecraft.getInstance();
            User user = minecraft.getUser();

            String username = user.getName();
            String uuid = user.getProfileId().toString();
            GameProfile gameProfile = user.getGameProfile();
            String accessToken = user.getAccessToken();

            try {
                if (!force) hasUser(uuid);

                String serverHash = getServerHash();
                minecraft.getMinecraftSessionService().joinServer(gameProfile, accessToken, serverHash);
                
                String apiToken = getToken(username, serverHash);
                ServerConnection.completeAuth(apiToken);
            } catch (AuthenticationUnavailableException e) {
                failAuth("disconnect.loginFailedInfo.serversUnavailable");
            } catch (InvalidCredentialsException e) {
                failAuth("disconnect.loginFailedInfo.invalidSession");
            } catch (InsufficientPrivilegesException e) {
                failAuth("disconnect.loginFailedInfo.insufficientPrivileges");
            } catch (UserBannedException e) {
                failAuth("disconnect.loginFailedInfo.userBanned");
            } catch (Exception e) {
                ServerConnection.failAuth(e.getMessage());
            }
        });
    }
    private static void failAuth(String message) {
        String reason = Component.translatable(message).getString();
        ServerConnection.failAuth(reason);
    }

    private static String sendRequest(HttpRequest request) throws Exception {
        HttpResponse<String> response = ServerConnection.CLIENT.send(request, ServerConnection.bodyHandlerUtf8);
        if (response.statusCode() == 200) return response.body();

        String errorMessage = getJsonComponent(response.body(), "message");
        throw new Exception(errorMessage);
    }


    private static void hasUser(String uuid) throws Exception {
        URI url = HttpAPI.getUri("user/connection/" + uuid + "/check");
        // Throws error if user does not exist
        sendRequest(HttpRequest.newBuilder(url).build());
    }

    private static String getServerHash() throws Exception {
        URI url = HttpAPI.getUri("auth/");
        HttpRequest request = HttpRequest.newBuilder(url).build();

        String response = sendRequest(request);
        return getJsonComponent(response, "code");
    }

    private static String getToken(String username, String code) throws Exception {
        URI url = HttpAPI.getUri("auth/token?username=" + username + "&code=" + code);
        HttpRequest request = HttpRequest.newBuilder(url).build();

        String response = sendRequest(request);
        return getJsonComponent(response, "accessToken");
    }

    private static String getJsonComponent(String response, String field) {
        JsonObject json = JsonParser.parseString(response).getAsJsonObject();
        return json.get(field).getAsString();

    }
}
