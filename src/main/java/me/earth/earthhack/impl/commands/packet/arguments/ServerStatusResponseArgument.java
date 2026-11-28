package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.commands.packet.util.DummyServerStatusResponse;
import net.minecraft.client.network.ServerInfo;

public class ServerStatusResponseArgument
        extends AbstractArgument<ServerInfo>
{
    public ServerStatusResponseArgument()
    {
        super(ServerInfo.class);
    }

    @Override
    public ServerInfo fromString(String argument)
            throws ArgParseException
    {
        return new DummyServerStatusResponse();
    }

}
