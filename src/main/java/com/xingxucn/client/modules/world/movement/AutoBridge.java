package com.xingxucn.client.modules.world.movement;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class AutoBridge extends GameModule {
    private double bridgeSpeed = 20.0;
    private int tickCounter = 0;
    private BlockInfo blockInfo = null;

    public AutoBridge() {
        super("自动搭路", "自动在脚下放置方块搭路", "运动");
    }

    @Override
    protected void initSettings() {
        registerSlider("搭路速度", 1.0, 30.0, 20.0, v -> bridgeSpeed = v);
    }

    @Override
    public void onEnable() {
        tickCounter = 0;
        blockInfo = null;
        sendStatusMessage("自动搭路已开启");
    }

    @Override
    public void onDisable() {
        blockInfo = null;
        sendStatusMessage("自动搭路已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;
        if (getClient().interactionManager == null) return;

        tickCounter++;
        int delayTicks = Math.max(1, (int) (40.0 / bridgeSpeed));
        if (tickCounter < delayTicks) return;
        tickCounter = 0;

        // 强制下蹲防止掉落
        getClient().player.setSneaking(true);

        // 查找方块槽位
        int slot = findBlockSlot();
        if (slot < 0) return;

        // 更新方块信息
        updateBlockInfo();

        // 如果找到可放置的方块位置，放置它
        if (blockInfo != null) {
            int prevSlot = getSelectedSlot();
            setSelectedSlot(slot);
            placeBlockAt(blockInfo);
            setSelectedSlot(prevSlot);
        }
    }

    /**
     * 更新方块信息 - 使用Epsilon算法
     */
    private void updateBlockInfo() {
        double eyeY = getClient().player.getY() + getClient().player.getHeight() * 0.5;
        Vec3d baseVec = new Vec3d(getClient().player.getX(), eyeY, getClient().player.getZ());
        int baseX = (int) Math.floor(baseVec.x);
        int baseZ = (int) Math.floor(baseVec.z);
        int yLevel = (int) Math.floor(getClient().player.getY()) - 1;

        // 检查脚下是否已经是固体
        BlockPos base = new BlockPos(baseX, yLevel, baseZ);
        if (getClient().world.getBlockState(base).isSolid()) {
            blockInfo = null;
            return;
        }

        // 检查基本位置
        if (checkBlock(baseVec, base, yLevel)) {
            return;
        }

        // 扩展搜索范围 (d = 1 到 6)
        for (int d = 1; d <= 6; d++) {
            // 检查正下方
            BlockPos belowPos = new BlockPos(baseX, yLevel - d, baseZ);
            if (checkBlock(baseVec, belowPos, yLevel)) {
                return;
            }

            // 检查围绕当前半径的所有位置
            for (int x = 0; x <= d; x++) {
                for (int z = 0; z <= d - x; z++) {
                    int y = d - x - z;

                    // 检查四个方向组合
                    for (int rev1 = 0; rev1 <= 1; rev1++) {
                        for (int rev2 = 0; rev2 <= 1; rev2++) {
                            int offsetX = rev1 == 0 ? x : -x;
                            int offsetZ = rev2 == 0 ? z : -z;

                            BlockPos checkPos = new BlockPos(baseX + offsetX, yLevel - y, baseZ + offsetZ);
                            if (checkBlock(baseVec, checkPos, yLevel)) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 检查方块位置是否有效
     */
    private boolean checkBlock(Vec3d baseVec, BlockPos pos, int yLevel) {
        if (getClient().world == null) return false;

        var state = getClient().world.getBlockState(pos);

        // 位置必须是空气或可替换
        if (!state.isAir() && !state.isReplaceable()) {
            return false;
        }

        // 计算方块中心
        Vec3d center = new Vec3d(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);

        // 检查所有方向
        for (Direction dir : Direction.values()) {
            Vec3i dirVec = dir.getVector();
            Vec3d hit = center.add(dirVec.getX() * 0.5, dirVec.getY() * 0.5, dirVec.getZ() * 0.5);

            // 相邻方块位置
            BlockPos adjacentPos = pos.offset(dir);

            // 检查相邻方块是否可以被站立（固体）
            if (!getClient().world.getBlockState(adjacentPos).isSolid()) {
                continue;
            }

            // 计算从玩家到命中点的向量
            Vec3d relevant = hit.subtract(baseVec);
            double lengthSq = relevant.lengthSquared();

            // 距离检查（最大4.5格）
            if (lengthSq > 4.5 * 4.5) continue;

            // 检查是否朝向玩家
            double dot = relevant.dotProduct(new Vec3d(dirVec.getX(), dirVec.getY(), dirVec.getZ()));
            if (dot < 0) continue;

            // 找到了有效位置
            blockInfo = new BlockInfo(pos, adjacentPos, dir.getOpposite());
            return true;
        }

        return false;
    }

    /**
     * 放置方块
     */
    private void placeBlockAt(BlockInfo info) {
        if (info == null) return;

        // 计算命中点
        Vec3d hitPos = calculateHitPos(info);

        // 创建命中结果
        var hitResult = new net.minecraft.util.hit.BlockHitResult(
                hitPos,
                info.dir,
                info.supportPos,
                false
        );

        // 放置方块
        var result = getClient().interactionManager.interactBlock(
                getClient().player,
                Hand.MAIN_HAND,
                hitResult
        );

        if (result.isAccepted()) {
            getClient().player.swingHand(Hand.MAIN_HAND);
        }
    }

    /**
     * 计算命中位置 - 添加随机偏移模拟真实放置
     */
    private Vec3d calculateHitPos(BlockInfo info) {
        double x = info.blockPos.getX() + 0.5;
        double y = info.blockPos.getY() + 0.5;
        double z = info.blockPos.getZ() + 0.5;

        if (info.dir == Direction.UP || info.dir == Direction.DOWN) {
            // 水平面放置，添加X/Z偏移
            x += (Math.random() * 0.6) - 0.3;
            z += (Math.random() * 0.6) - 0.3;
        } else {
            // 垂直面放置，添加Y偏移
            y += (Math.random() * 0.6) - 0.3;
        }

        if (info.dir == Direction.WEST || info.dir == Direction.EAST) {
            z += (Math.random() * 0.6) - 0.3;
        }

        if (info.dir == Direction.SOUTH || info.dir == Direction.NORTH) {
            x += (Math.random() * 0.6) - 0.3;
        }

        return new Vec3d(x, y, z);
    }

    /**
     * 使用反射获取当前选中槽位
     */
    private int getSelectedSlot() {
        try {
            var field = getClient().player.getInventory().getClass().getDeclaredField("selectedSlot");
            field.setAccessible(true);
            return field.getInt(getClient().player.getInventory());
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * 使用反射设置选中槽位
     */
    private void setSelectedSlot(int slot) {
        if (slot < 0 || slot > 8) return;
        try {
            var field = getClient().player.getInventory().getClass().getDeclaredField("selectedSlot");
            field.setAccessible(true);
            field.setInt(getClient().player.getInventory(), slot);
        } catch (Exception e) {
            // 静默失败
        }
    }

    /**
     * 查找背包中的方块槽位
     */
    private int findBlockSlot() {
        if (getClient().player == null) return -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = getClient().player.getInventory().getStack(i);
            if (stack == null || stack.isEmpty()) continue;
            if (isValidBlockItem(stack)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 验证是否为有效的可放置方块
     */
    private boolean isValidBlockItem(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) return false;

        Block block = blockItem.getBlock();

        // 排除 TNT
        if (block == Blocks.TNT) return false;

        // 检查是否有完整的碰撞体积
        try {
            if (!Block.isShapeFullCube(block.getDefaultState().getCollisionShape(null, BlockPos.ORIGIN))) return false;
        } catch (Exception e) {
            return false;
        }

        // 正确处理下落方块
        if (block instanceof FallingBlock) {
            try {
                return !FallingBlock.canFallThrough(getClient().world.getBlockState(BlockPos.ORIGIN));
            } catch (Exception e) {
                return true;
            }
        }

        return true;
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[XingXuCN] " + message), false);
        }
    }

    /**
     * 方块信息记录
     */
    private record BlockInfo(BlockPos blockPos, BlockPos supportPos, Direction dir) {
    }
}
