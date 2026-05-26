package com.xingxucn.client.modules.world.combat.explosiondodge;

import com.xingxucn.client.modules.GameModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class ExplosionDodge extends GameModule {
    private double originalX, originalY, originalZ;
    private boolean isTeleported = false;
    private int returnTick = 0;
    private int checkRadius = 8;
    private int dodgeDistance = 10;
    private int explosionWaitTicks = 60;
    private boolean wasUseKeyPressed = false;

    public ExplosionDodge() {
        super("爆炸躲避", "自动检测并躲避TNT和水晶爆炸", "战斗");
    }

    @Override
    protected void initSettings() {
        registerSlider("检测半径", 1, 20, 8, v -> checkRadius = v.intValue());
        registerSlider("躲避距离", 1, 30, 10, v -> dodgeDistance = v.intValue());
        registerSlider("躲避延迟", 10, 200, 60, v -> explosionWaitTicks = v.intValue());
    }

    @Override
    public void onEnable() {
        sendStatusMessage("爆炸躲避功能已开启");
        isTeleported = false;
        returnTick = 0;
    }

    @Override
    public void onDisable() {
        if (isTeleported && getClient().player != null) {
            getClient().player.setPosition(originalX, originalY, originalZ);
            isTeleported = false;
        }
        sendStatusMessage("爆炸躲避功能已关闭");
    }

    @Override
    public void onTick() {
        if (getClient().player == null || getClient().world == null) return;

        if (isTeleported) {
            returnTick--;
            if (returnTick <= 0) {
                getClient().player.setPosition(originalX, originalY, originalZ);
                isTeleported = false;
            }
            return;
        }

        boolean needDodge = checkForExplosions();

        if (needDodge) {
            dodgeExplosion();
        }
    }

    private boolean checkForExplosions() {
        if (getClient().player == null || getClient().world == null) return false;

        Vec3d playerPos = getClient().player.getEyePos();
        Box searchBox = new Box(playerPos.add(-checkRadius, -checkRadius, -checkRadius), 
            playerPos.add(checkRadius, checkRadius, checkRadius));

        for (Entity entity : getClient().world.getEntities()) {
            if (entity.squaredDistanceTo(getClient().player) <= checkRadius * checkRadius) {
                if (entity instanceof TntEntity tnt) {
                    if (tnt.getFuse() < 40) {
                        return true;
                    }
                } else if (entity instanceof EndCrystalEntity crystal) {
                    boolean nearbyTntNearCrystal = checkTntNearCrystal(crystal);
                    if (nearbyTntNearCrystal) {
                        return true;
                    }
                }
            }
        }

        boolean useKeyPressed = getClient().options.useKey.isPressed();
        if (useKeyPressed && !wasUseKeyPressed) {
            Entity lookingAtCrystal = checkLookingAtCrystal();
            if (lookingAtCrystal != null) {
                return true;
            }
        }
        wasUseKeyPressed = useKeyPressed;

        return false;
    }

    private boolean checkTntNearCrystal(EndCrystalEntity crystal) {
        if (getClient().world == null) return false;
        Vec3d crystalPos = crystal.getEyePos().add(0, -1, 0);
        Box searchBox = new Box(crystalPos.add(-5, -5, -5), crystalPos.add(5, 5, 5));
        for (Entity entity : getClient().world.getEntitiesByClass(TntEntity.class, searchBox, e -> true)) {
            TntEntity tnt = (TntEntity) entity;
            if (tnt.getFuse() < 50) {
                return true;
            }
        }
        return false;
    }

    private Entity checkLookingAtCrystal() {
        if (getClient().player == null || getClient().world == null) return null;

        Vec3d eyePos = getClient().player.getEyePos();
        Vec3d lookVec = getClient().player.getRotationVec(1.0f);
        double reach = 5.0;
        Vec3d endVec = eyePos.add(lookVec.multiply(reach));

        for (Entity entity : getClient().world.getEntities()) {
            if (entity instanceof EndCrystalEntity) {
                Box box = entity.getBoundingBox().expand(0.5);
                if (box.contains(eyePos) || box.raycast(eyePos, endVec).isPresent()) {
                    return entity;
                }
            }
        }
        return null;
    }

    private void dodgeExplosion() {
        if (getClient().player == null) return;

        originalX = getClient().player.getX();
        originalY = getClient().player.getY();
        originalZ = getClient().player.getZ();
        
        Vec3d dodgePos = findSafePosition();
        getClient().player.setPosition(dodgePos.x, dodgePos.y, dodgePos.z);
        
        isTeleported = true;
        returnTick = explosionWaitTicks;
        
        sendStatusMessage("检测到爆炸威胁，已躲避");
    }

    private Vec3d findSafePosition() {
        double playerX = getClient().player.getX();
        double playerY = getClient().player.getY();
        double playerZ = getClient().player.getZ();
        
        Vec3d lookVec = getClient().player.getRotationVec(1.0f);
        Vec3d sideVec = new Vec3d(-lookVec.z, 0, lookVec.x).normalize();

        Vec3d[] directions = {
            lookVec.multiply(dodgeDistance),
            sideVec.multiply(dodgeDistance),
            sideVec.multiply(-dodgeDistance),
            lookVec.multiply(-dodgeDistance)
        };

        Vec3d bestPos = null;
        double maxHeight = -1;

        for (Vec3d dir : directions) {
            double testX = playerX + dir.x;
            double testZ = playerZ + dir.z;
            for (double y = playerY + 20; y >= playerY - 10; y--) {
                Vec3d groundPos = new Vec3d(testX, y, testZ);
                if (isPositionSafe(groundPos)) {
                    if (y > maxHeight) {
                        maxHeight = y;
                        bestPos = groundPos.add(0, 1, 0);
                    }
                }
            }
        }

        if (bestPos != null) {
            return bestPos;
        }

        return new Vec3d(playerX, playerY + 15, playerZ);
    }

    private boolean isPositionSafe(Vec3d pos) {
        if (getClient().world == null) return false;

        Box box = new Box(pos.x, pos.y, pos.z, pos.x + 1, pos.y + 2, pos.z + 1);
        Box groundBox = new Box(pos.x, pos.y - 0.01, pos.z, pos.x + 1, pos.y + 0.01, pos.z + 1);
        
        return !getClient().world.getBlockCollisions(null, box).iterator().hasNext() && 
               getClient().world.getBlockCollisions(null, groundBox).iterator().hasNext();
    }

    private void sendStatusMessage(String message) {
        if (getClient().player != null) {
            getClient().player.sendMessage(Text.literal("[xing xu cn] " + message), false);
        }
    }
}
