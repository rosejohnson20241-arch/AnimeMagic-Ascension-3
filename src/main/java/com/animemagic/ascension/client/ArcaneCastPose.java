package com.animemagic.ascension.client;

import com.animemagic.ascension.item.ArcaneFocusItem;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * Adds a short, eased two-handed casting flourish to the vanilla player swing.
 * The pose is deliberately procedural so it works with all eight staff models
 * without replacing the player's skin or requiring a separate animation mod.
 */
public final class ArcaneCastPose {
    private ArcaneCastPose() {}

    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (!player.swinging || player.getAttackAnim(event.getPartialTick()) <= 0.0F) return;

        boolean mainStaff = player.getMainHandItem().getItem() instanceof ArcaneFocusItem;
        boolean offStaff = player.getOffhandItem().getItem() instanceof ArcaneFocusItem;
        if (!mainStaff && !offStaff) return;

        // Only animate the swing belonging to the staff; don't alter ordinary sword/tool attacks.
        boolean staffInMainHand = mainStaff && player.swingingArm == InteractionHand.MAIN_HAND
                || offStaff && player.swingingArm == InteractionHand.OFF_HAND;
        if (!staffInMainHand) return;

        float progress = Mth.clamp(player.getAttackAnim(event.getPartialTick()), 0.0F, 1.0F);
        float envelope = Mth.sin(progress * Mth.PI);
        float anticipation = 1.0F - Mth.clamp(progress * 2.8F, 0.0F, 1.0F);
        float followThrough = Mth.clamp((progress - 0.48F) * 2.2F, 0.0F, 1.0F);
        boolean right = player.swingingArm == InteractionHand.MAIN_HAND
                ? player.getMainArm() == HumanoidArm.RIGHT
                : player.getMainArm() != HumanoidArm.RIGHT;

        var model = event.getRenderer().getModel();
        var castArm = right ? model.rightArm : model.leftArm;
        var supportArm = right ? model.leftArm : model.rightArm;
        float side = right ? 1.0F : -1.0F;

        // Draw the staff inward, drive it forward, then let the wrist recoil naturally.
        castArm.xRot += -0.82F * envelope - 0.20F * anticipation + 0.16F * followThrough;
        castArm.yRot += -side * (0.24F * envelope + 0.08F * followThrough);
        castArm.zRot += side * (0.16F * envelope - 0.10F * followThrough);

        // The free hand briefly braces the staff, giving the cast a deliberate two-handed silhouette.
        supportArm.xRot += -0.42F * envelope;
        supportArm.yRot += side * 0.18F * envelope;
        supportArm.zRot -= side * 0.12F * envelope;

        // A small torso turn sells the release without locking the player's body pose.
        model.body.yRot += side * 0.10F * envelope;
    }
}
