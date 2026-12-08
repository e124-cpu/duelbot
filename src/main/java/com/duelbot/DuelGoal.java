package com.duelbot;

import java.util.EnumSet;

import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Player-style melee: chase, circle-strafe at close range, weapon-based swing cooldowns,
 * optional jump-crits and shield use depending on {@link Skill}.
 */
public class DuelGoal extends Goal {
    private static final double REACH = 3.0;
    private static final ResourceLocation CRIT_ID = ResourceLocation.fromNamespaceAndPath(Duelbot.MODID, "crit");

    private final BotEntity bot;
    private int cooldown = 30; // short grace period after spawning
    private int pathTimer;
    private int strafeTimer;
    private int strafeDir = 1;
    private boolean wantsCrit;
    private int critWait;

    public DuelGoal(BotEntity bot) {
        this.bot = bot;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = bot.getTarget();
        return t != null && t.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        bot.getNavigation().stop();
        if (bot.isUsingItem()) bot.stopUsingItem();
    }

    @Override
    public void tick() {
        LivingEntity target = bot.getTarget();
        if (target == null) return;
        Skill skill = bot.getSkill();

        bot.getLookControl().setLookAt(target, 40.0F, 40.0F);
        if (cooldown > 0) cooldown--;

        double distSq = bot.distanceToSqr(target);
        boolean inReach = target.getBoundingBox().distanceToSqr(bot.getEyePosition()) <= REACH * REACH;

        move(target, skill, distSq);
        handleShield(skill, distSq);

        if (inReach && cooldown <= 0 && bot.hasLineOfSight(target)) {
            boolean onGround = bot.onGround();
            boolean falling = !onGround && bot.getDeltaMovement().y < -0.05;
            if (wantsCrit && !falling && critWait < 14) {
                // Jump and wait to hit on the way down for a critical hit.
                critWait++;
                if (onGround) bot.getJumpControl().jump();
            } else {
                attack(target, wantsCrit && falling);
                cooldown = baseCooldown() + skill.reaction;
                wantsCrit = bot.getRandom().nextFloat() < skill.critChance;
                critWait = 0;
            }
        }
    }

    private void move(LivingEntity target, Skill skill, double distSq) {
        if (--pathTimer > 0) return;
        pathTimer = 4;

        if (distSq > 16.0) {
            bot.getNavigation().moveTo(target, skill.speed);
            return;
        }

        if (--strafeTimer <= 0) {
            strafeTimer = 15 + bot.getRandom().nextInt(25);
            strafeDir = bot.getRandom().nextBoolean() ? 1 : -1;
        }
        Vec3 away = bot.position().subtract(target.position());
        away = new Vec3(away.x, 0.0, away.z);
        if (away.lengthSqr() < 1.0E-4) away = new Vec3(1.0, 0.0, 0.0);
        Vec3 dir = away.normalize().yRot((float) (strafeDir * 0.6));
        Vec3 spot = target.position().add(dir.scale(2.3));
        bot.getNavigation().moveTo(spot.x, spot.y, spot.z, skill.speed);
    }

    private void handleShield(Skill skill, double distSq) {
        if (!bot.getOffhandItem().is(Items.SHIELD)) return;
        if (cooldown > 6 && distSq < 36.0) {
            if (!bot.isUsingItem() && bot.getRandom().nextFloat() < skill.shieldChance) {
                bot.startUsingItem(InteractionHand.OFF_HAND);
            }
        } else if (bot.isUsingItem()) {
            bot.stopUsingItem();
        }
    }

    private void attack(LivingEntity target, boolean crit) {
        if (bot.isUsingItem()) bot.stopUsingItem();
        bot.swing(InteractionHand.MAIN_HAND);

        AttributeInstance damage = bot.getAttribute(Attributes.ATTACK_DAMAGE);
        boolean boosted = crit && damage != null;
        if (boosted) {
            damage.addTransientModifier(new AttributeModifier(CRIT_ID, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        bot.doHurtTarget(target);
        if (boosted) {
            damage.removeModifier(CRIT_ID);
            if (bot.level() instanceof ServerLevel level) {
                level.getChunkSource().broadcastAndSend(target, new ClientboundAnimatePacket(target, 4));
            }
        }
    }

    /** Ticks between swings, roughly matching a fully-charged player attack. */
    private int baseCooldown() {
        ItemStack held = bot.getMainHandItem();
        if (held.is(ItemTags.AXES)) return 20;
        if (held.is(ItemTags.SWORDS)) return 12;
        return 5;
    }
}
