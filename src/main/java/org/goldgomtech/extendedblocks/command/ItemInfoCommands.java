package org.goldgomtech.extendedblocks.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.goldgomtech.extendedblocks.Extendedblocks;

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
                )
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
}
