package net.runelite.navigation;

import java.util.List;
import java.util.Map;

public class GameState {
    public PlayerState player;
    public List<ObjectData> objects;
    public List<TileData> walkableTiles;
    public String timestamp;

    public static class PlayerState {
        public int x, y, z;
        public int facing;
        public int hp, maxHp;
        public int prayer;
        public boolean inCombat;
        public List<ItemData> inventory;
    }

    public static class ObjectData {
        public String id;
        public String type; // NPC, Item, Door, Sign, Teleport
        public String name;
        public int x, y, z;
        public boolean isWalkable;
        public boolean isInteractable;
        public String interactionType; // Talk, Use, Attack, Deposit, Teleport
        public int threatLevel;
    }

    public static class TileData {
        public int x, y;
        public boolean isWalkable;
    }

    public static class ItemData {
        public String id;
        public String name;
        public int quantity;
    }
}
