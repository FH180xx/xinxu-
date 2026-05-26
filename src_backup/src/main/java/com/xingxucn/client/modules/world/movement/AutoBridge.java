package com.xingxucn.client.modules.world.movement;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class AutoBridge extends GameModule {
    private double bridgeSpeed = 4.0;
    private int tickCounter = 0;
    private int prevSelectedSlot = -1;

    public AutoBridge() {
        super("自动搭路", "按住前进键走到边缘自动搭路", "运动");
    }

    @Override
    protected void initSettings() {
        registerSlider("搭路速度", 1.0, 10.0, 4.0, v -> bridgeSpeed = v);
    }

    @Override
    public void onEnable() {
        prevSelectedSlot = -1;
        sendStatusMessage("自动搭路已开启");
    }

    @Override
    public void onDisable() {
        if (getClient().player != null && prevSelectedSlot >= 0) {
            setSelectedSlot(prevSelectedSlot);
            prevSelectedSlot = -1;
        }
        sendStatusMessage("自动搭路已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;
        if (getClient().interactionManager == null) return;

        // 必须按住前进键
        if (!getClient().options.forwardKey.isPressed()) return;

        tickCounter++;
        int delayTicks = Math.max(1, (int) (10.0 / bridgeSpeed));
        if (tickCounter < delayTicks) return;
        tickCounter = 0;

        // 下蹲
        getClient().player.setSneaking(true);

        // 检测是否需要放置
        if (shouldPlace()) {
            placeBlock();
        }
    }

    /**
     * 判断是否需要放置方块 - 玩家在地面上且前方边缘下方无支撑
     */
    private boolean shouldPlace() {
        if (!getClient().player.isOnGround()) return false;

        BlockPos playerBlock = getClient().player.getBlockPos();
        Direction facing = getClient().player.getHorizontalFacing();

        // 玩家脚下的方块
        BlockPos feetBlock = playerBlock.down();
        if (!getClient().world.getBlockState(feetBlock).isSolidBlock(getClient().world, feetBlock)) {
            return false; // 玩家不在地面上
        }

        // 检查前方的位置 - 如果前方是空的，说明在边缘
        BlockPos forwardPos = feetBlock.offset(facing);
        return !getClient().world.getBlockState(forwardPos).isSolidBlock(getClient().world, forwardPos);
    }

    private void placeBlock() {
        int slot = findBlockSlot();
        if (slot < 0) return;

        BlockPos playerBlock = getClient().player.getBlockPos();
        Direction facing = getClient().player.getHorizontalFacing();

        // 要放置的位置 - 玩家前方且下方一格
        BlockPos feetBlock = playerBlock.down();
        BlockPos placePos = feetBlock.offset(facing);

        // 确保放置位置是空气或可替换
        if (!getClient().world.getBlockState(placePos).isAir() &&
            !getClient().world.getBlockState(placePos).isReplaceable()) return;

        // 找到支撑面（放置位置的侧面邻居）
        Direction supportDir = findSupportDirection(placePos);
        if (supportDir == null) return;

        BlockPos neighborPos = placePos.offset(supportDir);

        // 保存当前槽位
        int currentSlot = getSelectedSlot();
        prevSelectedSlot = currentSlot;

        // 切换到方块槽位
        setSelectedSlot(slot);

        // 计算并设置旋转角度
        float[] rotation = calculateRotation(placePos, supportDir);
        getClient().player.setYaw(rotation[0]);
        getClient().player.setPitch(rotation[1]);

        // 计算 hitPos
        Vec3d hitPos = getHitPos(placePos, supportDir);
        net.minecraft.util.hit.BlockHitResult hitResult = new net.minecraft.util.hit.BlockHitResult(
                hitPos,
                supportDir.getOpposite(),
                neighborPos,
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

        // 恢复槽位
        setSelectedSlot(currentSlot);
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
        try {
            var field = getClient().player.getInventory().getClass().getDeclaredField("selectedSlot");
            field.setAccessible(true);
            field.setInt(getClient().player.getInventory(), slot);
        } catch (Exception e) {
            // 静默失败
        }
    }

    /**
     * 找到放置位置的支撑方向
     */
    private Direction findSupportDirection(BlockPos placePos) {
        Direction playerDir = getClient().player.getHorizontalFacing();

        // 优先顺序：玩家朝向 > 左 > 右 > 后
        Direction[] priority = new Direction[]{
                playerDir,
                playerDir.rotateYCounterclockwise(),
                playerDir.rotateYClockwise(),
                playerDir.getOpposite()
        };

        for (Direction dir : priority) {
            if (dir == Direction.UP || dir == Direction.DOWN) continue;
            BlockPos neighbor = placePos.offset(dir);
            if (getClient().world.getBlockState(neighbor).isSolidBlock(getClient().world, neighbor)) {
                // 验证距离
                Vec3d playerPos = new Vec3d(getClient().player.getX(), getClient().player.getY(), getClient().player.getZ());
                Vec3d diff = Vec3d.ofCenter(neighbor).subtract(playerPos);
                if (diff.length() <= 4.5) {
                    return dir;
                }
            }
        }
        return null;
    }

    /**
     * 计算看向目标方块面的旋转角度
     */
    private float[] calculateRotation(BlockPos placePos, Direction face) {
        Vec3d eyePos = getClient().player.getEyePos();

        // 计算目标面的中心点（支撑面的对面，即朝向放置面）
        double targetX = placePos.getX() + 0.5 + face.getOffsetX() * 0.5;
        double targetY = placePos.getY() + 0.5 + face.getOffsetY() * 0.5;
        double targetZ = placePos.getZ() + 0.5 + face.getOffsetZ() * 0.5;

        double diffX = targetX - eyePos.x;
        double diffY = targetY - eyePos.y;
        double diffZ = targetZ - eyePos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float) (-Math.toDegrees(Math.atan2(diffY, diffXZ)));

        return new float[]{
                MathHelper.wrapDegrees(yaw),
                MathHelper.clamp(pitch, -90.0f, 90.0f)
        };
    }

    /**
     * 计算 hitPos - 基于方向的面中心
     */
    private Vec3d getHitPos(BlockPos placePos, Direction face) {
        double x = placePos.getX() + 0.5;
        double y = placePos.getY() + 0.5;
        double z = placePos.getZ() + 0.5;

        // 根据面方向微调
        if (face.getAxis() == Direction.Axis.Y) {
            x += (Math.random() - 0.5) * 0.3;
            z += (Math.random() - 0.5) * 0.3;
        } else if (face.getAxis() == Direction.Axis.X) {
            y += (Math.random() - 0.5) * 0.3;
            z += (Math.random() - 0.5) * 0.3;
        } else {
            y += (Math.random() - 0.5) * 0.3;
            x += (Math.random() - 0.5) * 0.3;
        }

        return new Vec3d(x, y, z);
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
}
