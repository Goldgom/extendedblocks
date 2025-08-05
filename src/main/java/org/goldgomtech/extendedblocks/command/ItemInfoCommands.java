package org.goldgomtech.extendedblocks.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.client.gui.ConfigScreen;
import org.goldgomtech.extendedblocks.generator.DataAndResourcePackGenerator;

/**
 * 物品信息相关命令
 */
public class ItemInfoCommands {
    
    /**
     * 注册所有命令
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // 注册主命令 extendedblocks
        dispatcher.register(Commands.literal("extendedblocks")
                .then(Commands.literal("show")
                        .then(Commands.literal("hand")
                                .executes(ItemInfoCommands::showHandItemInfo))
                        .then(Commands.literal("hotbar")
                                .executes(ItemInfoCommands::showHotbarInfo))
                        .then(Commands.literal("configui")
                                .executes(ItemInfoCommands::showConfigUI))
                )
                .then(Commands.literal("regenerate")
                        .requires(source -> source.hasPermission(2)) // 需要操作员权限
                        .executes(ItemInfoCommands::regeneratePacks))
                .then(Commands.literal("reload")
                        .executes(ItemInfoCommands::reloadResourcePack))
        );
    }
    
    /**
     * 显示手持物品的标签信息
     * 命令: /extendedblocks show hand
     */
    private static int showHandItemInfo(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            if (!(source.getEntity() instanceof Player player)) {
                source.sendFailure(Component.literal("This command can only be used by players"));
                return 0;
            }
            
            ItemStack heldItem = player.getMainHandItem();
            if (heldItem.isEmpty()) {
                source.sendSuccess(() -> Component.literal("§7No item in main hand"), false);
                return 1;
            }
            
            // 获取物品信息
            Item item = heldItem.getItem();
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
            String displayName = heldItem.getDisplayName().getString();
            
            // 发送基本信息
            source.sendSuccess(() -> Component.literal("§6=== Hand Item Info ==="), false);
            source.sendSuccess(() -> Component.literal("§eDisplay Name: §f" + displayName), false);
            source.sendSuccess(() -> Component.literal("§eRegistry Name: §f" + (itemId != null ? itemId.toString() : "Unknown")), false);
            source.sendSuccess(() -> Component.literal("§eCount: §f" + heldItem.getCount()), false);
            
            // 显示标签信息
            showItemTags(source, item, "§eItem Tags:");
            
            return 1;
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error executing extendedblocks show hand command", e);
            context.getSource().sendFailure(Component.literal("Error occurred while getting item info"));
            return 0;
        }
    }
    
    /**
     * 显示快捷栏所有物品的标签信息
     * 命令: /extendedblocks show hotbar
     */
    private static int showHotbarInfo(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            if (!(source.getEntity() instanceof Player player)) {
                source.sendFailure(Component.literal("This command can only be used by players"));
                return 0;
            }
            
            source.sendSuccess(() -> Component.literal("§6=== Hotbar Items Info ==="), false);
            
            boolean foundItems = false;
            for (int i = 0; i < 9; i++) { // 快捷栏有9个槽位
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty()) {
                    foundItems = true;
                    Item item = stack.getItem();
                    ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
                    String displayName = stack.getDisplayName().getString();
                    
                    final int slotNumber = i + 1; // 创建final变量用于lambda表达式
                    
                    source.sendSuccess(() -> Component.literal("§b--- Slot " + slotNumber + " ---"), false);
                    source.sendSuccess(() -> Component.literal("§eDisplay Name: §f" + displayName), false);
                    source.sendSuccess(() -> Component.literal("§eRegistry Name: §f" + (itemId != null ? itemId.toString() : "Unknown")), false);
                    source.sendSuccess(() -> Component.literal("§eCount: §f" + stack.getCount()), false);
                    
                    // 显示标签信息
                    showItemTags(source, item, "§eTags:");
                }
            }
            
            if (!foundItems) {
                source.sendSuccess(() -> Component.literal("§7No items found in hotbar"), false);
            }
            
            return 1;
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Error executing extendedblocks show hotbar command", e);
            context.getSource().sendFailure(Component.literal("Error occurred while getting hotbar info"));
            return 0;
        }
    }
    
    /**
     * 显示物品的标签信息
     */
    private static void showItemTags(CommandSourceStack source, Item item, String title) {
        try {
            // 获取物品的所有标签
            var itemHolder = ForgeRegistries.ITEMS.getHolder(item);
            if (itemHolder.isPresent()) {
                var tags = itemHolder.get().tags()
                        .map(TagKey::location)
                        .toList();
                
                if (tags.isEmpty()) {
                    source.sendSuccess(() -> Component.literal(title + " §7None"), false);
                } else {
                    source.sendSuccess(() -> Component.literal(title), false);
                    for (ResourceLocation tag : tags) {
                        source.sendSuccess(() -> Component.literal("  §7- §a" + tag.toString()), false);
                    }
                }
            } else {
                source.sendSuccess(() -> Component.literal(title + " §7None"), false);
            }
        } catch (Exception e) {
            source.sendSuccess(() -> Component.literal(title + " §cError getting tags"), false);
            Extendedblocks.LOGGER.error("Error getting item tags", e);
        }
    }
    
    /**
     * 显示配置UI界面
     * 命令: /extendedblocks show configui
     */
    @OnlyIn(Dist.CLIENT)
    private static int showConfigUI(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            if (!(source.getEntity() instanceof Player)) {
                source.sendFailure(Component.literal("This command can only be used by players"));
                return 0;
            }
            
            // 在客户端打开配置界面
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> {
                minecraft.setScreen(new ConfigScreen());
            });
            
            source.sendSuccess(() -> Component.literal("§aOpening configuration interface..."), false);
            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cError opening configuration interface"));
            Extendedblocks.LOGGER.error("Error opening config UI", e);
            return 0;
        }
    }
    
    /**
     * 重新生成资源包和数据包
     * 命令: /extendedblocks regenerate
     */
    private static int regeneratePacks(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            
            source.sendSuccess(() -> Component.literal("§e正在重新生成资源包和数据包..."), true);
            
            // 检查自动生成配置状态并提醒用户
            if (!org.goldgomtech.extendedblocks.Config.autoGenerateResourcePack) {
                source.sendSuccess(() -> Component.literal("§7注意：自动生成功能已禁用，但手动生成仍将执行"), false);
            }
            
            Extendedblocks.LOGGER.info("Manual regeneration of packs requested by: {}", source.getTextName());
            
            // 在新线程中执行生成，避免阻塞主线程
            new Thread(() -> {
                try {
                    DataAndResourcePackGenerator.generateAllPacks();
                    source.sendSuccess(() -> Component.literal("§a资源包和数据包重新生成完成！"), true);
                    source.sendSuccess(() -> Component.literal("§a资源包已生成到 extendedblocks_generated/resourcepack"), false);
                    source.sendSuccess(() -> Component.literal("§a数据包已生成到 extendedblocks_generated/datapack"), false);
                    if (org.goldgomtech.extendedblocks.Config.autoEnableResourcePack) {
                        source.sendSuccess(() -> Component.literal("§a资源包已自动复制到 resourcepacks 文件夹"), false);
                    }
                    if (org.goldgomtech.extendedblocks.Config.autoCopyDatapackToWorlds) {
                        source.sendSuccess(() -> Component.literal("§a数据包已自动复制到所有存档"), false);
                    }
                } catch (Exception e) {
                    source.sendFailure(Component.literal("§c重新生成失败: " + e.getMessage()));
                    Extendedblocks.LOGGER.error("Failed to regenerate packs", e);
                }
            }, "ExtendedBlocks-PackRegeneration").start();
            
            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§c重新生成命令执行失败"));
            Extendedblocks.LOGGER.error("Error executing regenerate command", e);
            return 0;
        }
    }
    
    /**
     * 重新加载资源包
     * 命令: /extendedblocks reload
     */
    @OnlyIn(Dist.CLIENT)
    private static int reloadResourcePack(CommandContext<CommandSourceStack> context) {
        try {
            CommandSourceStack source = context.getSource();
            
            // 检查是否在客户端执行
            if (!(source.getEntity() instanceof Player)) {
                source.sendFailure(Component.literal("§c此命令只能由玩家执行"));
                return 0;
            }
            
            source.sendSuccess(() -> Component.literal("§e正在重新加载资源包..."), false);
            Extendedblocks.LOGGER.info("Manual resource pack reload requested by: {}", source.getTextName());
            
            // 在客户端线程中执行资源包重新加载
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null) {
                source.sendFailure(Component.literal("§c无法获取Minecraft实例"));
                return 0;
            }
            
            minecraft.execute(() -> {
                try {
                    // 调用现有的资源包启用和重新加载方法
                    Extendedblocks.enableAndReloadResourcePack();
                    source.sendSuccess(() -> Component.literal("§a资源包重新加载完成！"), false);
                    source.sendSuccess(() -> Component.literal("§7如果资源包没有正确加载，请检查 resourcepacks 文件夹"), false);
                } catch (Exception e) {
                    source.sendFailure(Component.literal("§c资源包重新加载失败: " + e.getMessage()));
                    Extendedblocks.LOGGER.error("Failed to reload resource pack", e);
                }
            });
            
            return 1;
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§c重新加载命令执行失败"));
            Extendedblocks.LOGGER.error("Error executing reload command", e);
            return 0;
        }
    }
}
