package advancedcrosshair;

import advancedcrosshair.http.StatusHttpServer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class AdvancedCrosshairClient implements ClientModInitializer {

    static {
        System.out.println("STATIC BLOCK EXECUTED");
    }

    @Override
    public void onInitializeClient() {

        System.out.println("ADVANCED CROSSHAIR LOADED");

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            System.out.println("REGISTERING COMMANDS");

            dispatcher.register(
                literal("start-server")
                    .executes(context -> {
                        System.out.println("START COMMAND EXECUTED");
                        StatusHttpServer.start();
                        return 1;
                    })
            );

            dispatcher.register(
                literal("stop-server")
                    .executes(context -> {
                        System.out.println("STOP COMMAND EXECUTED");
                        StatusHttpServer.stop();
                        return 1;
                    })
            );
        });
    }
}