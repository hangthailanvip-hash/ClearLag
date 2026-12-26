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

    // Danh sách vật phẩm quý KHÔNG bị xóa (tránh mất đồ khi PvP)
    private final Set<Material> protectedItems = EnumSet.of(
            Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE,
            Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS,
            Material.NETHERITE_SWORD, Material.NETHERITE_PICKAXE,
            Material.TOTEM_OF_UNDYING, Material.END_CRYSTAL,
            Material.ENCHANTED_GOLDEN_APPLE, Material.SHULKER_BOX
    );

    private int countdown = 180; // 180 giây = 3 phút
    private final int MAX_WITHER = 15; // Giới hạn tối đa 15 con Wither

    @Override
    public void onEnable() {
        getLogger().info("Plugin ClearLag đã được kích hoạt thành công!");

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (countdown == 10) {
                Bukkit.broadcastMessage("§c§l[ClearLag] §eVật phẩm rơi và thực thể gây lag sẽ bị xóa sau §c§l10 giây§e!");
            } else if (countdown == 0) {
                int removed = clearEntities();
                Bukkit.broadcastMessage("§c§l[ClearLag] §aĐã dọn sạch §f§l" + removed + " §athực thể gây lag!");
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
                // Xóa TNT đang kích hoạt, đầu lâu Wither, mũi tên, ngọc kinh nghiệm
                if (entity instanceof TNTPrimed || entity instanceof WitherSkull || 
                    entity instanceof Arrow || entity instanceof ExperienceOrb) {
                    entity.remove();
                    count++;
                } 
                // Giới hạn tối đa 15 con Wither để chống spam lag
                else if (entity instanceof Wither) {
                    witherCount++;
                    if (witherCount > MAX_WITHER) {
                        entity.remove();
                        count++;
                    }
                }
                // Xóa vật phẩm rơi (trừ đồ quý và Shulker Box)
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
            sender.sendMessage("§c§l[ClearLag] §aBạn đã dọn sạch thủ công §f§l" + removed + " §athực thể!");
            return true;
        }
        return false;
    }
}
