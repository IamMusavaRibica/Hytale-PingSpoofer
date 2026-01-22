package dev.ribica.pingspoofer;

import com.fathzer.soft.javaluator.DoubleEvaluator;
import com.fathzer.soft.javaluator.StaticVariableSet;
import com.hypixel.hytale.protocol.Packet;
import com.hypixel.hytale.protocol.StringParamValue;
import com.hypixel.hytale.protocol.packets.interface_.ChatMessage;
import com.hypixel.hytale.protocol.packets.interface_.ServerMessage;
import com.hypixel.hytale.protocol.packets.interface_.UpdateServerPlayerListPing;
import com.hypixel.hytale.server.core.io.PacketHandler;
import com.hypixel.hytale.server.core.io.adapter.PacketAdapters;
import com.hypixel.hytale.server.core.io.handlers.game.GamePacketHandler;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;

import java.util.HashMap;
import java.util.UUID;

public class FakePingPlugin extends JavaPlugin {
    private static FakePingPlugin instance;
    private static final String FAKE_COMMAND = java.util.concurrent.ThreadLocalRandom.current()
             .ints(10, 'a', 'z' + 1)  // random ints in range [97..122]
             .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
             .toString();
    private final Config<PingSettings> config = this.withConfig("PingSettings", PingSettings.CODEC);

    public FakePingPlugin(JavaPluginInit init) {
        super(init);
        instance = this;
    }

    public static FakePingPlugin get() {
        return instance;
    }

    public Config<PingSettings> getConfig() {
        return config;
    }

    @Override
    protected void setup() {
        this.getCommandRegistry().registerCommand(new FakePingCommand());

        PacketAdapters.registerOutbound((PacketHandler handler0, Packet packet0) -> {
            if (packet0 instanceof UpdateServerPlayerListPing packet && packet.players != null) {
                var newMap = new HashMap<UUID, Integer>();
                packet.players.forEach((uuid, ping) -> {
                    newMap.put(uuid, calculate(ping));
                });
                packet.players = newMap;
            }
            if (packet0 instanceof ServerMessage packet
                    && packet.message != null
                    && packet.message.params != null
            ) {
                var msg = packet.message;
                var param = msg.params.get("cmd");
                if ("server.modules.command.notFound".equals(msg.messageId)
                        && param instanceof StringParamValue strParam
                        && FAKE_COMMAND.equals(strParam.value)) {
                    strParam.value = "fakeping";
                }
            }
        });

        PacketAdapters.registerInbound((PacketHandler handler0, Packet packet0) -> {
            if (packet0 instanceof ChatMessage packet && packet.message != null) {
                var gph = (GamePacketHandler) handler0;

                if (packet.message.startsWith("/fakeping")) {

                    boolean hasPerm = PermissionsModule.get().hasPermission(gph.getPlayerRef().getUuid(), "dev.ribica.pingspoofer.command.fakeping");
//                    getLogger().atInfo().log("has perm: " + hasPerm);
                    if (!hasPerm)
                        packet.message = "/" + FAKE_COMMAND;  // Prevent "you don't have permission" message
                }
            }
        });
    }

    public int calculate(int ping) {
        var variables = new StaticVariableSet<Double>();
        variables.set("x", (double) ping);

        try {
            double temp = new DoubleEvaluator().evaluate(config.get().formula, variables);
            temp = Math.clamp(temp, 0.1f, 2147483647.0);
            return Math.round((float) temp);
        } catch (IllegalArgumentException exc) {
            getLogger().atSevere().withCause(exc).log("Invalid formula! Please fix it using /fakeping setformula <new formula>");
            return ping;
        }
    }

}
