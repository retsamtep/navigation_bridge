package net.runelite.navigation;

import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginState;
import javax.inject.Inject;

@Plugin(name = "Navigation Bridge", thumbnail = "", id = "navigation_bridge")
public class NavigationBridgePlugin extends Plugin {
    @Inject
    private GameStateManager stateManager;

    @Override
    public void onStart() throws Exception {
        NavigationWebServer.start(stateManager);
        
        // Start a simple thread to update state every 500ms
        Thread updateThread = new Thread(() -> {
            while (true) {
                stateManager.updateState();
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        updateThread.setDaemon(true);
        updateThread.start();
    }

    @Override
    public void onStop() throws Exception {
        // Logic to shut down server
    }
}
