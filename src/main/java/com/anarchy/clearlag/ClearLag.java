package com.anarchy.clearlag;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumSet;
import java.util.Set;

public class ClearLag extends JavaPlugin {

    private final Set<Material> protectedItems = EnumSet.of(
            Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE,
            Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS,
            Material.NETHERITE_SWORD, Material.NETHERITE_PICKAXE,
            Material.TOTEM_OF_UNDYING, Material.END_CRYSTAL,
            Material.ENCHANTED_GOLDEN_APPLE, Material.SHULKER_BOX
    );

    private int countdown = 180;
    private final int MAX_WITHER = 15;

    @Override
    public void onEnable() {
        getLogger().info("ClearLag da kich hoat!");

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (countdown == 10) {
                Bukkit.broadcastMessage("§c[ClearLag] §eVat pham roi va thuc the gay lag se bi xoa sau §c10 giay§e!");
            } else if (countdown == 0) {
                int removed = clearEntities();
                Bukkit.broadcastMessage("§c[ClearLag] §aDa don sach §f" + removed + " §athuc the gay lag!");
                countdown = 180;
            }
            countdown--;
        }, 20L, 20L);
    }

    public int clearEntities() {
        int count = 0;
        for (World world : Bukkit.getWorlds()) {
            int witherCount = 0;
            for (Entity entity : world.getEntities()) {
                if (entity instanceof TNTPrimed || entity instanceof WitherSkull || 
                    entity instanceof Arrow || entity instanceof ExperienceOrb) {
                    entity.remove();
                    count++;
                } 
                else if (entity instanceof Wither) {
                    witherCount++;
                    if (witherCount > MAX_WITHER) {
                        entity.remove();
                        count++;
                    }
                }
                else if (entity instanceof Item item) {
                    Material type = item.getItemStack().getType();
                    if (!protectedItems.contains(type) && !type.name().endsWith("SHULKER_BOX")) {
                        entity.remove();
                        count++;
                    }
                }
            }
        }
        return count;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("clearlag")) {
            int removed = clearEntities();
            sender.sendMessage("§c[ClearLag] §aBan da don sach thu cong §f" + removed + " §athuc the!");
            return true;
        }
        return false;
    }
}
