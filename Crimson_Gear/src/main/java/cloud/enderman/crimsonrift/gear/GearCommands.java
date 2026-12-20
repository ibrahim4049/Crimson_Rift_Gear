package cloud.enderman.crimsonrift.gear;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GearCommands implements CommandExecutor, TabCompleter {

    private final CrimsonGear plugin;
    private final GearManager gear;

    public GearCommands(CrimsonGear plugin, GearManager gear) {
        this.plugin = plugin;
        this.gear = gear;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("crimsongear.admin")) {
            sender.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadConfig();
                gear.reload();
                sender.sendMessage(plugin.msg("reloaded"));
            }
            case "list" -> {
                sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Presets: &#FFB800" + String.join("&7, &#FFB800", gear.getPresetIds())));
                sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Abilities: &#38D399" + String.join("&7, &#38D399", GearManager.ALL_ABILITIES)));
            }
            case "give" -> handleGive(sender, args);
            case "attach" -> handleAttach(sender, args);
            default -> sendHelp(sender);
        }
        return true;
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Usage: &#FFB800/cg give <player> <preset> [amount]"));
            return;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(plugin.msg("player-not-found"));
            return;
        }
        String preset = args[2];
        int amount = 1;
        if (args.length >= 4) {
            try {
                amount = Math.max(1, Integer.parseInt(args[3]));
            } catch (NumberFormatException ignored) {}
        }

        ItemStack item = gear.buildPreset(preset, amount);
        if (item == null) {
            sender.sendMessage(plugin.msg("item-not-found"));
            return;
        }

        var leftover = target.getInventory().addItem(item);
        if (!leftover.isEmpty()) {
            for (ItemStack drop : leftover.values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), drop);
            }
        }

        String text = plugin.rawMsg("prefix") + plugin.rawMsg("given")
                .replace("{amount}", String.valueOf(amount))
                .replace("{item}", preset)
                .replace("{player}", target.getName());
        sender.sendMessage(ColorUtil.color(text));
    }

    private void handleAttach(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used in-game.");
            return;
        }
        if (args.length < 2) {
            player.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Usage: &#FFB800/cg attach <ability>"));
            return;
        }
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType().isAir()) {
            player.sendMessage(plugin.msg("hold-item"));
            return;
        }
        if (!gear.attachAbility(hand, args[1])) {
            player.sendMessage(plugin.msg("ability-not-found"));
            return;
        }
        String text = plugin.rawMsg("prefix") + plugin.rawMsg("attached")
                .replace("{ability}", args[1].toLowerCase());
        player.sendMessage(ColorUtil.color(text));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7/cg give <player> <preset> [amount] &8| &7/cg attach <ability> &8| &7/cg list &8| &7/cg reload"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("crimsongear.admin")) return List.of();
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (String s : List.of("give", "attach", "list", "reload")) {
                if (s.startsWith(args[0].toLowerCase())) out.add(s);
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(args[1].toLowerCase())) out.add(p.getName());
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            for (String id : gear.getPresetIds()) {
                if (id.toLowerCase().startsWith(args[2].toLowerCase())) out.add(id);
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("attach")) {
            for (String ab : GearManager.ALL_ABILITIES) {
                if (ab.startsWith(args[1].toLowerCase())) out.add(ab);
            }
        }
        return out;
    }
}
