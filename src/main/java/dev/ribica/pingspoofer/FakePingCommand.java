package dev.ribica.pingspoofer;

import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.concurrent.CompletableFuture;

public class FakePingCommand extends AbstractCommand {

    public FakePingCommand() {
        super("fakeping", "Commands to manage fake ping spoofing");

        this.addSubCommand(new SetFormulaCommand());
        this.addSubCommand(new PingSpoofTestCommand());
    }

    @Override
    protected @Nullable CompletableFuture<Void> execute(@NonNull CommandContext context) {
        context.sendMessage(Message.raw("Use /fakeping test or /fakeping setformula <new formula>"));
        return CompletableFuture.completedFuture(null);
    }


    public static class SetFormulaCommand extends AbstractCommand {
        private final RequiredArg<String> formulaArg = this.withRequiredArg("formula", "The formula with 'x' as a variable", ArgTypes.STRING);

        public SetFormulaCommand() {
            super("setformula", "Set the ping spoofing formula");
        }

        @Override @Nullable
        protected CompletableFuture<Void> execute(@NonNull CommandContext context) {
            String newFormula = context.get(formulaArg);
            var config = FakePingPlugin.get().getConfig();
            config.get().formula = newFormula;
            context.sendMessage(Message.raw("Formula updated to " + newFormula));
            return config.save();
        }
    }


    public static class PingSpoofTestCommand extends AbstractCommand {
        private final int[] DEMO_PING_VALUES = {1, 5, 10, 15, 20, 30, 40, 50, 60, 70, 80, 90, 100, 120, 140, 160, 180, 200, 250, 300, 400, 500, 750, 1000, 2000, 3000};

        protected PingSpoofTestCommand() {
            super("test", "Test the ping spoof formula on various ping values.");
        }

        @Override
        protected CompletableFuture<Void> execute(@Nonnull CommandContext context) {

            for (int ping : DEMO_PING_VALUES) {
                int calc = FakePingPlugin.get().calculate(ping);
                context.sendMessage(Message.raw("Original: " + ping + " ms -> Spoofed: " + calc + " ms."));
            }

            return CompletableFuture.completedFuture(null);
        }
    }

}
