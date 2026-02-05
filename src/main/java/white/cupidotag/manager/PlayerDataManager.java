package white.cupidotag.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {

    private static PlayerDataManager instance;

    private static final int MAX_LIVES = 5;
    private final Map<UUID, Integer> playerLives = new HashMap<>();

    private PlayerDataManager() {}

    public static PlayerDataManager getInstance() {
        if (instance == null) {
            instance = new PlayerDataManager();
        }
        return instance;
    }

    public int getLives(UUID uuid) {
        return playerLives.getOrDefault(uuid, MAX_LIVES);
    }

    public void setLives(UUID uuid, int lives) {
        playerLives.put(uuid, Math.max(0, Math.min(lives, MAX_LIVES)));
    }

    public void resetPlayer(UUID uuid) {
        playerLives.put(uuid, MAX_LIVES);
    }

    public void reset() {
        playerLives.clear();
    }

    public int getMaxLives() {
        return MAX_LIVES;
    }
}