package white.cupidotag.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import white.cupidotag.game.GameManager;
import white.cupidotag.game.GameZone;
import white.cupidotag.manager.PlayerDataManager;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class CupidoCommand {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("cupidotag")
                    .requires(source -> source.hasPermissionLevel(2))

                    .then(literal("zone")
                            .then(argument("pos1", BlockPosArgumentType.blockPos())
                                    .then(argument("pos2", BlockPosArgumentType.blockPos())
                                            .executes(CupidoCommand::setZone))))

                    .then(literal("add")
                            .then(argument("player", EntityArgumentType.player())
                                    .executes(CupidoCommand::addPlayer)))

                    .then(literal("remove")
                            .then(argument("player", EntityArgumentType.player())
                                    .executes(CupidoCommand::removePlayer)))

                    .then(literal("timer")
                            .then(argument("seconds", IntegerArgumentType.integer(0, 3600))
                                    .executes(CupidoCommand::setTimer)))

                    .then(literal("start")
                            .executes(CupidoCommand::startGame))

                    .then(literal("stop")
                            .executes(CupidoCommand::stopGame))

                    .then(literal("tp")
                            .executes(CupidoCommand::teleportAll))

                    .then(literal("give")
                            .then(literal("cupid_bow")
                                    .executes(CupidoCommand::giveBow)))

                    .then(literal("status")
                            .executes(CupidoCommand::showStatus))

                    .then(literal("reset")
                            .executes(CupidoCommand::resetGame))
            );
        });
    }

    private static int setZone(CommandContext<ServerCommandSource> ctx) {
        BlockPos pos1 = BlockPosArgumentType.getBlockPos(ctx, "pos1");
        BlockPos pos2 = BlockPosArgumentType.getBlockPos(ctx, "pos2");

        GameZone zone = GameManager.getInstance().getZone();
        zone.setPos1(pos1);
        zone.setPos2(pos2);

        ctx.getSource().sendFeedback(() -> Text.literal(
                "§aZone set: " + pos1.toShortString() + " to " + pos2.toShortString()
        ), false);

        return 1;
    }

    private static int addPlayer(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
        GameManager.getInstance().addPlayer(player);

        ctx.getSource().sendFeedback(() -> Text.literal(
                "§a" + player.getName().getString() + " added to the game"
        ), false);

        return 1;
    }

    private static int removePlayer(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
        GameManager.getInstance().removePlayer(player.getUuid());

        ctx.getSource().sendFeedback(() -> Text.literal(
                "§c" + player.getName().getString() + " removed from the game"
        ), false);

        return 1;
    }

    private static int setTimer(CommandContext<ServerCommandSource> ctx) {
        int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
        GameManager.getInstance().setGameTimer(seconds);

        String message = seconds == 0
                ? "§aTimer disabled (infinite game)"
                : "§aTimer set to " + seconds + " seconds";

        ctx.getSource().sendFeedback(() -> Text.literal(message), false);

        return 1;
    }

    private static int startGame(CommandContext<ServerCommandSource> ctx) {
        GameManager manager = GameManager.getInstance();

        if (!manager.getZone().isValid()) {
            ctx.getSource().sendError(Text.literal("§cZone not configured"));
            return 0;
        }

        if (manager.getPlayers().isEmpty()) {
            ctx.getSource().sendError(Text.literal("§cNo players added"));
            return 0;
        }

        manager.startGame(ctx.getSource().getServer());
        ctx.getSource().sendFeedback(() -> Text.literal("§aGame started!"), true);

        return 1;
    }

    private static int stopGame(CommandContext<ServerCommandSource> ctx) {
        GameManager.getInstance().stopGame(ctx.getSource().getServer());
        ctx.getSource().sendFeedback(() -> Text.literal("§cGame stopped"), true);
        return 1;
    }

    private static int teleportAll(CommandContext<ServerCommandSource> ctx) {
        if (!GameManager.getInstance().getZone().isValid()) {
            ctx.getSource().sendError(Text.literal("§cZone not configured"));
            return 0;
        }

        GameManager.getInstance().teleportAllToZone(ctx.getSource().getServer());
        ctx.getSource().sendFeedback(() -> Text.literal("§aAll players teleported"), true);

        return 1;
    }

    private static int giveBow(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();

        ItemStack bow = new ItemStack(Items.BOW);
        player.giveItemStack(bow);
        player.giveItemStack(new ItemStack(Items.ARROW));

        ctx.getSource().sendFeedback(() -> Text.literal("§aGave Bow and Arrow"), false);

        return 1;
    }

    private static int showStatus(CommandContext<ServerCommandSource> ctx) {
        GameManager manager = GameManager.getInstance();
        PlayerDataManager dataManager = PlayerDataManager.getInstance();

        StringBuilder status = new StringBuilder("§6=== CupidoTag Status ===\n");
        status.append("§eState: §f").append(manager.getState()).append("\n");
        status.append("§ePlayers: §f").append(manager.getPlayers().size()).append("\n");
        status.append("§eTimer: §f");

        if (manager.getGameTimer() == 0) {
            status.append("Disabled\n");
        } else {
            status.append(manager.getGameTimer()).append(" seconds\n");
        }

        status.append("§6=== Player Lives ===\n");
        for (var uuid : manager.getPlayers()) {
            ServerPlayerEntity player = ctx.getSource().getServer().getPlayerManager().getPlayer(uuid);
            if (player != null) {
                int lives = dataManager.getLives(uuid);
                status.append("§f").append(player.getName().getString())
                        .append(": §c").append(lives).append(" ♥\n");
            }
        }

        ctx.getSource().sendFeedback(() -> Text.literal(status.toString()), false);

        return 1;
    }

    private static int resetGame(CommandContext<ServerCommandSource> ctx) {
        GameManager.getInstance().reset();
        PlayerDataManager.getInstance().reset();
        ctx.getSource().sendFeedback(() -> Text.literal("§aGame reset"), true);
        return 1;
    }
}