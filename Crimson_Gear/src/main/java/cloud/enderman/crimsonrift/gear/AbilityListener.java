package cloud.enderman.crimsonrift.gear;

import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class AbilityListener implements Listener {

    private static final Particle.DustOptions CRIMSON_DUST = new Particle.DustOptions(Color.fromRGB(0xFF1E42), 1.3f);

    private final CrimsonGear plugin;
    private final GearManager gear;
    private final Map<UUID, Long> fallProtectUntil = new ConcurrentHashMap<>();

    public AbilityListener(CrimsonGear plugin, GearManager gear) {
        this.plugin = plugin;
        this.gear = gear;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity victim)) return;
        if (!attacker.hasPermission("crimsongear.use")) return;
        if (plugin.isWorldDisabled(attacker.getWorld().getName())) return;

        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        Set<String> abilities = gear.getAbilities(weapon);
        if (abilities.isEmpty()) return;

        if (abilities.contains("blood_leech") && plugin.getConfig().getBoolean("abilities.blood_leech.enabled", true)) {
            double chance = plugin.getConfig().getDouble("abilities.blood_leech.trigger-chance", 0.45);
            if (ThreadLocalRandom.current().nextDouble() <= chance
                    && gear.getRemainingCooldownSeconds(attacker.getUniqueId(), "blood_leech") == 0) {
                double heal = plugin.getConfig().getDouble("abilities.blood_leech.heal-amount", 2.0);
                var maxAttr = attacker.getAttribute(Attribute.MAX_HEALTH);
                double maxHp = maxAttr != null ? maxAttr.getValue() : 20.0;
                attacker.setHealth(Math.min(maxHp, attacker.getHealth() + heal));

                int cd = plugin.getConfig().getInt("abilities.blood_leech.cooldown-seconds", 4);
                gear.setCooldown(attacker.getUniqueId(), "blood_leech", cd);

                attacker.getWorld().spawnParticle(Particle.DUST, victim.getLocation().add(0, 1.0, 0), 14, 0.35, 0.45, 0.35, CRIMSON_DUST);
                attacker.playSound(attacker.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.4f);

                String ab = plugin.rawMsg("blood-leech-proc").replace("{hearts}", String.format("%.1f", heal / 2.0));
                attacker.sendActionBar(ColorUtil.color(ab));
            }
        }

        if (abilities.contains("void_strike") && plugin.getConfig().getBoolean("abilities.void_strike.enabled", true)) {
            double chance = plugin.getConfig().getDouble("abilities.void_strike.trigger-chance", 0.35);
            if (ThreadLocalRandom.current().nextDouble() <= chance
                    && gear.getRemainingCooldownSeconds(attacker.getUniqueId(), "void_strike") == 0) {
                double bonus = plugin.getConfig().getDouble("abilities.void_strike.bonus-damage", 4.0);
                event.setDamage(event.getDamage() + bonus);

                int cd = plugin.getConfig().getInt("abilities.void_strike.cooldown-seconds", 6);
                gear.setCooldown(attacker.getUniqueId(), "void_strike", cd);

                victim.getWorld().spawnParticle(Particle.DUST, victim.getLocation().add(0, 1.1, 0), 20, 0.4, 0.5, 0.4, CRIMSON_DUST);
                attacker.playSound(victim.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 0.7f);

                String ab = plugin.rawMsg("void-strike-proc").replace("{dmg}", String.format("%.1f", bonus));
                attacker.sendActionBar(ColorUtil.color(ab));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDefend(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!victim.hasPermission("crimsongear.use")) return;
        if (plugin.isWorldDisabled(victim.getWorld().getName())) return;

        // Protect against fall damage briefly after Ember Dash
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            Long until = fallProtectUntil.get(victim.getUniqueId());
            if (until != null && System.currentTimeMillis() < until) {
                event.setCancelled(true);
                fallProtectUntil.remove(victim.getUniqueId());
                return;
            }
        }

        if (!plugin.getConfig().getBoolean("abilities.rift_ward.enabled", true)) return;
        if (event.getDamage() <= 0) return;

        // Check armor slots for rift_ward
        boolean hasWard = false;
        for (ItemStack armor : victim.getInventory().getArmorContents()) {
            if (gear.hasAbility(armor, "rift_ward")) {
                hasWard = true;
                break;
            }
        }
        if (!hasWard) return;

        double chance = plugin.getConfig().getDouble("abilities.rift_ward.trigger-chance", 0.30);
        if (ThreadLocalRandom.current().nextDouble() <= chance
                && gear.getRemainingCooldownSeconds(victim.getUniqueId(), "rift_ward") == 0) {
            int absSec = plugin.getConfig().getInt("abilities.rift_ward.absorption-seconds", 4);
            int resSec = plugin.getConfig().getInt("abilities.rift_ward.resistance-seconds", 3);
            int cd = plugin.getConfig().getInt("abilities.rift_ward.cooldown-seconds", 12);

            victim.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, absSec * 20, 1, false, true, true));
            victim.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, resSec * 20, 0, false, true, true));
            gear.setCooldown(victim.getUniqueId(), "rift_ward", cd);

            victim.playSound(victim.getLocation(), Sound.ITEM_SHIELD_BLOCK, 0.9f, 1.2f);
            victim.sendActionBar(ColorUtil.color(plugin.rawMsg("rift-ward-proc")));
        }
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!player.hasPermission("crimsongear.use")) return;
        if (plugin.isWorldDisabled(player.getWorld().getName())) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (!gear.hasAbility(item, "ember_dash")) return;
        if (!plugin.getConfig().getBoolean("abilities.ember_dash.enabled", true)) return;

        long rem = gear.getRemainingCooldownSeconds(player.getUniqueId(), "ember_dash");
        if (rem > 0) {
            String ab = plugin.rawMsg("cooldown")
                    .replace("{ability}", "Ember Dash")
                    .replace("{time}", String.valueOf(rem));
            player.sendActionBar(ColorUtil.color(ab));
            return;
        }

        double power = plugin.getConfig().getDouble("abilities.ember_dash.power", 1.35);
        double boost = plugin.getConfig().getDouble("abilities.ember_dash.upward-boost", 0.38);
        Vector dir = player.getLocation().getDirection().normalize().multiply(power);
        dir.setY(Math.max(boost, dir.getY()));
        player.setVelocity(dir);

        fallProtectUntil.put(player.getUniqueId(), System.currentTimeMillis() + 3500L);
        gear.setCooldown(player.getUniqueId(), "ember_dash",
                plugin.getConfig().getInt("abilities.ember_dash.cooldown-seconds", 5));

        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0, 0.8, 0), 18, 0.3, 0.3, 0.3, 0.05);
        player.playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 0.8f, 1.1f);
        player.sendActionBar(ColorUtil.color(plugin.rawMsg("ember-dash-proc")));
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Player killer = entity.getKiller();
        if (killer == null) return;
        if (plugin.isWorldDisabled(killer.getWorld().getName())) return;

        ItemStack weapon = killer.getInventory().getItemInMainHand();
        if (weapon.getType().isAir()) return;

        boolean isPlayerKill = entity instanceof Player;
        if (plugin.getConfig().getBoolean("abilities.soul_counter.enabled", true) && gear.hasSoulCounter(weapon)) {
            boolean trackPlayers = plugin.getConfig().getBoolean("abilities.soul_counter.track-players", true);
            boolean trackMobs = plugin.getConfig().getBoolean("abilities.soul_counter.track-mobs", true);
            if ((isPlayerKill && trackPlayers) || (!isPlayerKill && trackMobs)) {
                gear.incrementSoulCounter(weapon);
            }
        }

        if (gear.hasAbility(weapon, "gilded_greed")
                && plugin.getConfig().getBoolean("abilities.gilded_greed.enabled", true)) {
            double chance = plugin.getConfig().getDouble("abilities.gilded_greed.trigger-chance", 0.40);
            if (ThreadLocalRandom.current().nextDouble() <= chance
                    && gear.getRemainingCooldownSeconds(killer.getUniqueId(), "gilded_greed") == 0) {
                int sp = plugin.getConfig().getInt("abilities.gilded_greed.speed-seconds", 5);
                int ha = plugin.getConfig().getInt("abilities.gilded_greed.haste-seconds", 5);
                int cd = plugin.getConfig().getInt("abilities.gilded_greed.cooldown-seconds", 8);

                killer.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, sp * 20, 0, false, true, true));
                killer.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, ha * 20, 1, false, true, true));
                gear.setCooldown(killer.getUniqueId(), "gilded_greed", cd);

                killer.playSound(killer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8f, 1.8f);
                killer.sendActionBar(ColorUtil.color(plugin.rawMsg("gilded-greed-proc")));
            }
        }
    }
}
