package dev.highlighter;

import com.google.gson.*;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;

public class Extras {
    public static boolean looking, vanillaMenu;
    public static float lookYaw, lookPitch;
    public static ClientAsset.ResourceTexture skin;
    public static boolean slim;
    public static String skinStatus = "", subs = "";
    private static long lastSubs;
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private static byte[] get(String url) throws Exception {
        var res = HTTP.send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofByteArray());
        if (res.statusCode() != 200) throw new Exception("HTTP " + res.statusCode());
        return res.body();
    }

    private static JsonObject json(String url) throws Exception {
        return JsonParser.parseString(new String(get(url), StandardCharsets.UTF_8)).getAsJsonObject();
    }

    public static void loadSkin(String name) {
        if (!name.matches("\\w{1,16}")) { skinStatus = "Enter a valid username"; return; }
        skinStatus = "Loading...";
        CompletableFuture.runAsync(() -> {
            try {
                String id = json("https://api.mojang.com/users/profiles/minecraft/" + name).get("id").getAsString();
                String encoded = json("https://sessionserver.mojang.com/session/minecraft/profile/" + id)
                        .getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
                JsonObject tex = JsonParser.parseString(new String(Base64.getDecoder().decode(encoded)))
                        .getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN");
                byte[] png = get(tex.get("url").getAsString().replace("http://", "https://"));
                NativeImage img = NativeImage.read(new ByteArrayInputStream(png));
                if (img.getHeight() != 64) throw new Exception("old skin format");
                Minecraft.getInstance().execute(() -> {
                    Identifier key = Identifier.fromNamespaceAndPath("highlighter", "skins/" + name.toLowerCase());
                    Minecraft.getInstance().getTextureManager().register(key, new DynamicTexture(() -> "jet skin", img));
                    slim = tex.has("metadata");
                    skin = new ClientAsset.ResourceTexture(key, key);
                    Config.INSTANCE.skinName = name;
                    Config.INSTANCE.save();
                    skinStatus = "Wearing " + name;
                });
            } catch (Exception e) {
                skinStatus = "Couldn't load that skin";
            }
        });
    }

    /** Reads the public channel page, at most once a minute. No API key. */
    public static void updateSubs() {
        String handle = Config.INSTANCE.channel.trim().replace("@", "");
        if (!handle.matches("[\\w.-]{3,30}") || System.currentTimeMillis() - lastSubs < 60_000) return;
        lastSubs = System.currentTimeMillis();
        CompletableFuture.runAsync(() -> {
            try {
                var req = HttpRequest.newBuilder(URI.create("https://www.youtube.com/@" + handle))
                        .header("User-Agent", "Mozilla/5.0").header("Accept-Language", "en-US")
                        .header("Cookie", "SOCS=CAI").build();
                String page = HTTP.send(req, HttpResponse.BodyHandlers.ofString()).body();
                var m = java.util.regex.Pattern.compile("([0-9][0-9.,]*[KMB]?) subscribers?\\b").matcher(page);
                subs = m.find() ? m.group(1) + " subscribers" : "Subscriber count not found";
            } catch (Exception e) {
                subs = "Couldn't reach YouTube";
            }
        });
    }

    public static void openSpotify(String link) {
        if (!link.startsWith("https://open.spotify.com/")) return;
        try {
            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", link).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
