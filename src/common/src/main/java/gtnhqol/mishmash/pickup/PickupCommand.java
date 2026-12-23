package gtnhqol.mishmash.pickup;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.List;
import java.util.Locale;
//#if >=26.4
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
//#else
import com.mojang.brigadier.arguments.StringArgumentType;
//#endif
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/** {@code /pickupinv [on|off|server]}, for every player. */
public final class PickupCommand {

    /** Its name is what the command help shows. */
    private static final String ARGUMENT = "on|off|server";

    private static final List<String> SUGGESTED = List.of("on", "off", "server");

    private PickupCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // the whole rest of the line, so that a wrong word gets the usage line and not the game's syntax error
        dispatcher.register(Commands.literal("pickupinv")
                .executes(context -> run(context, null))
                .then(Commands.argument(ARGUMENT,
                        //#if >=26.4
                        StringArgument.greedyString())
                        //#else
                        StringArgumentType.greedyString())
                        //#endif
                        .suggests(suggestions())
                        .executes(context -> run(context,
                                //#if >=26.4
                                StringArgument.getString(context, ARGUMENT)))));
                                //#else
                                StringArgumentType.getString(context, ARGUMENT)))));
                                //#endif
    }

    private static SuggestionProvider<CommandSourceStack> suggestions() {
        //#if >=26.4
        // 26.4 sends the command tree through its own types and refuses a plain provider.
        SuggestionProvider<CommandSourceStack> words = ((ServerOnlyCustomSuggestion) (server, context, builder) -> {
        //#else
        SuggestionProvider<CommandSourceStack> words = (context, builder) -> {
        //#endif
            String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
            for (String word : SUGGESTED) {
                if (word.startsWith(typed)) builder.suggest(word);
            }
            return builder.buildFuture();
        //#if >=26.4
        }).toBrigadier();
        //#else
        };
        //#endif
        return words;
    }

    private static int run(CommandContext<CommandSourceStack> context, String rest) throws CommandSyntaxException {
        String first = null;
        if (rest != null && !rest.isBlank()) first = rest.trim().split("\\s+")[0];
        PickupServer.command(context.getSource().getPlayerOrException(), first);
        return 1;
    }
}
