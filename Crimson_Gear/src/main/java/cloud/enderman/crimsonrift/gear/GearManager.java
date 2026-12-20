package cloud.enderman.crimsonrift.gear;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GearManager {

    public static final List<String> ALL_ABILITIES = List.of(
            "blood_leech", "ember_dash", "void_strike", "rift_ward", "gilded_greed", "soul_counter"
    );

    private final CrimsonGear plugin;
    private final NamespacedKey keyAbility;     // legacy single-ability key (read for backwards compat)
    private final NamespacedKey keyAbilities;   // multi-ability comma-separated key
    private final NamespacedKey keySoulCounter;
    private final NamespacedKey keyKills;
    private final NamespacedKey keyTier;

    private final File itemsFile;
    private FileConfiguration itemsConfig;

    // Map<UUID:ability, expireEpochMs>
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

    public GearManager(CrimsonGear plugin) {
        this.plugin = plugin;
        this.keyAbility = new NamespacedKey(plugin, "ability");
        this.keyAbilities = new NamespacedKey(plugin, "abilities");
        this.keySoulCounter = new NamespacedKey(plugin, "soul_counter");
        this.keyKills = new NamespacedKey(plugin, "kills");
        this.keyTier = new NamespacedKey(plugin, "tier");
        this.itemsFile = new File(plugin.getDataFolder(), "items.yml");
        reload();
    }

    public void reload() {
        if (!itemsFile.exists()) {
            plugin.saveResource("items.yml", false);
        }
        this.itemsConfig = YamlConfiguration.loadConfiguration(itemsFile);
    }

    public Set<String> getPresetIds() {
        var section = itemsConfig.getConfigurationSection("items");
        return section == null ? Collections.emptySet() : section.getKeys(false);
    }

    public ItemStack buildPreset(String id, int amount) {
        String base = "items." + id;
        if (!itemsConfig.contains(base)) return null;

        String matName = itemsConfig.getString(base + ".material", "DIAMOND_SWORD").toUpperCase();
        Material material = Material.matchMaterial(matName);
        if (material == null) material = Material.DIAMOND_SWORD;

        ItemStack stack = new ItemStack(material, Math.max(1, Math.min(amount, material.getMaxStackSize())));
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;

        String name = itemsConfig.getString(base + ".name", id);
        meta.displayName(ColorUtil.color(name));

        String tier = itemsConfig.getString(base + ".tier", "RARE");
        boolean soulCounter = itemsConfig.getBoolean(base + ".soul-counter", false);
        boolean unbreakable = itemsConfig.getBoolean(base + ".unbreakable", false);

        // Support both single `ability:` and list `abilities:` in items.yml
        Set<String> abilitySet = new LinkedHashSet<>();
        String single = itemsConfig.getString(base + ".ability", "").toLowerCase().trim();
        if (!single.isEmpty() && ALL_ABILITIES.contains(single)) {
            if (single.equals("soul_counter")) {
                soulCounter = true;
            } else {
                abilitySet.add(single);
            }
        }
        for (String ab : itemsConfig.getStringList(base + ".abilities")) {
            String clean = ab.toLowerCase().trim();
            if (!clean.isEmpty() && ALL_ABILITIES.contains(clean)) {
                if (clean.equals("soul_counter")) {
                    soulCounter = true;
                } else {
                    abilitySet.add(clean);
                }
            }
        }

        List<Component> lore = new ArrayList<>();
        for (String line : itemsConfig.getStringList(base + ".lore")) {
            lore.add(ColorUtil.color(line));
        }
        if (soulCounter) {
            lore.add(formatSoulLine(0));
        }
        meta.lore(lore);

        if (unbreakable) {
            meta.setUnbreakable(true);
            meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        }

        var enchantSection = itemsConfig.getConfigurationSection(base + ".enchants");
        if (enchantSection != null) {
            for (String enchKey : enchantSection.getKeys(false)) {
                Enchantment ench = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(enchKey.toLowerCase()));
                int level = enchantSection.getInt(enchKey, 1);
                if (ench != null && level > 0) {
                    meta.addEnchant(ench, level, true);
                }
            }
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(keyTier, PersistentDataType.STRING, tier);
        if (!abilitySet.isEmpty()) {
            pdc.set(keyAbilities, PersistentDataType.STRING, String.join(",", abilitySet));
        }
        if (soulCounter) {
            pdc.set(keySoulCounter, PersistentDataType.BYTE, (byte) 1);
            pdc.set(keyKills, PersistentDataType.INTEGER, 0);
        }

        stack.setItemMeta(meta);
        return stack;
    }

    public boolean attachAbility(ItemStack stack, String abilityRaw) {
        String ability = abilityRaw.toLowerCase().trim();
        if (!ALL_ABILITIES.contains(ability)) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return false;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();

        if (ability.equals("soul_counter")) {
            pdc.set(keySoulCounter, PersistentDataType.BYTE, (byte) 1);
            if (!pdc.has(keyKills, PersistentDataType.INTEGER)) {
                pdc.set(keyKills, PersistentDataType.INTEGER, 0);
                lore.add(formatSoulLine(0));
            }
        } else {
            // Merge into existing multi-ability set (preserving legacy single tag too!)
            Set<String> current = readAbilitiesFromPdc(pdc);
            boolean newlyAdded = current.add(ability);
            pdc.set(keyAbilities, PersistentDataType.STRING, String.join(",", current));
            pdc.remove(keyAbility); // migrated cleanly to multi-ability list

            if (newlyAdded) {
                lore.add(ColorUtil.color(switch (ability) {
                    case "blood_leech" -> "&#FF1E42✦ Passive: &fBlood Leech &8(4s CD)";
                    case "ember_dash" -> "&#FF6B35✦ Active: &fEmber Dash &8(Right-Click)";
                    case "void_strike" -> "&#FF1E42✧ Passive: &fVoid Strike &8(6s CD)";
                    case "rift_ward" -> "&#38D399✦ Passive: &fRift Ward &8(12s CD)";
                    case "gilded_greed" -> "&#FFB800✦ Passive: &fGilded Greed &8(8s CD)";
                    default -> "&7✦ Ability: " + ability;
                }));
            }
        }

        meta.lore(lore);
        stack.setItemMeta(meta);
        return true;
    }

    public Set<String> getAbilities(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return Collections.emptySet();
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return Collections.emptySet();
        return readAbilitiesFromPdc(meta.getPersistentDataContainer());
    }

    public boolean hasAbility(ItemStack stack, String ability) {
        return getAbilities(stack).contains(ability.toLowerCase());
    }

    private Set<String> readAbilitiesFromPdc(PersistentDataContainer pdc) {
        Set<String> result = new LinkedHashSet<>();
        String legacy = pdc.get(keyAbility, PersistentDataType.STRING);
        if (legacy != null && !legacy.isBlank()) {
            result.add(legacy.toLowerCase().trim());
        }
        String multi = pdc.get(keyAbilities, PersistentDataType.STRING);
        if (multi != null && !multi.isBlank()) {
            for (String part : multi.split(",")) {
                String clean = part.toLowerCase().trim();
                if (!clean.isEmpty()) result.add(clean);
            }
        }
        return result;
    }

    public boolean hasSoulCounter(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return false;
        return meta.getPersistentDataContainer().has(keySoulCounter, PersistentDataType.BYTE);
    }

    public void incrementSoulCounter(ItemStack stack) {
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        int kills = pdc.getOrDefault(keyKills, PersistentDataType.INTEGER, 0) + 1;
        pdc.set(keyKills, PersistentDataType.INTEGER, kills);

        List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
        boolean updated = false;
        PlainTextComponentSerializer plain = PlainTextComponentSerializer.plainText();
        for (int i = 0; i < lore.size(); i++) {
            String raw = plain.serialize(lore.get(i));
            if (raw.contains("Souls Claimed:")) {
                lore.set(i, formatSoulLine(kills));
                updated = true;
                break;
            }
        }
        if (!updated) {
            lore.add(formatSoulLine(kills));
        }
        meta.lore(lore);
        stack.setItemMeta(meta);
    }

    private Component formatSoulLine(int kills) {
        return ColorUtil.color("&#FFB800✦ Souls Claimed: &#FFFFFF" + kills);
    }

    public long getRemainingCooldownSeconds(UUID uuid, String ability) {
        String key = uuid + ":" + ability;
        Long expire = cooldowns.get(key);
        if (expire == null) return 0L;
        long diff = expire - System.currentTimeMillis();
        if (diff <= 0) {
            cooldowns.remove(key);
            return 0L;
        }
        return (long) Math.ceil(diff / 1000.0);
    }

    public void setCooldown(UUID uuid, String ability, int seconds) {
        if (seconds <= 0) return;
        cooldowns.put(uuid + ":" + ability, System.currentTimeMillis() + (seconds * 1000L));
    }

    public void clearCooldowns() {
        cooldowns.clear();
    }
}
