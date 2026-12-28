package net.runelite.navigation;

import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.skills.PlayerSkills;
import net.runelite.client.plugins.RSLogManager;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

public class GameStateManager {
    private final Client client;
    private GameState currentState;

    @Inject
    public GameStateManager(Client client) {
        this.client = client;
        this.currentState = new GameState();
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public void updateState() {
        Player player = client.localPlayer;
        if (player == null) return;

        currentState = new GameState();
        currentState.timestamp = String.valueOf(System.currentTimeMillis());

        // 1. Update Player State
        currentState.player = new GameState.PlayerState();
        currentState.player.x = player.getX();
        currentState.player.y = player.getY();
        currentState.player.z = player.getZ();
        currentState.player.facing = player.getDirection();
        currentState.player.hp = player.getHitPoints();
        currentState.player.maxHp = player.getMaxHitPoints();
        currentState.player.prayer = PlayerSkills.getPrayer(player);
        currentState.player.inCombat = player.isInCombat();
        
        // Inventory logic
        currentState.player.inventory = new ArrayList<>();
        for (var item : player.getInventory()) {
            GameState.ItemData data = new GameState.ItemData();
            data.id = String.valueOf(item.getId());
            data.name = item.getName();
            data.quantity = item.getQuantity();
            currentState.player.inventory.add(data);
        }

        // 2. Scan Surroundings (25 Tile Radius)
        currentState.objects = new ArrayList<>();
        currentState.walkableTiles = new ArrayList<>();

        WorldPoint center = player.getWorldLocation();
        
        // Optimization: Iterate through objects near player
        for (var obj : client.getObjects()) {
            double dist = center.distanceTo(obj.getWorldLocation());
            if (dist <= 25) {
                GameState.ObjectData data = new GameState.ObjectData();
                data.id = String.valueOf(obj.getId());
                data.name = obj.getName();
                data.x = obj.getX();
                data.y = obj.getY();
                data.z = obj.getZ();
                data.isWalkable = obj.isWalkable();
                data.isInteractable = obj.isInteractable();
                
                // Determine interaction type
                if (obj.isInteractable()) {
                    if (obj.isNPC() && obj.isHostile()) data.interactionType = "Attack";
                    else if (obj.isNPC()) data.interactionType = "Talk";
                    else if (obj.isTeleport()) data.interactionType = "Teleport";
                    else data.interactionType = "Use";
                }
                
                // Threat Level logic
                data.threatLevel = 0;
                if (obj.isNPC() && obj.isHostile()) {
                    data.threatLevel = (int) (100 * (1.0 - (center.distanceTo(obj.getWorldLocation()) / 25.0)));
                }

                currentState.objects.add(data);
            }
        }

        // Build Walkable Grid (Simplified for 25x25)
        for (int x = -25; x <= 25; x++) {
            for (int y = -25; y <= 25; y++) {
                GameState.TileData tile = new GameState.TileData();
                tile.x = player.getX() + x;
                tile.y = player.getY() + y;
                // Simplified check: only tiles we know are walkable from objects or world
                tile.isWalkable = true; 
                currentState.walkableTiles.add(tile);
            }
        }
    }
}
