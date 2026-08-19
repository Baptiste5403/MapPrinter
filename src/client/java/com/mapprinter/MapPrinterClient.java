package com.mapprinter;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.File;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MapPrinterClient implements ClientModInitializer {
        public static final Logger LOGGER = LoggerFactory.getLogger("mapprinter");

        private final GridRenderer gridRenderer = new GridRenderer();
        private final PrintManager printManager = new PrintManager();

        @Override
        public void onInitializeClient() {
                LOGGER.info("MapPrinter mod has been initialized!");

                File localDir = FabricLoader.getInstance().getGameDir().resolve("mapprinter").toFile();
                if (!localDir.exists())
                        localDir.mkdirs();

                // Interception des erreurs de position non chargée envoyées par le serveur
                ClientReceiveMessageEvents.ALLOW_GAME.register(
                                (message, overlay) -> {
                                        if (message != null && printManager.handleChatError(message)) {
                                                return false;
                                        }
                                        return true;
                                });

                // Gestion du tick client
                ClientTickEvents.END_CLIENT_TICK.register(
                                client -> {
                                        gridRenderer.handleTick(client);
                                        printManager.handleTick(client);
                                });

                // Enregistrement de la commande /mapprinter
                ClientCommandRegistrationCallback.EVENT.register(
                                (dispatcher, registryAccess) -> {
                                        dispatcher.register(
                                                        ClientCommandManager.literal("mapprinter")
                                                                        .requires(source -> {
                                                                                if (source.getClient().player == null
                                                                                                || source.getClient().player.connection == null)
                                                                                        return false;
                                                                                var cmds = source
                                                                                                .getClient().player.connection
                                                                                                .getCommands();
                                                                                return cmds != null && (cmds.getRoot()
                                                                                                .getChild("fill") != null
                                                                                                || cmds.getRoot()
                                                                                                                .getChild("setblock") != null);
                                                                        })
                                                                        .then(
                                                                                        ClientCommandManager.argument(
                                                                                                        "type",
                                                                                                        StringArgumentType
                                                                                                                        .word())
                                                                                                        .suggests(
                                                                                                                        (context, builder) -> {
                                                                                                                                builder.suggest("local");
                                                                                                                                builder.suggest("url");
                                                                                                                                return builder.buildFuture();
                                                                                                                        })
                                                                                                        .then(
                                                                                                                        ClientCommandManager
                                                                                                                                        .argument("source",
                                                                                                                                                        StringArgumentType
                                                                                                                                                                        .string())
                                                                                                                                        .then(ClientCommandManager
                                                                                                                                                        .argument("width",
                                                                                                                                                                        IntegerArgumentType
                                                                                                                                                                                        .integer(1, 5))
                                                                                                                                                        .then(
                                                                                                                                                                        ClientCommandManager
                                                                                                                                                                                        .argument(
                                                                                                                                                                                                        "height",
                                                                                                                                                                                                        IntegerArgumentType
                                                                                                                                                                                                                        .integer(1, 5))
                                                                                                                                                                                        .executes(
                                                                                                                                                                                                        context -> {
                                                                                                                                                                                                                String type = StringArgumentType
                                                                                                                                                                                                                                .getString(
                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                "type");
                                                                                                                                                                                                                String source = StringArgumentType
                                                                                                                                                                                                                                .getString(
                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                "source");
                                                                                                                                                                                                                int width = IntegerArgumentType
                                                                                                                                                                                                                                .getInteger(
                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                "width");
                                                                                                                                                                                                                int height = IntegerArgumentType
                                                                                                                                                                                                                                .getInteger(
                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                "height");
                                                                                                                                                                                                                printManager
                                                                                                                                                                                                                                .processImageCommand(
                                                                                                                                                                                                                                                type,
                                                                                                                                                                                                                                                source,
                                                                                                                                                                                                                                                width,
                                                                                                                                                                                                                                                height,
                                                                                                                                                                                                                                                20);
                                                                                                                                                                                                                return 1;
                                                                                                                                                                                                        })
                                                                                                                                                                                        .then(
                                                                                                                                                                                                        ClientCommandManager
                                                                                                                                                                                                                        .argument(
                                                                                                                                                                                                                                        "tick",
                                                                                                                                                                                                                                        IntegerArgumentType
                                                                                                                                                                                                                                                        .integer(
                                                                                                                                                                                                                                                                        1))
                                                                                                                                                                                                                        .executes(
                                                                                                                                                                                                                                        context -> {
                                                                                                                                                                                                                                                String type = StringArgumentType
                                                                                                                                                                                                                                                                .getString(
                                                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                                                "type");
                                                                                                                                                                                                                                                String source = StringArgumentType
                                                                                                                                                                                                                                                                .getString(
                                                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                                                "source");
                                                                                                                                                                                                                                                int width = IntegerArgumentType
                                                                                                                                                                                                                                                                .getInteger(
                                                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                                                "width");
                                                                                                                                                                                                                                                int height = IntegerArgumentType
                                                                                                                                                                                                                                                                .getInteger(
                                                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                                                "height");
                                                                                                                                                                                                                                                int tick = IntegerArgumentType
                                                                                                                                                                                                                                                                .getInteger(
                                                                                                                                                                                                                                                                                context,
                                                                                                                                                                                                                                                                                "tick");
                                                                                                                                                                                                                                                printManager
                                                                                                                                                                                                                                                                .processImageCommand(
                                                                                                                                                                                                                                                                                type,
                                                                                                                                                                                                                                                                                source,
                                                                                                                                                                                                                                                                                width,
                                                                                                                                                                                                                                                                                height,
                                                                                                                                                                                                                                                                                tick);
                                                                                                                                                                                                                                                return 1;
                                                                                                                                                                                                                                        })))))));
                                });
        }
}