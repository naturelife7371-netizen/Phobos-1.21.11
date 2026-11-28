package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class PbResourcePackListener
    extends EventListener<PacketEvent.Receive<ResourcePackSendS2CPacket>>
    implements Globals {
    public PbResourcePackListener() {
        super(PacketEvent.Receive.class, Integer.MAX_VALUE, ResourcePackSendS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ResourcePackSendS2CPacket> event) {
        ClientPlayNetworkHandler client = mc.getNetworkHandler();
        if (client != null) {
            ResourcePackSendS2CPacket packet = event.getPacket();
            event.setPingBypassCancelled(onPacket(packet, client));
            event.setCancelled(true);
        }
    }

    private boolean onPacket(ResourcePackSendS2CPacket packetIn, ClientPlayNetworkHandler client) {
        String s = packetIn.url();
        if (this.validateResourcePackUrl(s, client, packetIn.id()))
        {
            if (!PingBypass.CONFIG.validateResourcePacksFurther())
            {
                return false;
            }

            if (s.startsWith("level://"))
            {
                try
                {
                    String s2 = URLDecoder.decode(s.substring("level://".length()), StandardCharsets.UTF_8.toString());
                    File file1 = new File(mc.runDirectory, "saves");
                    File file2 = new File(file1, s2);

                    if (file2.isFile())
                    {
                        return false;
                    }
                }
                catch (UnsupportedEncodingException ignored)
                {

                }

                client.sendPacket(new ResourcePackStatusC2SPacket(packetIn.id(), ResourcePackStatusC2SPacket.Status.FAILED_DOWNLOAD));
                return true;
            }
            else
            {
                ServerInfo serverdata = mc.getCurrentServerEntry();
                if (serverdata != null && serverdata.getResourcePackPolicy() == ServerInfo.ResourcePackPolicy.DISABLED)
                {
                    client.sendPacket(new ResourcePackStatusC2SPacket(packetIn.id(), ResourcePackStatusC2SPacket.Status.DECLINED));
                    return true;
                }
            }

            return false;
        }

        return true;
    }

    private boolean validateResourcePackUrl(String url, ClientPlayNetworkHandler client,
                                            java.util.UUID id)
    {
        try
        {
            URI uri = new URI(url);
            String s = uri.getScheme();
            boolean flag = "level".equals(s);

            if (!"http".equals(s) && !"https".equals(s) && !flag)
            {
                throw new URISyntaxException(url, "Wrong protocol");
            }
            else if (!flag || !url.contains("..") && url.endsWith("/resources.zip"))
            {
                return true;
            }
            else
            {
                throw new URISyntaxException(url, "Invalid levelstorage resourcepack path");
            }
        }
        catch (URISyntaxException var5)
        {
            client.sendPacket(new ResourcePackStatusC2SPacket(id, ResourcePackStatusC2SPacket.Status.FAILED_DOWNLOAD));
            return false;
        }
    }

}
