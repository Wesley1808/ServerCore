package me.wesley1808.servercore.common.activation_range;

import me.wesley1808.servercore.common.ServerCore;
import me.wesley1808.servercore.common.config.Config;
import me.wesley1808.servercore.common.config.MainConfig;
import me.wesley1808.servercore.common.config.data.activation_range.ActivationRangeConfig;
import me.wesley1808.servercore.common.config.data.activation_range.ActivationType;
import me.wesley1808.servercore.common.config.data.activation_range.CustomActivationType;
import me.wesley1808.servercore.common.config.impl.activation_range.ActivationTypeImpl;
import me.wesley1808.servercore.common.utils.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/**
 * Based on: Paper & Spigot (Entity-Activation-Range.patch)
 * <p>
 * Patch Author: Aikar (aikar@aikar.co)
 * <br>
 * License: GPL-3.0 (licenses/GPL.md)
 */
public class ActivationRange {
    private static final double MINIMUM_MOVEMENT = 0.001;
    private static final ActivationType DUMMY_ACTIVATION_TYPE = new ActivationTypeImpl(0, 0, 0, false, false);
    private static final Predicate<Goal> BEE_GOAL_IMMUNITIES = goal -> goal instanceof Bee.BeeGoToKnownFlowerGoal || goal instanceof Bee.BeeGoToHiveGoal;
    private static final Activity[] VILLAGER_PANIC_IMMUNITIES = {
            Activity.HIDE,
            Activity.PRE_RAID,
            Activity.RAID,
            Activity.PANIC
    };

    /**
     * Puts entities in their corresponding groups / activation types, upon initialization.
     */
    public static ActivationType initializeEntityActivationType(Entity entity) {
        MainConfig mainConfig = Config.getSafe();
        if (mainConfig == null) {
            ServerCore.LOGGER.warn("[ServerCore] Entity {} was initialized before modloading! Defaulting to dummy activation type.", entity);
            return DUMMY_ACTIVATION_TYPE;
        }

        ActivationRangeConfig config = mainConfig.activationRange();
        for (CustomActivationType type : config.activationTypes()) {
            for (EntityTypeTest<? super Entity, ?> matcher : type.matchers()) {
                if (matcher.tryCast(entity) != null) {
                    return type;
                }
            }
        }

        return config.defaultActivationType();
    }

    /**
     * Checks for entity exclusions.
     * Any entities on this list will always tick, regardless of activation range settings.
     *
     * @return Boolean: whether the entity will be excluded from activation range checks.
     */
    public static boolean isExcluded(Entity entity) {
        final ActivationType type = entity.servercore$getActivationType();
        final int tickInterval = type.tickInterval();

        return tickInterval == 0 || tickInterval == 1 || type.activationRange() <= 0
               || entity instanceof Player
               || entity instanceof ThrowableProjectile
               || entity instanceof AbstractHurtingProjectile
               || entity instanceof EnderDragon
               || entity instanceof EnderDragonPart
               || entity instanceof WitherBoss
               || entity instanceof LightningBolt
               || entity instanceof PrimedTnt
               || entity instanceof EndCrystal
               || entity instanceof FireworkRocketEntity
               || entity instanceof EyeOfEnder
               || entity instanceof ThrownTrident
               || isExcludedInConfig(entity);
    }

    private static boolean isExcludedInConfig(Entity entity) {
        MainConfig config = Config.getSafe();
        if (config != null) {
            for (EntityTypeTest<? super Entity, ?> matcher : config.activationRange().excludedEntityTypes()) {
                if (matcher.tryCast(entity) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Activates entities in {@param level} that are close enough to players.
     */
    public static void activateEntities(ServerLevel level, int currentTick) {
        ActivationRangeConfig config = Config.get().activationRange();
        if (!config.enabled()) {
            return;
        }

        int maxRange = Integer.MIN_VALUE;
        for (CustomActivationType type : config.activationTypes()) {
            maxRange = Math.max(type.activationRange(), maxRange);
        }

        maxRange = Math.min((level.getServer().getPlayerList().getViewDistance() << 4) - 8, maxRange);
        for (ServerPlayer player : level.players()) {
            if (!player.isSpectator()) {
                AABB maxBB = player.getBoundingBox().inflate(maxRange, 256, maxRange);
                for (Entity entity : level.getEntities(player, maxBB)) {
                    activateEntity(player, entity, currentTick, config);
                }
            }
        }
    }

    private static void activateEntity(ServerPlayer player, Entity entity, int currentTick, ActivationRangeConfig config) {
        if (currentTick > entity.servercore$getActivatedTick()) {
            if (entity.servercore$isExcluded() || isWithinRange(player, entity, config)) {
                entity.servercore$setActivatedTick(currentTick + 19);
            }
        }
    }

    private static boolean isWithinRange(ServerPlayer player, Entity entity, ActivationRangeConfig config) {
        final ActivationType type = entity.servercore$getActivationType();
        final int range = type.activationRange();
        final int chessboardDistance = Math.max(
                Math.abs(player.getBlockX() - entity.getBlockX()),
                Math.abs(player.getBlockZ() - entity.getBlockZ())
        );

        if (chessboardDistance > range) {
            return false;
        }

        if (config.useVerticalRange()) {
            final int deltaY = entity.getBlockY() - player.getBlockY();
            return deltaY <= range && deltaY >= -range
                   || (deltaY > 0 && type.extraHeightUp())
                   || (deltaY < 0 && type.extraHeightDown());
        }

        return true;
    }

    /**
     * Checks for immunities on inactive entities.
     *
     * @param entity: The entity to check immunities for
     * @return Integer: the amount of ticks an entity should be immune for activation range checks.
     */
    public static int checkEntityImmunities(Entity entity, int currentTick, ActivationRangeConfig config) {
        final int inactiveWakeUpImmunity = checkInactiveWakeup(entity, currentTick);
        if (inactiveWakeUpImmunity > -1) {
            return inactiveWakeUpImmunity;
        }

        if (entity.getRemainingFireTicks() > 0) {
            return 2;
        }

        if (entity.servercore$getActivatedImmunityTick() >= currentTick) {
            return 1;
        }

        if (!entity.isAlive()) {
            return 40;
        }

        // quick checks.
        if (entity.isInWater() && canBeImmunizedInWater(entity)) {
            return 100;
        }

        // ServerCore - Immunize moving items & xp orbs.
        if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
            final Vec3 movement = entity.getDeltaMovement();
            if (Math.abs(movement.x) > MINIMUM_MOVEMENT || Math.abs(movement.z) > MINIMUM_MOVEMENT || movement.y > MINIMUM_MOVEMENT) {
                return 100;
            }
        }

        if (entity instanceof AbstractArrow arrow) {
            if (!arrow.isInGround()) {
                return 1;
            }
        } else if (!entity.onGround() && canBeImmunizedWhileFlying(entity)) {
            return 100;
        }

        // special cases.
        if (entity instanceof LivingEntity living) {
            if (living.jumping || !living.getActiveEffects().isEmpty() || living.onClimbable()) {
                return 1;
            }

            if (living instanceof Mob mob) {
                if (mob.getTarget() != null) {
                    return 20;
                }

                if (mob instanceof Bee bee && (bee.beePollinateGoal.isPollinating() || bee.isAngry() || Util.hasTasks(bee.goalSelector, BEE_GOAL_IMMUNITIES))) {
                    return 20;
                }

                if (mob instanceof Villager villager) {
                    Brain<Villager> brain = villager.getBrain();

                    if (config.villagerTickPanic()) {
                        for (Activity activity : VILLAGER_PANIC_IMMUNITIES) {
                            if (brain.isActive(activity)) {
                                return 100;
                            }
                        }
                    }

                    final int immunityAfter = config.villagerWorkImmunityAfter();
                    if (immunityAfter > 0 && (currentTick - mob.servercore$getActivatedTick()) >= immunityAfter) {
                        if (brain.isActive(Activity.WORK)) {
                            return config.villagerWorkImmunityFor();
                        }
                    }
                }

                if (mob instanceof Llama llama && llama.inCaravan()) {
                    return 1;
                }

                if (mob instanceof Animal animal) {
                    if (animal.isBaby() || animal.isInLove()) {
                        return 5;
                    }

                    if (mob instanceof Sheep sheep && sheep.isSheared()) {
                        return 1;
                    }
                }

                if (mob instanceof Creeper creeper && creeper.isIgnited()) {
                    return 20;
                }

                if (Util.hasTasks(mob.targetSelector)) {
                    return 0;
                }
            }
        }
        return -1;
    }

    private static boolean canBeImmunizedInWater(Entity entity) {
        return entity.isPushedByFluid() &&
               !(entity instanceof AgeableMob) &&
               !(entity instanceof AbstractBoat);
    }

    private static boolean canBeImmunizedWhileFlying(Entity entity) {
        return !entity.isInWater() &&
               !(entity instanceof Phantom) &&
               !(entity instanceof Bat) &&
               !(entity instanceof Ghast) &&
               !(entity instanceof HappyGhast);
    }

    /**
     * Checks if an entity is active. If not, check for immunities once per second.
     *
     * @param entity: The ticking entity
     * @return Boolean: whether the entity should tick.
     */
    public static boolean checkIfActive(Entity entity, int currentTick) {
        ActivationRangeConfig config = Config.get().activationRange();
        if (shouldTick(entity, config)) {
            entity.servercore$setActivatedTick(currentTick);
            return true;
        }

        boolean active = entity.servercore$getActivatedTick() >= currentTick;
        if (!active) {
            final int inactiveTicks = currentTick - entity.servercore$getActivatedTick() - 1;
            if (inactiveTicks % 20 == 0) {
                // Check immunities every 20 inactive ticks.
                final int immunity = checkEntityImmunities(entity, currentTick, config);
                if (immunity >= 0) {
                    entity.servercore$setActivatedTick(currentTick + immunity);
                    return true;
                }
            }

            final int tickInterval = entity.servercore$getActivationType().tickInterval();
            if (tickInterval > 0 && inactiveTicks % tickInterval == 0) {
                return true;
            }
        }
        return active;
    }

    private static boolean shouldTick(Entity entity, ActivationRangeConfig config) {
        return !config.enabled() || entity.servercore$isExcluded() || entity.isOnPortalCooldown()
               || (entity.portalProcess != null && !entity.portalProcess.hasExpired()) // Entities in portals
               || (entity.tickCount < 200 && (entity.servercore$getActivationType() == config.defaultActivationType() || config.tickNewEntities())) // New entities
               || (entity instanceof Leashable leashable && leashable.getLeashData() != null && leashable.getLeashData().leashHolder instanceof Player) // Player leashed mobs
               || (entity instanceof LivingEntity living && living.hurtTime > 0); // Attacked mobs
    }

    private static int checkInactiveWakeup(Entity entity, int currentTick) {
        int wakeupInterval = entity.servercore$getActivationType().wakeupInterval();
        if (wakeupInterval > 0 && currentTick - entity.servercore$getActivatedTick() >= wakeupInterval * 20L) {
            return 100;
        }

        return -1;
    }
}