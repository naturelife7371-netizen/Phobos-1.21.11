package me.earth.earthhack.impl.util.thread;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.media.Media;
import net.minecraft.client.network.PlayerListEntry;
import org.apache.commons.io.IOUtils;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class LookUpUtil implements Globals
{
    private static final ModuleCache<Media> MEDIA = Caches.getModule(
        Media.class);
    private static final BiMap<String, UUID> CACHE =
            Maps.synchronizedBiMap(HashBiMap.create());
    private static final JsonParser PARSER = new JsonParser();

    public static UUID getUUIDSimple(String name)
    {
        UUID cached = CACHE.get(name);
        if (cached != null)
        {
            return cached;
        }

        if (mc.getNetworkHandler() != null)
        {
            List<PlayerListEntry> infoMap =
                    new ArrayList<>(mc.getNetworkHandler().getPlayerList());
            PlayerListEntry profile = infoMap.stream().filter(info ->
                                                info
                                                    .getProfile()
                                                    .name()
                                                    .equalsIgnoreCase(name))
                                            .findFirst()
                                            .orElse(null);
            if (profile != null)
            {
                UUID result = profile.getProfile().id();
                CACHE.forcePut(name, result);
                return result;
            }
        }

        return null;
    }

    public static UUID getUUID(String name)
    {
        String ids = requestIDs("[\"" + name + "\"]");

        if (ids == null || ids.isEmpty())
        {
            return null;
        }
        else
        {
            JsonElement element = PARSER.parse(ids);
            if (element.getAsJsonArray().size() == 0)
            {
                return null;
            }
            else
            {
                try
                {
                    String id = element
                                    .getAsJsonArray()
                                    .get(0)
                                    .getAsJsonObject()
                                    .get("id")
                                    .getAsString();
                    UUID result = fromMojangId(id);
                    CACHE.forcePut(name, result);
                    return result;
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        }

        return null;
    }

    public static String getNameSimple(UUID uuid)
    {
        String cached = CACHE.inverse().get(uuid);
        if (cached != null)
        {
            return cached;
        }

        if (mc.getNetworkHandler() != null)
        {
            List<PlayerListEntry> infoMap = new ArrayList<>(
                                        mc.getNetworkHandler().getPlayerList());
            for (PlayerListEntry info : infoMap)
            {
                GameProfile gameProfile = info.getProfile();
                if (gameProfile.id().equals(uuid))
                {
                    String name = gameProfile.name();
                    CACHE.forcePut(name, uuid);
                    return name;
                }
            }
        }

        return null;
    }

    public static String getName(UUID uuid)
    {
        String url = "https://api.mojang.com/user/profiles/"
                        + uuidToString(uuid)
                        + "/names";
        try
        {
            String name = IOUtils.toString(new URL(url),
                                           StandardCharsets.UTF_8);
            JsonArray array = PARSER.parse(name).getAsJsonArray();
            JsonObject object = array.get(array.size() - 1).getAsJsonObject();
            String result = object.get("name").getAsString();
            CACHE.forcePut(result, uuid);
            return result;
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }

        return null;
    }

    public static String requestIDs(String data)
    {
        HttpURLConnection conn = null;
        try
        {
            String query = "https://api.mojang.com/profiles/minecraft";
            URL url = new URL(query);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Content-Type",
                                    "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setRequestMethod("POST");
            try (OutputStream os = conn.getOutputStream())
            {
                os.write(data.getBytes(StandardCharsets.UTF_8));
            }

            try (InputStream in = new BufferedInputStream(conn.getInputStream()))
            {
                return convertStreamToString(in);
            }
        }
        catch (Exception e)
        {
            return null;
        }
        finally
        {
            if (conn != null)
            {
                conn.disconnect();
            }
        }
    }

    public static Map<Date, String> getNameHistory(UUID id)
    {
        Map<Date, String> result = new TreeMap<>(Collections.reverseOrder());

        try
        {
            JsonArray array = getResources(
                    new URL("https://api.mojang.com/user/profiles/"
                            + uuidToString(id)
                            + "/names"))
                    .getAsJsonArray();

            for (JsonElement element : array)
            {
                JsonObject node = element.getAsJsonObject();
                String name = node.get("name").getAsString();
                long changedAt = node.has("changedToAt")
                        ? node.get("changedToAt").getAsLong()
                        : 0;

                result.put(new Date(changedAt), name);
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

        return result;
    }

    private static JsonElement getResources(URL url) throws Exception
    {
        HttpsURLConnection connection = null;

        try
        {
            connection = (HttpsURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setDoOutput(true);
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Content-Type", "application/json");
            try (Scanner scanner = new Scanner(connection.getInputStream(),
                                               StandardCharsets.UTF_8.name()))
            {
                StringBuilder builder = new StringBuilder();
                while (scanner.hasNextLine())
                {
                    builder.append(scanner.nextLine());
                    builder.append('\n');
                }

                return PARSER.parse(builder.toString());
            }
        }
        finally
        {
            if (connection != null)
            {
                connection.disconnect();
            }
        }
    }

    public static String findNextPlayerName(String input)
    {
        if (mc.getNetworkHandler() != null)
        {
            List<PlayerListEntry> infoMap = new ArrayList<>(
                                        mc.getNetworkHandler().getPlayerList());
            PlayerListEntry profile =
                infoMap.stream()
                       .filter(info -> TextUtil.startsWith(
                               info.getProfile().name(), input))
                       .findFirst()
                       .orElse(null);

            if (profile != null)
            {
                String name = profile.getProfile().name();
                if (name != null && !MEDIA.returnIfPresent(
                    m -> m.isHidingInCommands(name), false)) {
                    return name;
                }
            }
        }

        synchronized (CACHE)
        {
            for (String str : CACHE.keySet())
            {
                if (TextUtil.startsWith(str, input) && !MEDIA.returnIfPresent(
                    m -> m.isHidingInCommands(str), false))
                {
                    return str;
                }
            }
        }

        return null;
    }

    public static String uuidToString(UUID uuid)
    {
        return uuid.toString().replace("-", "");
    }

    /** Parses the undashed UUID format returned by the Mojang API. */
    private static UUID fromMojangId(String id)
    {
        if (id.length() == 32 && !id.contains("-"))
        {
            id = id.substring(0, 8) + "-" + id.substring(8, 12)
                    + "-" + id.substring(12, 16)
                    + "-" + id.substring(16, 20)
                    + "-" + id.substring(20);
        }

        return UUID.fromString(id);
    }

    public static String convertStreamToString(InputStream is)
    {
        try (Scanner s = new Scanner(is, StandardCharsets.UTF_8.name())
                .useDelimiter("\\A"))
        {
            return s.hasNext() ? s.next() : "/";
        }
    }

}
