package com.thirdwick.loginloot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.Desktop;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RewardFlow {
    private static final String REWARD_PAGE = "https://rewards.hypixel.net/claim-reward/";
    private static final String CLAIM_URL = REWARD_PAGE + "claim";
    private static final int RESPONSE_LIMIT = 1024 * 1024;
    private static final int IMAGE_LIMIT = 2 * 1024 * 1024;
    private static final String HOUSING_BACKGROUND_IMAGE = "33sbobV-housing-bg.png";
    private static final Map<String, String> ITEM_IMAGES = new HashMap<String, String>();
    private static final Map<String, String> HOUSING_IMAGES = new HashMap<String, String>();
    private static final Map<String, String> GAME_IMAGES = new HashMap<String, String>();
    private static final Map<String, String> GAME_NAMES = new HashMap<String, String>();
    static {
        ITEM_IMAGES.put("coins", "31ClXFc-coins.png");
        ITEM_IMAGES.put("dust", "1ARjZk0-dust.png");
        ITEM_IMAGES.put("experience", "bp3n5s5-experience.png");
        ITEM_IMAGES.put("mystery_box", "Z6-jMbq-mystery_box.png");
        ITEM_IMAGES.put("souls", "lINSg7B-souls.png");
        ITEM_IMAGES.put("gift_box", "uF34-yQ-gift_box.png");
        ITEM_IMAGES.put("adsense_token", "299y8jY-adsense_token.png");

        HOUSING_IMAGES.put("agility_potion", "27tVNZ8-agility_potion.png");
        HOUSING_IMAGES.put("blue_treasure_chest", "3w6xZwq-blue_treasure_chest.png");
        HOUSING_IMAGES.put("coin_bag", "3f03Hkt-coin_bag.png");
        HOUSING_IMAGES.put("crown", "1AP0CFd-crown.png");
        HOUSING_IMAGES.put("gold_nugget", "2gQzZtM-gold_nugget.png");
        HOUSING_IMAGES.put("golden_chalice", "3a6V5uW-golden_chalice.png");
        HOUSING_IMAGES.put("green_treasure_chest", "2-X-C8_-green_treasure_chest.png");
        HOUSING_IMAGES.put("health_potion", "urD-3TY-health_potion.png");
        HOUSING_IMAGES.put("jewelery_box", "1AUBEfp-jewelery_box.png");
        HOUSING_IMAGES.put("mana_potion", "xpLW252-mana_potion.png");
        HOUSING_IMAGES.put("molten_core", "3ymSKw5-molten_core.png");
        HOUSING_IMAGES.put("mystic_pearl", "rFvStCe-mystic_pearl.png");
        HOUSING_IMAGES.put("ornamental_helmet", "2MbxJXm-ornamental_helmet.png");
        HOUSING_IMAGES.put("piggy_bank", "3hvNjVK-piggy_bank.png");
        HOUSING_IMAGES.put("pocket_galaxy", "1INzpvR-pocket_galaxy.png");
        HOUSING_IMAGES.put("red_treasure_chest", "1arfPaW-red_treasure_chest.png");

        GAME_IMAGES.put("BEDWARS", "2y1iaqF-BEDWARS.png");
        GAME_IMAGES.put("ARCADE", "2-6ohaD-ARCADE.png");
        GAME_IMAGES.put("ARENA", "zvuODj3-ARENA.png");
        GAME_IMAGES.put("BATTLEGROUND", "1M9pv2f-BATTLEGROUND.png");
        GAME_IMAGES.put("BUILD_BATTLE", "zk_7yoE-BUILD_BATTLE.png");
        GAME_IMAGES.put("DUELS", "22nVDXV-DUELS.png");
        GAME_IMAGES.put("GINGERBREAD", "2RI7s9n-GINGERBREAD.png");
        GAME_IMAGES.put("LEGACY", "2WEU5Z5-LEGACY.png");
        GAME_IMAGES.put("MCGO", "2_hXHsi-MCGO.png");
        GAME_IMAGES.put("MURDER_MYSTERY", "33PO26A-MURDER_MYSTERY.png");
        GAME_IMAGES.put("PAINTBALL", "azBnNcq-PAINTBALL.png");
        GAME_IMAGES.put("QUAKECRAFT", "2kp40pm-QUAKECRAFT.png");
        GAME_IMAGES.put("SKYWARS", "1_uSgdZ-SKYWARS.png");
        GAME_IMAGES.put("SUPER_SMASH", "PkLj1B_-SUPER_SMASH.png");
        GAME_IMAGES.put("SURVIVAL_GAMES", "3qw_0TL-SURVIVAL_GAMES.png");
        GAME_IMAGES.put("TNTGAMES", "V-ccnW6-TNTGAMES.png");
        GAME_IMAGES.put("TRUE_COMBAT", "1k3mtHS-TRUE_COMBAT.png");
        GAME_IMAGES.put("UHC", "1wJ14Np-UHC.png");
        GAME_IMAGES.put("VAMPIREZ", "2-z9mKL-VAMPIREZ.png");
        GAME_IMAGES.put("WALLS", "6kLNWur-WALLS.png");
        GAME_IMAGES.put("WALLS3", "2fQa1sE-WALLS3.png");

        GAME_NAMES.put("WALLS3", "Mega Walls");
        GAME_NAMES.put("QUAKECRAFT", "Quakecraft");
        GAME_NAMES.put("WALLS", "Walls");
        GAME_NAMES.put("PAINTBALL", "Paintball");
        GAME_NAMES.put("SURVIVAL_GAMES", "Blitz SG");
        GAME_NAMES.put("TNTGAMES", "TNT Games");
        GAME_NAMES.put("VAMPIREZ", "VampireZ");
        GAME_NAMES.put("ARCADE", "Arcade");
        GAME_NAMES.put("ARENA", "Arena");
        GAME_NAMES.put("UHC", "UHC");
        GAME_NAMES.put("MCGO", "Cops and Crims");
        GAME_NAMES.put("BATTLEGROUND", "Warlords");
        GAME_NAMES.put("SUPER_SMASH", "Smash Heroes");
        GAME_NAMES.put("GINGERBREAD", "Turbo Kart Racers");
        GAME_NAMES.put("SKYWARS", "SkyWars");
        GAME_NAMES.put("TRUE_COMBAT", "CrazyWalls");
        GAME_NAMES.put("SPEEDUHC", "Speed UHC");
        GAME_NAMES.put("BEDWARS", "Bed Wars");
        GAME_NAMES.put("BUILD_BATTLE", "Build Battle");
        GAME_NAMES.put("MURDER_MYSTERY", "Murder Mystery");
        GAME_NAMES.put("DUELS", "Duels");
        GAME_NAMES.put("LEGACY", "Classic");
    }
    private static final Pattern REWARD_URL = Pattern
            .compile("https://rewards\\.hypixel\\.net/claim-reward/([A-Za-z0-9_-]{1,256})", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOKEN = Pattern.compile("window\\s*\\.\\s*securityToken\\s*=\\s*[\"']([^\"']+)[\"']");
    private static final Pattern EMBEDDED_DATA = Pattern
            .compile("window\\s*\\.\\s*appData\\s*=\\s*'((?:\\\\.|[^'])*)'\\s*;");
    private static final Logger LOGGER = LogManager.getLogger("Daily Beacon");
    private final ExecutorService requests = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "LoginLoot-Requests");
        thread.setDaemon(true);
        return thread;
    });
    private final Map<String, BufferedImage> imageCache = new HashMap<String, BufferedImage>();
    private volatile Offer currentOffer;
    private volatile RequestContext requestContext;
    private volatile boolean loading;
    private volatile boolean submitting;
    private volatile boolean openPickerPending;
    private volatile boolean pickerRequested;
    private volatile int openPickerDelay;

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.type != 0 || event.message == null) {
            return;
        }
        Matcher match = REWARD_URL.matcher(event.message.getUnformattedText());
        if (match.find()) {
            loadOffer(match.group(1));
        }
    }

    public boolean hasOffer() {
        return currentOffer != null && requestContext != null;
    }

    public boolean isSubmitting() {
        return submitting;
    }

    public void openPicker() {
        Offer offer = currentOffer;
        if (offer == null || requestContext == null) {
            String status = loading ? "The reward link is still loading. Try /loginloot open again in a moment."
                    : "No reward link is ready. Open the Hypixel reward book or wait for its link in chat.";
            message(EnumChatFormatting.YELLOW + status);
            return;
        }
        openPickerDelay = 10;
        pickerRequested = true;
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (Minecraft.getMinecraft().thePlayer != null && currentOffer == offer) {
                openPickerPending = true;
                message(EnumChatFormatting.GRAY + "Opening the Daily Beacon reward picker.");
            } else {
                pickerRequested = false;
            }
        });
    }

    @SubscribeEvent
    public void onGuiOpened(GuiOpenEvent event) {
        if (!(event.gui instanceof GuiScreenBook) || !hasOffer()) {
            return;
        }
        if (pickerRequested || openPickerPending
                || Minecraft.getMinecraft().currentScreen instanceof RewardPickerScreen) {
            openPickerDelay = 10;
            event.gui = null;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !openPickerPending) {
            return;
        }
        if (Minecraft.getMinecraft().thePlayer == null || !hasOffer()) {
            openPickerPending = false;
            pickerRequested = false;
            return;
        }
        if (--openPickerDelay <= 0) {
            openPickerPending = false;
            pickerRequested = false;
            Offer offer = currentOffer;
            if (offer != null) {
                Minecraft.getMinecraft().displayGuiScreen(new RewardPickerScreen(this, offer));
            }
        }
    }

    public void cancelOffer() {
        if (submitting) {
            message(EnumChatFormatting.YELLOW + "A claim is already being submitted.");
            return;
        }
        currentOffer = null;
        requestContext = null;
        openPickerPending = false;
        pickerRequested = false;
        message(EnumChatFormatting.GRAY + "Reward link cleared.");
    }

    public void claim(int index) {
        final RequestContext context = requestContext;
        final Offer offer = currentOffer;
        if (submitting || context == null || offer == null || index < 0 || index >= offer.options.size()) {
            return;
        }
        submitting = true;
        requests.execute(() -> {
            try {
                int status = submit(context, index);
                if (status < 200 || status >= 300) {
                    throw new IOException("Hypixel returned HTTP " + status);
                }
                currentOffer = null;
                requestContext = null;
                openPickerPending = false;
                pickerRequested = false;
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    if (Minecraft.getMinecraft().currentScreen instanceof RewardPickerScreen) {
                        Minecraft.getMinecraft().displayGuiScreen(null);
                    }
                });
                message(EnumChatFormatting.GREEN + "Reward claim accepted. Check your in-game rewards.");
            } catch (IOException | IllegalArgumentException exception) {
                LOGGER.warn("Reward claim request failed ({})", exception.getClass().getSimpleName());
                message(EnumChatFormatting.RED + "Hypixel could not complete the claim. The offer is still available.");
            } finally {
                submitting = false;
            }
        });
    }

    private void loadOffer(final String id) {
        if (loading || submitting) {
            message(EnumChatFormatting.YELLOW + "A reward request is already in progress.");
            return;
        }
        if (hasOffer()) {
            if (requestContext.rewardId.equals(id)) {
                openPicker();
                return;
            }
            currentOffer = null;
            requestContext = null;
        }
        loading = true;
        requests.execute(() -> {
            try {
                LoadedOffer loaded = fetch(id);
                currentOffer = loaded.offer;
                requestContext = loaded.context;
                message(EnumChatFormatting.GREEN + "Reward offer loaded. Use /loginloot open to choose a reward.");
                if (BeaconConfig.openPickerOnLink) {
                    openPicker();
                }
            } catch (IOException | IllegalStateException | IllegalArgumentException exception) {
                LOGGER.warn("Reward offer could not be loaded ({})", exception.getClass().getSimpleName());
                message(EnumChatFormatting.RED + "Could not load the Hypixel reward offer.");
                if (BeaconConfig.browserFallback) {
                    browse(id);
                }
            } finally {
                loading = false;
            }
        });
    }

    private LoadedOffer fetch(String id) throws IOException {
        HttpsURLConnection connection = connect(REWARD_PAGE + id);
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(10000);
        connection.setUseCaches(false);
        connection.setRequestProperty("Accept", "text/html");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        final String html;
        final String cookies;
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Hypixel returned HTTP " + status);
            }
            html = readLimited(connection.getInputStream());
            cookies = cookieHeader(connection.getHeaderFields());
        } finally {
            connection.disconnect();
        }

        Matcher tokenMatch = TOKEN.matcher(html);
        Matcher dataMatch = EMBEDDED_DATA.matcher(html);
        if (!tokenMatch.find() || !dataMatch.find() || cookies.isEmpty()) {
            throw new IOException("Reward page did not include claim data");
        }
        JsonElement parsed = new JsonParser().parse(dataMatch.group(1).replace("\\'", "'"));
        if (!parsed.isJsonObject()) {
            throw new IOException("Reward page data was invalid");
        }
        JsonObject data = parsed.getAsJsonObject();
        JsonElement rewardData = data.get("rewards");
        if (rewardData == null || !rewardData.isJsonArray() || rewardData.getAsJsonArray().size() == 0) {
            throw new IOException("Reward page contained no options");
        }

        List<RewardOption> options = new ArrayList<RewardOption>();
        JsonArray rewards = rewardData.getAsJsonArray();
        for (int i = 0; i < Math.min(3, rewards.size()); i++) {
            JsonElement element = rewards.get(i);
            if (!element.isJsonObject()) {
                throw new IOException("Reward option data was invalid");
            }
            JsonObject reward = element.getAsJsonObject();
            String type = value(reward, "reward", "Reward");
            String amount = value(reward, "amount", "");
            String game = value(reward, "gameType", "");
            String packageName = value(reward, "package", "");
            String rarity = value(reward, "rarity", "common").toLowerCase(Locale.ROOT);
            String packageItem = packageName.replace("specialoccasion_reward_card_skull_", "");
            String label = "housing_package".equalsIgnoreCase(type) && !packageItem.isEmpty() ? title(packageItem)
                    : title(type);
            if (!game.isEmpty()) {
                label += " - " + gameDisplayName(game);
            }
            if (!amount.isEmpty()) {
                label += "  [" + amount + "]";
            }
            String itemAsset = "housing_package".equalsIgnoreCase(type)
                    ? HOUSING_IMAGES.get(packageItem.toLowerCase(Locale.ROOT))
                    : ITEM_IMAGES.get(type.toLowerCase(Locale.ROOT));
            String gameAsset = GAME_IMAGES.get(game.toUpperCase(Locale.ROOT));
            String housingBackgroundAsset = itemAsset != null && "housing_package".equalsIgnoreCase(type)
                    ? HOUSING_BACKGROUND_IMAGE
                    : null;
            options.add(new RewardOption(label, rarity, itemAsset, optionalImage(itemAsset), housingBackgroundAsset,
                    optionalImage(housingBackgroundAsset), gameAsset, optionalImage(gameAsset)));
        }
        String csrf = tokenMatch.group(1);
        if (!safeHeader(csrf) || !safeHeader(cookies) || cookies.length() > 8192) {
            throw new IOException("Reward page returned invalid request values");
        }
        int activeAd = integer(data, "activeAd", 0);
        return new LoadedOffer(new Offer(options), new RequestContext(id, csrf, cookies, activeAd));
    }

    private int submit(RequestContext context, int index) throws IOException {
        String address = CLAIM_URL + "?id=" + encode(context.rewardId) + "&option=" + index + "&activeAd="
                + context.activeAd + "&_csrf=" + encode(context.csrf);
        HttpsURLConnection connection = connect(address);
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(10000);
        connection.setUseCaches(false);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setFixedLengthStreamingMode(0);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        connection.setRequestProperty("X-CSRF-Token", context.csrf);
        connection.setRequestProperty("Referer", REWARD_PAGE);
        connection.setRequestProperty("Origin", "https://rewards.hypixel.net");
        connection.setRequestProperty("X-Requested-With", "XMLHttpRequest");
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setRequestProperty("Cookie", context.cookies);
        try {
            OutputStream output = connection.getOutputStream();
            output.close();
            return connection.getResponseCode();
        } finally {
            connection.disconnect();
        }
    }

    private HttpsURLConnection connect(String address) throws IOException {
        URL url = new URL(address);
        if (!"https".equalsIgnoreCase(url.getProtocol()) || !"rewards.hypixel.net".equalsIgnoreCase(url.getHost())) {
            throw new IOException("Reward requests are restricted to Hypixel HTTPS");
        }
        return (HttpsURLConnection) url.openConnection();
    }

    private String cookieHeader(Map<String, List<String>> headers) {
        Set<String> pairs = new LinkedHashSet<String>();
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey() == null || !"Set-Cookie".equalsIgnoreCase(entry.getKey())) {
                continue;
            }
            for (String cookie : entry.getValue()) {
                int semicolon = cookie.indexOf(';');
                String pair = semicolon < 0 ? cookie : cookie.substring(0, semicolon);
                if (!pair.trim().isEmpty()) {
                    pairs.add(pair.trim());
                }
            }
        }
        StringBuilder result = new StringBuilder();
        for (String pair : pairs) {
            if (result.length() > 0) {
                result.append("; ");
            }
            result.append(pair);
        }
        return result.toString();
    }

    private String gameDisplayName(String game) {
        String displayName = GAME_NAMES.get(game.toUpperCase(Locale.ROOT));
        return displayName == null ? title(game) : displayName;
    }

    private String readLimited(InputStream input) throws IOException {
        return new String(readLimitedBytes(input, RESPONSE_LIMIT), StandardCharsets.UTF_8);
    }

    private byte[] readLimitedBytes(InputStream input, int limit) throws IOException {
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int total = 0;
            int read;
            while ((read = stream.read(buffer)) != -1) {
                total += read;
                if (total > limit) {
                    throw new IOException("Hypixel response exceeded the size limit");
                }
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        }
    }

    private BufferedImage optionalImage(String asset) {
        if (asset == null) {
            return null;
        }
        if (imageCache.containsKey(asset)) {
            return imageCache.get(asset);
        }
        HttpsURLConnection connection = null;
        try {
            connection = connect(REWARD_PAGE + asset);
            connection.setConnectTimeout(2500);
            connection.setReadTimeout(3500);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "image/png");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Hypixel image request returned HTTP " + status);
            }
            byte[] data = readLimitedBytes(connection.getInputStream(), IMAGE_LIMIT);
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(data));
            if (image == null || image.getWidth() > 2048 || image.getHeight() > 2048) {
                throw new IOException("Hypixel returned an unsupported image");
            }
            image = cropTransparentEdges(image);
            imageCache.put(asset, image);
            return image;
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.warn("Could not load optional reward image {} ({})", asset, exception.getClass().getSimpleName());
            imageCache.put(asset, null);
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private BufferedImage cropTransparentEdges(BufferedImage image) {
        int minX = image.getWidth();
        int minY = image.getHeight();
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) > 8) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < minX || (minX == 0 && minY == 0 && maxX == image.getWidth() - 1 && maxY == image.getHeight() - 1)) {
            return image;
        }
        minX = Math.max(0, minX - 2);
        minY = Math.max(0, minY - 2);
        maxX = Math.min(image.getWidth() - 1, maxX + 2);
        maxY = Math.min(image.getHeight() - 1, maxY + 2);
        return image.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
    }

    private String value(JsonObject object, String key, String fallback) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive()) {
            return fallback;
        }
        String text = element.getAsString().replace('\u00a7', ' ').trim();
        return text.length() > 120 ? text.substring(0, 120) : text;
    }

    private int integer(JsonObject object, String key, int fallback) throws IOException {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive()) {
            return fallback;
        }
        try {
            return element.getAsInt();
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid reward metadata");
        }
    }

    private String title(String raw) {
        String[] parts = raw.replace('_', ' ').toLowerCase(Locale.ROOT).split(" ");
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (result.length() > 0) {
                    result.append(' ');
                }
                result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return result.toString();
    }

    private String encode(String value) throws IOException {
        return URLEncoder.encode(value, "UTF-8");
    }

    private boolean safeHeader(String value) {
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (character < 0x20 || character == 0x7f) {
                return false;
            }
        }
        return true;
    }

    private void browse(String id) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            try {
                if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    message(EnumChatFormatting.RED + "This system cannot open a browser.");
                    return;
                }
                Desktop.getDesktop().browse(new URI(REWARD_PAGE + id));
            } catch (IOException | java.net.URISyntaxException | UnsupportedOperationException
                    | SecurityException exception) {
                LOGGER.warn("Could not open the reward page ({})", exception.getClass().getSimpleName());
                message(EnumChatFormatting.RED + "Could not open the reward page in your browser.");
            }
        });
    }

    private void message(String text) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            if (Minecraft.getMinecraft().thePlayer != null) {
                Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentText(text));
            }
        });
    }

    static final class Offer {
        final List<RewardOption> options;

        private Offer(List<RewardOption> options) {
            this.options = options;
        }
    }

    static final class RewardOption {
        final String label;
        final String rarity;
        final String itemAsset;
        final BufferedImage itemIcon;
        final String housingBackgroundAsset;
        final BufferedImage housingBackground;
        final String gameAsset;
        final BufferedImage gameIcon;

        private RewardOption(String label, String rarity, String itemAsset, BufferedImage itemIcon,
                String housingBackgroundAsset, BufferedImage housingBackground, String gameAsset,
                BufferedImage gameIcon) {
            this.label = label;
            this.rarity = rarity;
            this.itemAsset = itemAsset;
            this.itemIcon = itemIcon;
            this.housingBackgroundAsset = housingBackgroundAsset;
            this.housingBackground = housingBackground;
            this.gameAsset = gameAsset;
            this.gameIcon = gameIcon;
        }
    }

    private static final class RequestContext {
        private final String rewardId;
        private final String csrf;
        private final String cookies;
        private final int activeAd;

        private RequestContext(String rewardId, String csrf, String cookies, int activeAd) {
            this.rewardId = rewardId;
            this.csrf = csrf;
            this.cookies = cookies;
            this.activeAd = activeAd;
        }
    }

    private static final class LoadedOffer {
        private final Offer offer;
        private final RequestContext context;

        private LoadedOffer(Offer offer, RequestContext context) {
            this.offer = offer;
            this.context = context;
        }
    }
}
