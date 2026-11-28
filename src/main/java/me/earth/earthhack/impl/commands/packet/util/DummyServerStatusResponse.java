package me.earth.earthhack.impl.commands.packet.util;

import net.minecraft.client.network.ServerInfo;
import net.minecraft.server.ServerMetadata;
import net.minecraft.text.Text;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

public class DummyServerStatusResponse
        extends ServerInfo implements Dummy
{
    public static final String FAVICON =
            "data:image/png;base64," +
        "iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAIAA" +
            "AAlC+aJAAABhUlEQVR42u3WMUgCUQDG8bc0OFhk\n" +
        "UBE1KRFZg9LgIMUFBi2JSSlUQyY0VBiElFs0" +
            "OAlNDQWFYUMFQVDU0BBtNoQRjVFLQdAS1NB2bR+v\n" +
        "4eCuw3wX38dvetyd93cQRcbEbo9mQD5//9wD" +
            "q+f6dT2YuddoggEM+IOAu/0oCGnyh8nnun4AwmBy\n" +
        "gNEzGcAAVQLKOxE4yQ/Bc2UFrooTIL/E2+sG" +
            "VM5moVxMwP15GuRzBjBAlYAfN1R5lt+HAQxgAAMY\n" +
        "ULMA3WCGf+BMXM8ABjgpgL9CDGAAAxjg/ACr" +
            "6+9uADsv2uXzwFg0DNX+ghjAALt7OZwEO8/JpkJQ\n" +
        "yA4AAxigesBCzA8JzQtm7u0LtMNyOgRBrwcY" +
            "wADVA+TdbMbBzPXTI35YmwuDqNUYwACbS2o+yIz2\n" +
        "gHxNsLcNCrkIdDS5gAEMcGqAvNhgJxzvTsHq" +
            "kgatzW4Qqo0BDPjF3K46KOU0eLxchK+PLUiNB4AB\n" +
        "DPgPAS2NLngoJeE0PwxPF/OwvR4HBjBAkYBv" +
            "eo6/J887s58AAAAASUVORK5CYII=";

    public DummyServerStatusResponse()
    {
        super("Dummy-Server", "dummy.invalid", ServerType.OTHER);
        this.playerCountLabel = Text.literal("0/0");
        this.label = Text.literal("This is a dummy server!");
        this.players = new ServerMetadata.Players(0, 0, Collections.emptyList());
        this.ping = 0L;
        this.protocolVersion = 340;
        this.version = Text.literal("1.12.2");
        this.playerListSummary = Collections.emptyList();
        this.setFavicon(FAVICON.getBytes(StandardCharsets.UTF_8));
    }
}
