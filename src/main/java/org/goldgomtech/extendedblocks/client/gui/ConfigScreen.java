package org.goldgomtech.extendedblocks.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import org.goldgomtech.extendedblocks.Extendedblocks;
import org.goldgomtech.extendedblocks.config.BlockConfigManager;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 配置界面主界面，用于选择配置半砖还是楼梯
 */
public class ConfigScreen extends Screen {
    
    private static final int BUTTON_HEIGHT = 30;
    private static final int BUTTON_WIDTH = 200;
    
    public ConfigScreen() {
        super(Component.literal("Extended Blocks Configuration"));
    }
    
    @Override
    protected void init() {
        super.init();
        
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        // 半砖配置按钮
        Button slabConfigButton = Button.builder(Component.literal("Configure Slab Blocks"), 
                button -> this.minecraft.setScreen(new BlockSelectionScreen("slab", this)))
                .bounds(centerX - BUTTON_WIDTH / 2, centerY - 80, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(slabConfigButton);
        
        // 楼梯配置按钮
        Button stairConfigButton = Button.builder(Component.literal("Configure Stair Blocks"), 
                button -> this.minecraft.setScreen(new BlockSelectionScreen("stair", this)))
                .bounds(centerX - BUTTON_WIDTH / 2, centerY - 40, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(stairConfigButton);
        
        // 墙壁配置按钮
        Button wallConfigButton = Button.builder(Component.literal("Configure Wall Blocks"), 
                button -> this.minecraft.setScreen(new BlockSelectionScreen("wall", this)))
                .bounds(centerX - BUTTON_WIDTH / 2, centerY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(wallConfigButton);
        
        // 栅栏配置按钮
        Button fenceConfigButton = Button.builder(Component.literal("Configure Fence Blocks"), 
                button -> this.minecraft.setScreen(new BlockSelectionScreen("fence", this)))
                .bounds(centerX - BUTTON_WIDTH / 2, centerY + 40, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(fenceConfigButton);
        
        // 栅栏门配置按钮
        Button fenceGateConfigButton = Button.builder(Component.literal("Configure Fence Gate Blocks"), 
                button -> this.minecraft.setScreen(new BlockSelectionScreen("fence_gate", this)))
                .bounds(centerX - BUTTON_WIDTH / 2, centerY + 80, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(fenceGateConfigButton);
        
        // 压力板配置按钮
        Button pressurePlateConfigButton = Button.builder(Component.literal("Configure Pressure Plate Blocks"), 
                button -> this.minecraft.setScreen(new BlockSelectionScreen("pressure_plate", this)))
                .bounds(centerX - BUTTON_WIDTH / 2, centerY + 120, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(pressurePlateConfigButton);
        
        // 关闭按钮
        Button closeButton = Button.builder(Component.literal("Close"), 
                button -> this.onClose())
                .bounds(centerX - 50, centerY + 170, 100, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(closeButton);
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        
        // 标题
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 50, 0xFFFFFF);
        
        // 说明文本
        guiGraphics.drawCenteredString(this.font, 
                "Choose which type of blocks to configure:", 
                this.width / 2, 100, 0xAAAAAA);
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

/**
 * 方块选择界面，显示所有可用方块供用户选择
 */
class BlockSelectionScreen extends Screen {
    
    private final String blockType; // "slab", "stair", "wall", "fence", "fence_gate", "pressure_plate"
    private final Screen parentScreen;
    
    private List<BlockEntry> allBlocks;
    private List<BlockEntry> filteredBlocks;
    private List<String> selectedBlocks;
    
    private EditBox searchBox;
    private Button saveButton;
    private Button cancelButton;
    private Button selectAllButton;
    private Button deselectAllButton;
    
    private int scrollOffset = 0;
    private static final int VISIBLE_ENTRIES = 8; // 减少可见条目数量
    private static final int ENTRY_HEIGHT = 18; // 减小条目高度
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_WIDTH = 100;
    
    // 滚动条拖拽相关
    private boolean isDraggingScrollbar = false;
    private int dragStartY = 0;
    private int dragStartScrollOffset = 0;
    
    public BlockSelectionScreen(String blockType, Screen parentScreen) {
        super(Component.literal(getScreenTitle(blockType)));
        this.blockType = blockType;
        this.parentScreen = parentScreen;
        this.initializeBlocks();
    }
    
    private static String getScreenTitle(String blockType) {
        return switch (blockType) {
            case "slab" -> "Configure Slab Blocks";
            case "stair" -> "Configure Stair Blocks";
            case "wall" -> "Configure Wall Blocks";
            case "fence" -> "Configure Fence Blocks";
            case "fence_gate" -> "Configure Fence Gate Blocks";
            case "pressure_plate" -> "Configure Pressure Plate Blocks";
            default -> "Configure Blocks";
        };
    }
    
    private void initializeBlocks() {
        // 获取所有注册的方块
        this.allBlocks = ForgeRegistries.BLOCKS.getEntries().stream()
                .map(entry -> new BlockEntry(entry.getKey().location(), entry.getValue()))
                .sorted((a, b) -> a.id.toString().compareTo(b.id.toString()))
                .collect(Collectors.toList());
        
        this.filteredBlocks = new ArrayList<>(this.allBlocks);
        
        // 获取当前已选择的方块
        this.selectedBlocks = new ArrayList<>(switch (blockType) {
            case "slab" -> BlockConfigManager.getSlabBlocks();
            case "stair" -> BlockConfigManager.getStairBlocks();
            case "wall" -> BlockConfigManager.getWallBlocks();
            case "fence" -> BlockConfigManager.getFenceBlocks();
            case "fence_gate" -> BlockConfigManager.getFenceGateBlocks();
            case "pressure_plate" -> BlockConfigManager.getPressurePlateBlocks();
            default -> new ArrayList<String>();
        });
    }
    
    @Override
    protected void init() {
        super.init();
        
        int topY = 30;
        
        // 保存和取消按钮放在顶部
        this.saveButton = Button.builder(Component.literal("Save"), 
                button -> saveConfiguration())
                .bounds(this.width - 220, topY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(this.saveButton);
        
        this.cancelButton = Button.builder(Component.literal("Cancel"), 
                button -> this.minecraft.setScreen(parentScreen))
                .bounds(this.width - 110, topY, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(this.cancelButton);
        
        // 搜索框
        this.searchBox = new EditBox(this.font, 20, topY + 30, this.width - 40, 20,
                Component.literal("Search blocks..."));
        this.searchBox.setMaxLength(100);
        this.searchBox.setResponder(this::onSearchTextChanged);
        this.addRenderableWidget(this.searchBox);
        
        // 全选按钮
        this.selectAllButton = Button.builder(Component.literal("Select All"), 
                button -> selectAllFiltered())
                .bounds(20, topY + 60, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(this.selectAllButton);
        
        // 全不选按钮
        this.deselectAllButton = Button.builder(Component.literal("Deselect All"), 
                button -> deselectAllFiltered())
                .bounds(130, topY + 60, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();
        this.addRenderableWidget(this.deselectAllButton);
    }
    
    private void onSearchTextChanged(String searchText) {
        String lowerSearchText = searchText.toLowerCase();
        if (searchText.isEmpty()) {
            this.filteredBlocks = new ArrayList<>(this.allBlocks);
        } else {
            this.filteredBlocks = this.allBlocks.stream()
                    .filter(block -> block.id.toString().toLowerCase().contains(lowerSearchText))
                    .collect(Collectors.toList());
        }
        this.scrollOffset = 0;
    }
    
    private void selectAllFiltered() {
        for (BlockEntry block : filteredBlocks) {
            String blockId = block.id.toString();
            if (!selectedBlocks.contains(blockId)) {
                selectedBlocks.add(blockId);
            }
        }
    }
    
    private void deselectAllFiltered() {
        for (BlockEntry block : filteredBlocks) {
            selectedBlocks.remove(block.id.toString());
        }
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        
        // 标题
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        
        // 统计信息
        String stats = String.format("Selected: %d | Filtered: %d | Total: %d", 
                selectedBlocks.size(), filteredBlocks.size(), allBlocks.size());
        guiGraphics.drawString(this.font, stats, 250, 65, 0xAAAAAA);
        
        // 绘制方块列表
        renderBlockList(guiGraphics, mouseX, mouseY);
        
        // 滚动提示
        int listStartY = 130;
        int maxListHeight = this.height - listStartY - 40;
        int listHeight = Math.min(VISIBLE_ENTRIES * ENTRY_HEIGHT, maxListHeight);
        int actualVisibleEntries = listHeight / ENTRY_HEIGHT;
        
        if (filteredBlocks.size() > actualVisibleEntries) {
            guiGraphics.drawCenteredString(this.font, 
                    "Use mouse wheel to scroll", 
                    this.width / 2, this.height - 20, 0xAAAAAA);
        }
    }
    
    private void renderBlockList(GuiGraphics guiGraphics, int mouseX, int mouseY) {

        int listStartY = 130; // 调整列表开始位置，为顶部按钮留出空间
        int listWidth = Math.min(this.width - 60, 400); // 限制最大宽度，并增加边距
        int maxListHeight = this.height - listStartY - 40; // 为底部留出空间
        int listHeight = Math.min(VISIBLE_ENTRIES * ENTRY_HEIGHT, maxListHeight); // 限制列表高度
        int actualVisibleEntries = listHeight / ENTRY_HEIGHT; // 计算实际可见条目数
        
        // 确保列表居中显示
        int listX = (this.width - listWidth) / 2;
        
        // 绘制列表背景
        guiGraphics.fill(listX, listStartY, listX + listWidth, listStartY + listHeight, 0x80000000);
        
        // 绘制方块条目
        for (int i = scrollOffset; i < Math.min(filteredBlocks.size(), scrollOffset + actualVisibleEntries); i++) {
            BlockEntry block = filteredBlocks.get(i);
            int entryY = listStartY + (i - scrollOffset) * ENTRY_HEIGHT;
            boolean isSelected = selectedBlocks.contains(block.id.toString());

            // 高亮悬停的条目
            if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= entryY && mouseY <= entryY + ENTRY_HEIGHT) {
                guiGraphics.fill(listX, entryY, listX + listWidth, entryY + ENTRY_HEIGHT, 0x40FFFFFF);
            }

            // 绘制选择状态
            int checkboxX = listX + 10;
            int checkboxY = entryY + 1;
            int checkboxSize = 14; // 稍微减小复选框大小

            // 复选框背景
            guiGraphics.fill(checkboxX, checkboxY, checkboxX + checkboxSize, checkboxY + checkboxSize,
                    isSelected ? 0xFF00AA00 : 0xFF555555);
            guiGraphics.fill(checkboxX + 1, checkboxY + 1, checkboxX + checkboxSize - 1, checkboxY + checkboxSize - 1,
                    isSelected ? 0xFF00FF00 : 0xFF000000);

            // 勾选标记
            if (isSelected) {
                guiGraphics.drawString(this.font, "✓", checkboxX + 3, checkboxY + 3, 0xFFFFFF);
            }

            // 方块ID文本
            String displayText = block.id.toString();
            int maxTextWidth = listWidth - 80;
            if (this.font.width(displayText) > maxTextWidth) {
                displayText = this.font.plainSubstrByWidth(displayText, maxTextWidth - 20) + "...";
            }

            int textColor = isSelected ? 0x00FF00 : 0xFFFFFF;
            guiGraphics.drawString(this.font, displayText, checkboxX + 20, entryY + 4, textColor);
        }
        
        // 绘制滚动条
        if (filteredBlocks.size() > actualVisibleEntries) {
            int scrollbarX = listX + listWidth - 10;
            int scrollbarHeight = listHeight;
            int scrollbarY = listStartY;
            
            // 滚动条背景
            guiGraphics.fill(scrollbarX, scrollbarY, scrollbarX + 8, scrollbarY + scrollbarHeight, 0xFF333333);
            
            // 滚动条滑块
            int sliderHeight = Math.max(20, (actualVisibleEntries * scrollbarHeight) / filteredBlocks.size());
            int maxSliderTravel = scrollbarHeight - sliderHeight;
            int sliderY = scrollbarY + (scrollOffset * maxSliderTravel) / Math.max(1, filteredBlocks.size() - actualVisibleEntries);
            
            // 滑块颜色 - 如果正在拖拽则高亮显示
            int sliderColor = isDraggingScrollbar ? 0xFFCCCCCC : 0xFF888888;
            guiGraphics.fill(scrollbarX + 1, sliderY, scrollbarX + 7, sliderY + sliderHeight, sliderColor);
            
            // 滑块边框，让它更明显
            guiGraphics.fill(scrollbarX, sliderY - 1, scrollbarX + 8, sliderY, 0xFF555555); // 上边框
            guiGraphics.fill(scrollbarX, sliderY + sliderHeight, scrollbarX + 8, sliderY + sliderHeight + 1, 0xFF555555); // 下边框
        }
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { // 左键点击
            int listStartY = 130;
            int listWidth = Math.min(this.width - 60, 400);
            int maxListHeight = this.height - listStartY - 40;
            int listHeight = Math.min(VISIBLE_ENTRIES * ENTRY_HEIGHT, maxListHeight);
            int actualVisibleEntries = listHeight / ENTRY_HEIGHT;
            int listX = (this.width - listWidth) / 2;
            
            // 首先检查是否点击了滚动条
            if (filteredBlocks.size() > actualVisibleEntries) {
                int scrollbarX = listX + listWidth - 10;
                int scrollbarY = listStartY;
                int scrollbarHeight = listHeight;
                
                if (mouseX >= scrollbarX && mouseX <= scrollbarX + 8 && 
                    mouseY >= scrollbarY && mouseY <= scrollbarY + scrollbarHeight) {
                    
                    // 计算滑块位置和大小
                    int sliderHeight = Math.max(20, (actualVisibleEntries * scrollbarHeight) / filteredBlocks.size());
                    int maxSliderY = scrollbarHeight - sliderHeight;
                    int sliderY = scrollbarY + (scrollOffset * maxSliderY) / Math.max(1, filteredBlocks.size() - actualVisibleEntries);
                    
                    // 检查是否点击了滑块
                    if (mouseY >= sliderY && mouseY <= sliderY + sliderHeight) {
                        isDraggingScrollbar = true;
                        dragStartY = (int)mouseY;
                        dragStartScrollOffset = scrollOffset;
                        return true;
                    } else {
                        // 点击滚动条但不在滑块上，跳转到该位置
                        int newSliderY = (int)mouseY - scrollbarY - sliderHeight / 2;
                        int maxScroll = Math.max(0, filteredBlocks.size() - actualVisibleEntries);
                        scrollOffset = Math.max(0, Math.min(maxScroll, (newSliderY * maxScroll) / maxSliderY));
                        return true;
                    }
                }
            }
            
            // 检查是否点击了方块条目
            if (mouseX >= listX && mouseX <= listX + listWidth && mouseY >= listStartY) {
                int clickedIndex = (int)((mouseY - listStartY) / ENTRY_HEIGHT) + scrollOffset;
                if (clickedIndex >= 0 && clickedIndex < filteredBlocks.size()) {
                    BlockEntry clickedBlock = filteredBlocks.get(clickedIndex);
                    String blockId = clickedBlock.id.toString();
                    
                    if (selectedBlocks.contains(blockId)) {
                        selectedBlocks.remove(blockId);
                    } else {
                        selectedBlocks.add(blockId);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && isDraggingScrollbar) {
            isDraggingScrollbar = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (isDraggingScrollbar && button == 0) {
            int listStartY = 130;
            int maxListHeight = this.height - listStartY - 40;
            int listHeight = Math.min(VISIBLE_ENTRIES * ENTRY_HEIGHT, maxListHeight);
            int actualVisibleEntries = listHeight / ENTRY_HEIGHT;
            int sliderHeight = Math.max(20, (actualVisibleEntries * listHeight) / filteredBlocks.size());
            int maxSliderTravel = listHeight - sliderHeight;
            
            int dragDistance = (int)mouseY - dragStartY;
            int maxScroll = Math.max(0, filteredBlocks.size() - actualVisibleEntries);
            
            if (maxSliderTravel > 0) {
                int newScrollOffset = dragStartScrollOffset + (dragDistance * maxScroll) / maxSliderTravel;
                scrollOffset = Math.max(0, Math.min(maxScroll, newScrollOffset));
            }
            
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int listStartY = 130;
        int maxListHeight = this.height - listStartY - 40;
        int listHeight = Math.min(VISIBLE_ENTRIES * ENTRY_HEIGHT, maxListHeight);
        int actualVisibleEntries = listHeight / ENTRY_HEIGHT;
        
        int maxScroll = Math.max(0, filteredBlocks.size() - actualVisibleEntries);
        this.scrollOffset = Math.max(0, Math.min(maxScroll, this.scrollOffset - (int)delta));
        return true;
    }
    
    private void saveConfiguration() {
        try {
            switch (blockType) {
                case "slab" -> BlockConfigManager.saveSlabBlocks(selectedBlocks);
                case "stair" -> BlockConfigManager.saveStairBlocks(selectedBlocks);
                case "wall" -> BlockConfigManager.saveWallBlocks(selectedBlocks);
                case "fence" -> BlockConfigManager.saveFenceBlocks(selectedBlocks);
                case "fence_gate" -> BlockConfigManager.saveFenceGateBlocks(selectedBlocks);
                case "pressure_plate" -> BlockConfigManager.savePressurePlateBlocks(selectedBlocks);
                default -> throw new IllegalArgumentException("Unknown block type: " + blockType);
            }
            
            // 重新初始化配置
            BlockConfigManager.initialize();
            
            Extendedblocks.LOGGER.info("Configuration saved successfully for {}", blockType);
            
            this.minecraft.setScreen(parentScreen);
        } catch (Exception e) {
            Extendedblocks.LOGGER.error("Failed to save configuration", e);
        }
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
    
    /**
     * 方块条目类
     */
    private static class BlockEntry {
        public final ResourceLocation id;
        public final Block block;
        
        public BlockEntry(ResourceLocation id, Block block) {
            this.id = id;
            this.block = block;
        }
    }
}
