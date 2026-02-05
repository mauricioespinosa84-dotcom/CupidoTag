package white.cupidotag.game;

import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import white.cupidotag.manager.PlayerDataManager;

import java.util.*;

public class GameManager {

    private static GameManager instance;

    private GameZone zone;
    private GameState state = GameState.WAITING;

    private final Set<UUID> players = new HashSet<>();
    private final Map<UUID, Long> respawnTime = new HashMap<>();
    private final Map<UUID, Long> invulnerabilityTime = new HashMap<>();

    private int gameTimer = 0; // 0 = sin límite
    private int currentTime = 0;
    private int tickCounter = 0;

    private static final int RESPAWN_DELAY = 100; // 5 segundos
    private static final int INVULNERABILITY_DURATION = 60; // 3 segundos

    private GameManager() {
        zone = new GameZone();
    }

    public static GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    public GameZone getZone() {
        return zone;
    }

    public void setGameTimer(int seconds) {
        this.gameTimer = seconds * 20; // Convertir a ticks
    }

    public int getGameTimer() {
        return gameTimer / 20;
    }

    public void addPlayer(ServerPlayerEntity player) {
        players.add(player.getUuid());
        PlayerDataManager.getInstance().resetPlayer(player.getUuid());
    }

    public void removePlayer(UUID uuid) {
        players.remove(uuid);
        respawnTime.remove(uuid);
        invulnerabilityTime.remove(uuid);
    }

    public boolean isPlayerInGame(UUID uuid) {
        return players.contains(uuid) && state == GameState.PLAYING;
    }

    public boolean isPlayerInvulnerable(UUID uuid) {
        if (!invulnerabilityTime.containsKey(uuid)) return false;
        return invulnerabilityTime.get(uuid) > 0;
    }

    public void startGame(MinecraftServer server) {
        if (!zone.isValid()) return;
        if (players.isEmpty()) return;

        state = GameState.PLAYING;
        currentTime = gameTimer;
        respawnTime.clear();
        invulnerabilityTime.clear();

        // Dar arcos vanilla a todos los jugadores
        for (UUID uuid : players) {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
            if (player != null) {
                player.changeGameMode(GameMode.ADVENTURE);
                player.getInventory().clear();

                // Dar arco vanilla con infinito (no consume flechas)
                ItemStack bow = new ItemStack(Items.BOW);

                // Obtener el encantamiento Infinity del registro
                server.getRegistryManager()
                        .get(net.minecraft.registry.RegistryKeys.ENCHANTMENT)
                        .getEntry(Enchantments.INFINITY)
                        .ifPresent(enchantment -> bow.addEnchantment(enchantment, 1));

                player.giveItemStack(bow);

                // Dar una flecha para que funcione con infinito
                player.giveItemStack(new ItemStack(Items.ARROW));

                PlayerDataManager.getInstance().resetPlayer(uuid);
            }
        }

        server.getPlayerManager().broadcast(Text.literal("§c♥ CupidoTag started! ♥"), false);
    }

    public void stopGame(MinecraftServer server) {
        state = GameState.ENDED;

        // Restaurar jugadores
        for (UUID uuid : players) {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
            if (player != null) {
                player.changeGameMode(GameMode.SURVIVAL);
                player.getInventory().clear();
                player.clearStatusEffects();
            }
        }

        state = GameState.WAITING;
        currentTime = 0;
    }

    public void onPlayerHit(ServerPlayerEntity attacker, ServerPlayerEntity victim) {
        if (state != GameState.PLAYING) return;
        if (!players.contains(victim.getUuid())) return;

        // Verificar invulnerabilidad
        if (isPlayerInvulnerable(victim.getUuid())) return;

        PlayerDataManager manager = PlayerDataManager.getInstance();

        // Reducir vida
        int lives = manager.getLives(victim.getUuid());
        manager.setLives(victim.getUuid(), lives - 1);

        if (lives - 1 <= 0) {
            // Jugador eliminado
            victim.changeGameMode(GameMode.SPECTATOR);
            attacker.getServer().getPlayerManager().broadcast(
                    Text.literal("§c" + victim.getName().getString() + " has been eliminated!"),
                    false
            );

            players.remove(victim.getUuid());
            checkGameEnd(attacker.getServer());
        } else {
            // Poner en espectador temporalmente
            victim.changeGameMode(GameMode.SPECTATOR);
            respawnTime.put(victim.getUuid(), (long) RESPAWN_DELAY);

            victim.sendMessage(
                    Text.literal("§eYou have " + (lives - 1) + " lives left!"),
                    true
            );
        }
    }

    public void tick(MinecraftServer server) {
        if (state != GameState.PLAYING) return;

        tickCounter++;

        // Timer del juego
        if (gameTimer > 0 && tickCounter >= 20) {
            tickCounter = 0;
            currentTime--;

            if (currentTime <= 0) {
                endGameByTimer(server);
                return;
            }

            // Mostrar timer cada 10 segundos
            if (currentTime % 200 == 0) {
                int seconds = currentTime / 20;
                server.getPlayerManager().broadcast(
                        Text.literal("§eTime remaining: " + seconds + "s"),
                        true
                );
            }
        }

        // Manejar respawns
        for (UUID uuid : new HashSet<>(respawnTime.keySet())) {
            long time = respawnTime.get(uuid);

            if (time <= 0) {
                respawnPlayer(server, uuid);
                respawnTime.remove(uuid);
            } else {
                respawnTime.put(uuid, time - 1);
            }
        }

        // Manejar invulnerabilidad
        for (UUID uuid : new HashSet<>(invulnerabilityTime.keySet())) {
            long time = invulnerabilityTime.get(uuid);

            if (time <= 0) {
                invulnerabilityTime.remove(uuid);
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
                if (player != null) {
                    player.removeStatusEffect(StatusEffects.GLOWING);
                }
            } else {
                invulnerabilityTime.put(uuid, time - 1);
            }
        }
    }

    private void respawnPlayer(MinecraftServer server, UUID uuid) {
        ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
        if (player == null) return;

        BlockPos spawnPos = zone.getRandomPosition();
        if (spawnPos == null) return;

        player.changeGameMode(GameMode.ADVENTURE);
        player.teleport(
                player.getServerWorld(),
                spawnPos.getX() + 0.5,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5,
                player.getYaw(),
                player.getPitch()
        );

        // Dar invulnerabilidad con glowing
        invulnerabilityTime.put(uuid, (long) INVULNERABILITY_DURATION);
        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.GLOWING,
                INVULNERABILITY_DURATION,
                0,
                false,
                false
        ));

        player.sendMessage(Text.literal("§aYou are invulnerable for 3 seconds!"), true);
    }

    private void checkGameEnd(MinecraftServer server) {
        int alivePlayers = 0;
        ServerPlayerEntity winner = null;

        for (UUID uuid : players) {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
            if (player != null) {
                alivePlayers++;
                winner = player;
            }
        }

        if (alivePlayers <= 1) {
            if (winner != null) {
                server.getPlayerManager().broadcast(
                        Text.literal("§6★ " + winner.getName().getString() + " wins! ★"),
                        false
                );
            }
            stopGame(server);
        }
    }

    private void endGameByTimer(MinecraftServer server) {
        ServerPlayerEntity winner = null;
        int maxLives = 0;

        for (UUID uuid : players) {
            int lives = PlayerDataManager.getInstance().getLives(uuid);
            if (lives > maxLives) {
                maxLives = lives;
                winner = server.getPlayerManager().getPlayer(uuid);
            }
        }

        if (winner != null) {
            server.getPlayerManager().broadcast(
                    Text.literal("§6★ Time's up! " + winner.getName().getString() + " wins with " + maxLives + " lives! ★"),
                    false
            );
        }

        stopGame(server);
    }

    public void teleportAllToZone(MinecraftServer server) {
        if (!zone.isValid()) return;

        for (UUID uuid : players) {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(uuid);
            if (player != null) {
                BlockPos pos = zone.getRandomPosition();
                if (pos != null) {
                    player.teleport(
                            player.getServerWorld(),
                            pos.getX() + 0.5,
                            pos.getY(),
                            pos.getZ() + 0.5,
                            player.getYaw(),
                            player.getPitch()
                    );
                }
            }
        }
    }

    public GameState getState() {
        return state;
    }

    public Set<UUID> getPlayers() {
        return players;
    }

    public int getAlivePlayers() {
        return players.size();
    }

    public void reset() {
        state = GameState.WAITING;
        players.clear();
        respawnTime.clear();
        invulnerabilityTime.clear();
        currentTime = 0;
        tickCounter = 0;
    }
}