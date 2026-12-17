package com.autotelly;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Telly bridging: sprint-jump in a locked horizontal direction and, while not rising,
 * extend the bridge from its last solid block up to the column just ahead of the player.
 */
public final class TellyController {
    private static final int MAX_SCAN = 6; // how far back we look for the end of the bridge

    private static boolean active = false;
    private static Direction direction = Direction.NORTH;
    private static int bridgeY = 0;
    private static String status = "Idle";

    // ---------- state for the HUD ----------
    public static boolean isActive() { return active; }
    public static String status() { return status; }
    public static Direction direction(Minecraft mc) {
        if (active) return direction;
        return mc.player != null ? mc.player.getDirection() : Direction.NORTH;
    }

    // ---------- toggle ----------
    public static void toggle(Minecraft mc) {
        if (active) { stop("Idle"); return; }
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.gameMode == null) return;
        if (mc.screen != null || !mc.mouseHandler.isMouseGrabbed()) return;
        if (!canBridge(p)) { status = "Cannot start here"; return; }
        if (countBlocks(p) == 0) { status = "Stopped: no blocks"; return; }

        direction = p.getDirection();                 // always horizontal
        bridgeY = Mth.floor(p.getY()) - 1;            // block level we bridge on
        active = true;
        status = "Bridging";
    }

    private static void stop(String reason) {
        active = false;
        status = reason;
        // Re-sync every key with its real physical state so nothing stays "stuck" held down.
        KeyMapping.setAll();
    }

    // ---------- per tick ----------
    public static void tick(Minecraft mc) {
        if (!active) return;
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.gameMode == null) { stop("Stopped: left world"); return; }
        if (mc.screen != null || !mc.mouseHandler.isMouseGrabbed()) { stop("Stopped: menu open"); return; }
        if (!canBridge(p)) { stop("Stopped: unsafe state"); return; }
        if (p.getY() < bridgeY - 2.5) { stop("Stopped: fell off"); return; }
        if (countBlocks(p) == 0) { stop("Stopped: out of blocks"); return; }

        drive(mc, p);
        tryPlace(mc, p);
    }

    private static boolean canBridge(LocalPlayer p) {
        return p.isAlive() && !p.isSpectator()
                && !p.getAbilities().flying && !p.isFallFlying() && !p.isPassenger()
                && !p.isInWater() && !p.isInLava() && !p.onClimbable();
    }

    /** Lock yaw to the bridge direction and hold forward + sprint + jump. */
    private static void drive(Minecraft mc, LocalPlayer p) {
        float yaw = direction.toYRot();
        p.setYRot(yaw);
        p.yRotO = yaw;

        Options o = mc.options;
        o.keyUp.setDown(true);
        o.keySprint.setDown(true);
        o.keyJump.setDown(true);
        o.keyDown.setDown(false);
        o.keyLeft.setDown(false);
        o.keyRight.setDown(false);
        o.keyShift.setDown(false);
    }

    private static void tryPlace(Minecraft mc, LocalPlayer p) {
        // Telly timing: only place when on the ground or already falling.
        if (!p.onGround() && p.getDeltaMovement().y > 0.0) return;

        BlockPos lead = new BlockPos(Mth.floor(p.getX()), bridgeY, Mth.floor(p.getZ())).relative(direction);

        // Walk backwards from the lead column to find the last existing bridge block.
        BlockPos anchor = null;
        for (int i = 0; i <= MAX_SCAN; i++) {
            BlockPos c = lead.relative(direction.getOpposite(), i);
            if (!mc.level.getBlockState(c).canBeReplaced()) { anchor = c; break; }
        }
        if (anchor == null || anchor.equals(lead)) return; // nothing to fill

        BlockPos gap = anchor.relative(direction);
        if (p.getBoundingBox().intersects(new AABB(gap))) return;

        Vec3 clickPos = Vec3.atCenterOf(anchor).relative(direction, 0.5);
        if (p.getEyePosition().distanceTo(clickPos) > p.blockInteractionRange()) return;

        int slot = pickSlot(p);
        if (slot < 0) return;
        p.getInventory().setSelectedSlot(slot);

        BlockHitResult hit = new BlockHitResult(clickPos, direction, anchor, false);
        InteractionResult result = mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, hit);
        if (result.consumesAction()) p.swing(InteractionHand.MAIN_HAND);
    }

    // ---------- inventory helpers (hotbar only) ----------
    private static boolean isBridgeBlock(ItemStack s) {
        if (s.isEmpty() || !(s.getItem() instanceof BlockItem bi)) return false;
        Block b = bi.getBlock();
        if (b instanceof FallingBlock || b instanceof EntityBlock) return false;
        return b.defaultBlockState().isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    private static int pickSlot(LocalPlayer p) {
        Inventory inv = p.getInventory();
        int selected = inv.getSelectedSlot();
        if (isBridgeBlock(inv.getItem(selected))) return selected;
        for (int i = 0; i < 9; i++) if (isBridgeBlock(inv.getItem(i))) return i;
        return -1;
    }

    public static int countBlocks(LocalPlayer p) {
        Inventory inv = p.getInventory();
        int n = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.getItem(i);
            if (isBridgeBlock(s)) n += s.getCount();
        }
        return n;
    }

    private TellyController() {}
}
