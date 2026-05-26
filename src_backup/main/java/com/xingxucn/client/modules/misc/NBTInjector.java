package com.xingxucn.client.modules.misc;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.CreativeInventoryActionC2SPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * NBT注入模块 - 固定注入箱子左上角第一个槽位
 */
public class NBTInjector extends GameModule {
    private int nbtLevel = 13;
    private int selectedTemplate = 0;
    private boolean fakeCreativeEnabled = false;
    private boolean allowFlight = false;
    private boolean autoWashEnabled = false;

    // 箱子扫描
    private BlockPos cachedChestPos = null;

    // 注入按键（默认Y键）
    private int injectKeyCode = GLFW.GLFW_KEY_Y;
    private String injectKeyName = "Y";

    // 异步箱子操作状态机
    private int chestActionState = 0; // 0=空闲, 1=等待箱子界面
    private int chestActionTicks = 0;
    private ItemStack pendingEnchantedStack = null;

    // 预设模板定义
    private static final String[] TEMPLATES = {"自定义", "经验修补", "耐久10", "耐久100", "全能工具", "超级附魔"};

    public NBTInjector() {
        super("NBT注入", "扫描箱子后按R键注入并自动放入箱子第一个槽位", "其他");
        this.keyCode = GLFW.GLFW_KEY_U;
        this.keyName = "U";
    }

    @Override
    protected void initSettings() {
        registerDropdown("注入模板", TEMPLATES, v -> selectedTemplate = v);
        registerSlider("注入等级", 1.0, 255.0, 13.0, v -> nbtLevel = v.intValue(), () -> selectedTemplate == 0);
        registerToggle("假创造模式", false, v -> {
            fakeCreativeEnabled = v;
            updateFakeCreative();
        });
        registerToggle("允许飞行", false, v -> {
            allowFlight = v;
            if (getClient().player != null) {
                getClient().player.getAbilities().allowFlying = v;
                getClient().player.sendAbilitiesUpdate();
            }
        });
        registerToggle("自动放入箱子", false, v -> autoWashEnabled = v);
    }

    @Override
    public void onKeyPress() {
        if (getClient().player == null) return;
        if (this.keyCode == GLFW.GLFW_KEY_U) {
            scanForNearbyChest();
        }
    }

    public void checkInjectKey() {
        if (injectKeyCode == GLFW.GLFW_KEY_UNKNOWN || getClient().player == null) return;

        long window = getClient().getWindow().getHandle();
        boolean pressed = org.lwjgl.glfw.GLFW.glfwGetKey(window, injectKeyCode) == org.lwjgl.glfw.GLFW.GLFW_PRESS;

        if (pressed && !keyStates.getOrDefault(injectKeyCode, false)) {
            keyStates.put(injectKeyCode, true);
            injectNbtToHand(getClient().player.getMainHandStack());
        } else if (!pressed) {
            keyStates.put(injectKeyCode, false);
        }
    }

    private Map<Integer, Boolean> keyStates = new HashMap<>();

    @Override
    public void onEnable() {
        keyStates.clear();
        sendStatusMessage("NBT注入已开启 - 按" + keyName + "扫描箱子，按" + injectKeyName + "注入");
        scanForNearbyChest();
    }

    @Override
    public void onDisable() {
        if (fakeCreativeEnabled) {
            fakeCreativeEnabled = false;
            updateFakeCreative();
        }
        if (allowFlight && getClient().player != null) {
            allowFlight = false;
            getClient().player.getAbilities().allowFlying = false;
            getClient().player.sendAbilitiesUpdate();
        }
        cachedChestPos = null;
        chestActionState = 0;
        chestActionTicks = 0;
        pendingEnchantedStack = null;
        sendStatusMessage("NBT注入已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null) return;
        checkInjectKey();
        processChestAction();
    }

    private void processChestAction() {
        if (chestActionState == 0) return;

        var player = getClient().player;
        if (player == null) {
            resetChestAction();
            return;
        }

        chestActionTicks++;

        if (chestActionState == 1) {
            // 等待30 tick (1.5秒)让箱子界面打开
            if (chestActionTicks >= 30) {
                if (player.currentScreenHandler instanceof GenericContainerScreenHandler containerHandler) {
                    putItemIntoChest(containerHandler);
                } else {
                    sendErrorMessage("箱子界面未打开");
                    if (fakeCreativeEnabled) {
                        getClient().interactionManager.setGameMode(net.minecraft.world.GameMode.SURVIVAL);
                    }
                    resetChestAction();
                }
            }
        }
    }

    /**
     * 将物品放入箱子第一个槽位（索引0）
     */
    private void putItemIntoChest(GenericContainerScreenHandler containerHandler) {
        var player = getClient().player;
        if (player == null || pendingEnchantedStack == null || player.networkHandler == null) {
            resetChestAction();
            return;
        }

        int syncId = containerHandler.syncId;

        // 固定放入第一个槽位（索引0）
        CreativeInventoryActionC2SPacket packet =
            new CreativeInventoryActionC2SPacket(0, pendingEnchantedStack.copy());
        player.networkHandler.sendPacket(packet);

        // 关闭箱子
        CloseHandledScreenC2SPacket closePacket = new CloseHandledScreenC2SPacket(syncId);
        player.networkHandler.sendPacket(closePacket);
        player.closeHandledScreen();

        // 恢复游戏模式
        if (fakeCreativeEnabled) {
            getClient().interactionManager.setGameMode(net.minecraft.world.GameMode.SURVIVAL);
        }

        sendStatusMessage("§a已将物品放入箱子第一个槽位");
        resetChestAction();
    }

    private void resetChestAction() {
        chestActionState = 0;
        chestActionTicks = 0;
        pendingEnchantedStack = null;
    }

    private void scanForNearbyChest() {
        var player = getClient().player;
        var world = getClient().world;
        if (player == null || world == null) {
            sendErrorMessage("无法扫描箱子 - 玩家或世界为空");
            return;
        }

        BlockPos playerPos = player.getBlockPos();
        int searchRadius = 8;

        for (int x = -searchRadius; x <= searchRadius; x++) {
            for (int y = -searchRadius; y <= searchRadius; y++) {
                for (int z = -searchRadius; z <= searchRadius; z++) {
                    BlockPos pos = playerPos.add(x, y, z);

                    if (world.getBlockEntity(pos) instanceof ChestBlockEntity) {
                        cachedChestPos = pos;
                        sendStatusMessage("§a已找到箱子! 坐标: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + " - 按" + injectKeyName + "键注入");
                        return;
                    }
                }
            }
        }

        cachedChestPos = null;
        sendErrorMessage("未找到任何箱子! 请检查附近是否有箱子 (搜索半径: " + searchRadius + "格)");
    }

    /**
     * 注入附魔并放入箱子
     */
    public void injectNbtToHand(ItemStack stack) {
        if (stack.isEmpty()) {
            sendErrorMessage("请先手持物品");
            return;
        }

        if (!autoWashEnabled) {
            sendErrorMessage("请先开启自动放入箱子功能");
            return;
        }

        if (cachedChestPos == null) {
            sendErrorMessage("未找到箱子! 请先按" + keyName + "扫描附近箱子");
            return;
        }

        if (chestActionState != 0) {
            sendErrorMessage("箱子操作正在进行中，请稍后再试");
            return;
        }

        try {
            ItemStack enchantedStack = stack.copy();

            RegistryEntry<net.minecraft.enchantment.Enchantment> unbreaking = getEnchantment(Enchantments.UNBREAKING);
            RegistryEntry<net.minecraft.enchantment.Enchantment> mending = getEnchantment(Enchantments.MENDING);
            RegistryEntry<net.minecraft.enchantment.Enchantment> efficiency = getEnchantment(Enchantments.EFFICIENCY);
            RegistryEntry<net.minecraft.enchantment.Enchantment> fortune = getEnchantment(Enchantments.FORTUNE);
            RegistryEntry<net.minecraft.enchantment.Enchantment> sharpness = getEnchantment(Enchantments.SHARPNESS);
            RegistryEntry<net.minecraft.enchantment.Enchantment> fireAspect = getEnchantment(Enchantments.FIRE_ASPECT);
            RegistryEntry<net.minecraft.enchantment.Enchantment> looting = getEnchantment(Enchantments.LOOTING);
            RegistryEntry<net.minecraft.enchantment.Enchantment> knockback = getEnchantment(Enchantments.KNOCKBACK);

            switch (selectedTemplate) {
                case 0: enchantedStack.addEnchantment(unbreaking, nbtLevel); break;
                case 1: enchantedStack.addEnchantment(mending, 1); break;
                case 2: enchantedStack.addEnchantment(unbreaking, 10); break;
                case 3: enchantedStack.addEnchantment(unbreaking, 100); break;
                case 4:
                    enchantedStack.addEnchantment(efficiency, nbtLevel);
                    enchantedStack.addEnchantment(unbreaking, nbtLevel);
                    enchantedStack.addEnchantment(mending, 1);
                    enchantedStack.addEnchantment(fortune, 3);
                    break;
                case 5:
                    enchantedStack.addEnchantment(sharpness, nbtLevel);
                    enchantedStack.addEnchantment(unbreaking, nbtLevel);
                    enchantedStack.addEnchantment(mending, 1);
                    enchantedStack.addEnchantment(fireAspect, nbtLevel);
                    enchantedStack.addEnchantment(looting, nbtLevel);
                    enchantedStack.addEnchantment(knockback, nbtLevel);
                    break;
                default: enchantedStack.addEnchantment(unbreaking, nbtLevel); break;
            }

            startChestAction(enchantedStack);

            String templateName = TEMPLATES[selectedTemplate];
            sendStatusMessage("§a已注入 [" + templateName + "] 模板 - 等级: " + nbtLevel);
        } catch (Exception e) {
            sendErrorMessage("注入失败: " + e.getMessage());
        }
    }

    private void startChestAction(ItemStack enchantedStack) {
        var player = getClient().player;
        if (player == null || cachedChestPos == null) return;

        var world = getClient().world;
        if (world == null) return;

        if (!(world.getBlockEntity(cachedChestPos) instanceof ChestBlockEntity)) {
            sendErrorMessage("目标位置不是箱子");
            return;
        }

        // 切换到创造模式
        if (fakeCreativeEnabled) {
            getClient().interactionManager.setGameMode(net.minecraft.world.GameMode.CREATIVE);
        }

        pendingEnchantedStack = enchantedStack.copy();

        // 打开箱子
        Vec3d hitPos = new Vec3d(
                cachedChestPos.getX() + 0.5,
                cachedChestPos.getY() + 0.5,
                cachedChestPos.getZ() + 0.5
        );
        BlockHitResult hitResult = new BlockHitResult(
                hitPos,
                Direction.UP,
                cachedChestPos,
                false
        );
        getClient().interactionManager.interactBlock(player, net.minecraft.util.Hand.MAIN_HAND, hitResult);

        chestActionState = 1;
        chestActionTicks = 0;
    }

    private RegistryEntry<net.minecraft.enchantment.Enchantment> getEnchantment(net.minecraft.registry.RegistryKey<net.minecraft.enchantment.Enchantment> key) {
        var registry = getClient().world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        return registry.getOrThrow(key);
    }

    private void updateFakeCreative() {
        var player = getClient().player;
        if (player == null) return;

        if (fakeCreativeEnabled) {
            getClient().interactionManager.setGameMode(net.minecraft.world.GameMode.CREATIVE);
            player.getAbilities().allowFlying = true;
            player.getAbilities().flying = false;
            player.getAbilities().invulnerable = true;
            player.sendAbilitiesUpdate();
            sendStatusMessage("§a已启用假创造模式");
        } else {
            getClient().interactionManager.setGameMode(net.minecraft.world.GameMode.SURVIVAL);
            player.getAbilities().allowFlying = false;
            player.getAbilities().flying = false;
            player.getAbilities().invulnerable = false;
            player.sendAbilitiesUpdate();
            sendStatusMessage("§c已关闭假创造模式");
        }
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[XingXuCN] " + message), false);
        }
    }

    private void sendErrorMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("§c[XingXuCN] " + message), false);
        }
    }
}
