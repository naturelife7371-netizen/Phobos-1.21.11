package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.commands.packet.util.DummyServerStatusResponse;
import me.earth.earthhack.impl.util.network.ServerUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.server.ServerMetadata;
import net.minecraft.text.Text;

import java.util.Base64;
import java.util.Collections;
import java.util.Optional;

public class ServerInfo implements Globals {
    public ServerMetadata getResponse() {
        String icon = DummyServerStatusResponse.FAVICON;
        int comma = icon.indexOf(',');
        byte[] iconBytes = Base64.getMimeDecoder()
            .decode(icon.substring(comma + 1));
        return new ServerMetadata(
            Text.literal(getMotD()),
            Optional.of(new ServerMetadata.Players(
                1, PingBypass.getPlayerCount(), Collections.emptyList())),
            Optional.of(new ServerMetadata.Version("1.12.2", 340)),
            Optional.of(new ServerMetadata.Favicon(iconBytes)),
            false);
    }

    public String getMotD() {
        if (mc.isInSingleplayer()) {
            return TextColor.LIGHT_PURPLE + "SinglePlayer";
        }

        net.minecraft.client.network.ServerInfo data = mc.getCurrentServerEntry();
        // mc.world check is necessary, cause server data could not have been
        // set back to null.
        if (data == null || mc.world == null) {
            return TextColor.RED + "Not connected";
        }

        int ping = ServerUtil.getPingNoPingSpoof();
        int pos;
        if (PingBypass.QUEUE.isOn2b2t()
            && (pos = PingBypass.QUEUE.getPosition()) != -1) {
            return TextColor.GREEN + "2b2t.org" + TextColor.GRAY + ", "
                + TextColor.GOLD + "Queue: " + TextColor.BOLD
                + pos + TextColor.RESET + TextColor.GRAY + ", "
                + TextColor.WHITE + "Ping" + TextColor.GRAY
                + ": " + getPingColor(ping) + TextColor.BOLD + ping;
        }

        return TextColor.GREEN + data.address
            + TextColor.GRAY + ", " + TextColor.WHITE + "Ping"
            + TextColor.GRAY + ": "
            + getPingColor(ping)
            + TextColor.BOLD
            + ping;
    }

    public static String getPingColor(int ping) {
        return ping <= 0
            ? TextColor.WHITE
            : ping <= 25
                ? TextColor.GREEN
                : ping <= 50
                    ? TextColor.YELLOW
                    : ping <= 100
                        ? TextColor.GOLD
                        : TextColor.RED;
    }

}
