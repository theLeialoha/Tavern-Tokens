package dev.leialoha.mods.taverntokens.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.leialoha.mods.taverntokens.networking.PacketHandler;
import dev.leialoha.mods.taverntokens.utils.PlatformHook;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class TavernTokenCommands {
    
    static final PlatformHook HOOK = PlatformHook.get();

    public static <S extends SharedSuggestionProvider> void register(CommandDispatcher<S> commandDispatcher, CommandBuildContext buildContext) {
        LiteralArgumentBuilder<S> baseArgumentBuilder = HOOK.clientCommandLiteral("tavern");


        baseArgumentBuilder.then(registerCosmeticCommands());

        // Opens wallet screen
        baseArgumentBuilder.then(HOOK.<S>clientCommandLiteral("open").executes(context -> {
            PacketHandler.requestWallet();
            HOOK.sendFeedback(context, Component.translatable("commands.tavern.walletOpened"));
            return 1;
        }));

        // **🎟️ Tavern Tokens & Cosmetics**
        // * `/tavern open` - Opens the Tavern UI for token redemption and cosmetic browsing.
        // * `/tavern tokens view` - Displays the player's current tavern token balance.
        // * `/tavern redeem <cosmetic_id>` - Redeems a cosmetic using tavern tokens.
        // * `/tavern cosmetics list [type]` - Lists available cosmetics, optionally filtered by type.
        // * `/tavern equip <cosmetic_id>` - Equips a previously unlocked cosmetic.
        // * `/tavern support perks` - Shows supporter perks available for claim.

        // **🔐 Account Linking & Authentication**
        // * `/account link` - Starts the (re)authentication process with the external account system.
        // * `/account status` - Displays current link status between the player and web account.
        // * `/account unlink confirm` - Unlinks the current player from their external account.
        // * `/account opt-in` - Opts the player into linked services and cross-server features.

        // **🌐 Web/API Integration**
        // * `/web ping` - Tests connectivity to the backend or external API service.
        // * `/web request <endpoint> [args...]` - Sends a manual web request (for dev/admin use).
        // * `/web sync` - Triggers a manual sync of player data with the web API.

        // **🛠️ Admin & Utility**
        // * `/tavern give <player> <amount>` - Grants tavern tokens to a specific player.
        // * `/tavern reset <player>` - Resets a player's tokens and cosmetics to default.
        // * `/cosmetic grant <player> <cosmetic_id>` - Grants a cosmetic directly to a player.

        commandDispatcher.register(baseArgumentBuilder);
    }

    private static <S extends SharedSuggestionProvider> ArgumentBuilder<S, ?> registerCosmeticCommands() {
        LiteralArgumentBuilder<S> cosmeticsArgumentBuilder = HOOK.<S>clientCommandLiteral("cosmetics");

        // Redeem cosmetics
        cosmeticsArgumentBuilder.then(
            HOOK.<S>clientCommandLiteral("redeem").then(
                HOOK.<S>clientCommandLiteral("available").executes(context -> {
                    return 1;
                })
            ).then(
                HOOK.<S, String>clientCommandArgument("cosmetic", StringArgumentType.string()).executes(context -> {
                    return 1;
                })
            )
        );

        cosmeticsArgumentBuilder.then(
            HOOK.<S>clientCommandLiteral("list").executes(context -> {
                return 1;
            }).then(
                HOOK.<S>clientCommandLiteral("equipped").executes(context -> {
                    return 1;
                })
            ).then(
                HOOK.<S>clientCommandLiteral("available").executes(context -> {
                    return 1;
                })
            )
        );
        
        return cosmeticsArgumentBuilder;
    }

}
