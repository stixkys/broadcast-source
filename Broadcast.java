package me.sticky.Broadcast;

import java.util.regex.Matcher;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import java.util.Iterator;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.NamespacedKey;
import net.kyori.adventure.title.TitlePart;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class Broadcast extends JavaPlugin
{
    public void onEnable() {
        this.getLogger().info("Broadcast enabled.");
        this.saveDefaultConfig();
    }
    
    public void onDisable() {
        this.getLogger().info("Broadcast disabled.");
    }
    
    public boolean onCommand(final CommandSender sender, final Command com, final String label, final String[] args) {
        if (!com.getName().equalsIgnoreCase("broadcast")) {
            return false;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("broadcast.reload")) {
                sender.sendMessage(this.parseColors("&cYou don't have permission to reload this plugin!"));
                return true;
            }
            this.reloadConfig();
            sender.sendMessage(this.parseColors("&a[Broadcast] Config reloaded successfully!"));
            return true;
        }
        else {
            if (!sender.hasPermission("broadcast.use")) {
                sender.sendMessage(this.parseColors("&cYou don't have permission to use this command!"));
                return true;
            }
            if (args.length == 0) {
                sender.sendMessage(this.parseColors("&cUsage: /broadcast <message> or /broadcast reload"));
                return true;
            }
            final String msg = String.join((CharSequence)" ", (CharSequence[])args);
            for (final Player p : Bukkit.getOnlinePlayers()) {
                p.sendTitlePart(TitlePart.TITLE, (Object)this.parseColors(this.getConfig().getString("broadcast-title", "Broadcast")));
                p.sendTitlePart(TitlePart.SUBTITLE, (Object)this.parseColors(msg));
                try {
                    final String rawConfigSound = this.getConfig().getString("broadcast-sound", "entity.experience_orb.pickup").toLowerCase().trim();
                    final NamespacedKey key = NamespacedKey.minecraft(rawConfigSound);
                    p.playSound(Sound.sound((Key)key, Sound.Source.MASTER, 1.0f, 1.0f));
                }
                catch (final Exception e) {
                    this.getLogger().warning("Could not play the broadcast sound from config.");
                }
            }
            return true;
        }
    }
    
    private Component parseColors(final String input) {
        if (input == null) {
            return (Component)Component.empty();
        }
        final Matcher matcher = Pattern.compile("<([^>]+)>").matcher((CharSequence)input);
        final StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String tagContent = matcher.group(1);
            tagContent = tagContent.replaceAll("(?i)&0", "black").replaceAll("(?i)&1", "dark_blue").replaceAll("(?i)&2", "dark_green").replaceAll("(?i)&3", "dark_aqua").replaceAll("(?i)&4", "dark_red").replaceAll("(?i)&5", "dark_purple").replaceAll("(?i)&6", "gold").replaceAll("(?i)&7", "gray").replaceAll("(?i)&8", "dark_gray").replaceAll("(?i)&9", "blue").replaceAll("(?i)&a", "green").replaceAll("(?i)&b", "aqua").replaceAll("(?i)&c", "red").replaceAll("(?i)&d", "light_purple").replaceAll("(?i)&e", "yellow").replaceAll("(?i)&f", "white").replaceAll("(?i)&l", "bold").replaceAll("(?i)&m", "strikethrough").replaceAll("(?i)&n", "underlined").replaceAll("(?i)&o", "italic").replaceAll("(?i)&k", "obfuscated").replaceAll("(?i)&r", "reset");
            matcher.appendReplacement(sb, "<" + tagContent);
        }
        matcher.appendTail(sb);
        final String processedInput = sb.toString();
        final Component legacyParsed = (Component)LegacyComponentSerializer.legacyAmpersand().deserialize(processedInput);
        String unifiedString = (String)MiniMessage.miniMessage().serialize(legacyParsed);
        unifiedString = unifiedString.replaceAll("\\\\<", "<").replaceAll("\\\\>", ">");
        return MiniMessage.miniMessage().deserialize((Object)unifiedString);
    }
}
