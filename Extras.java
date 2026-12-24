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

    /** Refreshes at most once a minute. */
    public static void updateSubs() {
        Config c = Config.INSTANCE;
        if (c.channel.isBlank() || c.apiKey.isBlank() || System.currentTimeMillis() - lastSubs < 60_000) return;
        lastSubs = System.currentTimeMillis();
        CompletableFuture.runAsync(() -> {
            try {
                subs = json("https://www.googleapis.com/youtube/v3/channels?part=statistics&forHandle="
                        + URLEncoder.encode(c.channel.trim(), StandardCharsets.UTF_8) + "&key=" + c.apiKey.trim())
                        .getAsJsonArray("items").get(0).getAsJsonObject()
                        .getAsJsonObject("statistics").get("subscriberCount").getAsString() + " subscribers";
            } catch (Exception e) {
                subs = "Check handle / API key";
            }
        });
    }
}
