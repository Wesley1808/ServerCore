package me.wesley1808.servercore.common.config.data.activation_range;

import com.google.common.collect.Lists;
import me.wesley1808.servercore.common.activation_range.EntityTypeIdTest;
import me.wesley1808.servercore.common.activation_range.EntityTypeTests;
import me.wesley1808.servercore.common.config.impl.activation_range.CustomActivationTypeImpl;
import me.wesley1808.servercore.common.config.serialization.EntityTypeTestSerializer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.entity.EntityTypeTest;
import space.arim.dazzleconf.annote.ConfComments;
import space.arim.dazzleconf.annote.ConfDefault.DefaultBoolean;
import space.arim.dazzleconf.annote.ConfDefault.DefaultInteger;
import space.arim.dazzleconf.annote.ConfDefault.DefaultObject;
import space.arim.dazzleconf.annote.ConfKey;
import space.arim.dazzleconf.annote.ConfSerialisers;
import space.arim.dazzleconf.annote.SubSection;
import space.arim.dazzleconf.sorter.AnnotationBasedSorter.Order;

import java.util.List;

@ConfSerialisers(EntityTypeTestSerializer.class)
public interface ActivationRangeConfig {
    @Order(1)
    @ConfKey("enabled")
    @DefaultBoolean(false)
    @ConfComments("Enables activation range.")
    boolean enabled();

    @Order(2)
    @ConfKey("tick-new-entities")
    @DefaultBoolean(true)
    @ConfComments({
            "Briefly ticks entities newly added to the world for 10 seconds (includes both spawning and loading).",
            "This gives them a chance to properly immunize when they are spawned if they should be. Can be helpful for mobfarms."
    })
    boolean tickNewEntities();

    @Order(3)
    @ConfKey("use-vertical-range")
    @DefaultBoolean(false)
    @ConfComments({
            "Enables vertical range checks. By default, activation ranges only work horizontally.",
            "This can greatly improve performance on taller worlds, but might break a few very specific ai-based mobfarms."
    })
    boolean useVerticalRange();

    @Order(4)
    @ConfKey("villager-tick-panic")
    @DefaultBoolean(true)
    @ConfComments("Allows villagers to tick regardless of the activation range when panicking.")
    boolean villagerTickPanic();

    @Order(5)
    @ConfKey("villager-work-immunity-after")
    @DefaultInteger(20)
    @ConfComments("The time in seconds that a villager needs to be inactive for before obtaining work immunity (if it has work tasks).")
    int villagerWorkImmunityAfter();

    @Order(6)
    @ConfKey("villager-work-immunity-for")
    @DefaultInteger(20)
    @ConfComments("The amount of ticks an inactive villager will wake up for when it has work immunity.")
    int villagerWorkImmunityFor();

    @Order(7)
    @ConfKey("excluded-entity-types")
    @DefaultObject("defaultExcludedEntityTypes")
    @ConfComments({
            "A list of entity matchers to exclude entities from activation range checks.",
            "► Entity matchers accept the following formats:",
            "  - Entity type matching    |   Uses the entity type's identifier.  |  'minecraft:zombie' matches zombies, but for example not husks or drowned.",
            "  - Typeof class matching   |   Uses the 'typeof:' prefix.          |  'typeof:monster' matches all monsters.",
            "► Available typeof classes: mob, monster, raider, neutral, ambient, animal, water_animal, villager, projectile.",
            "► Entity type matching supports wildcards at the end of the identifier path (namespace:path):",
            "  - 'mod:*' can be used to match all entities from a mod.",
            "  - 'minecraft:pig*' can be used to match `minecraft:pig`, `minecraft:piglin` and `minecraft:piglin_brute`."
    })
    List<EntityTypeTest<? super Entity, ?>> excludedEntityTypes();

    @Order(8)
    @SubSection
    @ConfKey("default-activation-type")
    @ConfComments({
            "The activation type that will get assigned to any entity that doesn't have a custom activation type.",
            "► activation-range = The range an entity is required to be in from a player to be activated.",
            "► tick-interval = The interval between 'active' ticks whilst the entity is inactive. Negative values will disable these active ticks.",
            "► wakeup-interval = The interval between inactive entity wakeups in seconds.",
            "► extra-height-up = Allows entities to be ticked when far above the player when vertical range is in use.",
            "► extra-height-down = Allows entities to be ticked when far below the player when vertical range is in use."
    })
    ActivationType defaultActivationType();

    @Order(9)
    @ConfKey("custom-activation-types")
    @DefaultObject("defaultActivationTypes")
    @ConfComments({
            "A list of custom activation types.",
            "► name = The name of the activation type.",
            "► entity-matcher = A list of conditions to filter entities. Only one of these conditions needs to be met for an entity to match.",
            "  - If an entity matches multiple activation types, the one highest in the list will be used. ",
            "  - These conditions accept the same formats as excluded-entity-types."
    })
    List<@SubSection CustomActivationType> activationTypes();

    static List<EntityTypeIdTest> defaultExcludedEntityTypes() {
        return Lists.newArrayList(
                EntityTypeIdTest.of(EntityTypes.HOPPER_MINECART),
                EntityTypeIdTest.of(EntityTypes.WARDEN),
                EntityTypeIdTest.of(EntityTypes.GHAST)
        );
    }

    static List<CustomActivationType> defaultActivationTypes() {
        return Lists.newArrayList(
                new CustomActivationTypeImpl("raider",
                        Lists.newArrayList(EntityTypeTests.RAIDER),
                        48, 20, 20, true, false
                ),
                new CustomActivationTypeImpl("water",
                        Lists.newArrayList(EntityTypeTests.WATER_ANIMAL),
                        16, 20, 60, false, false
                ),
                new CustomActivationTypeImpl("villager",
                        Lists.newArrayList(EntityTypeTests.VILLAGER),
                        16, 20, 30, false, false
                ),
                new CustomActivationTypeImpl("zombie",
                        Lists.newArrayList(EntityTypes.ZOMBIE, EntityTypes.HUSK),
                        16, 20, 20, true, false
                ),
                new CustomActivationTypeImpl("monster-below",
                        Lists.newArrayList(EntityTypes.CREEPER, EntityTypes.SLIME, EntityTypes.MAGMA_CUBE, EntityTypes.HOGLIN),
                        32, 20, 20, true, true
                ),
                new CustomActivationTypeImpl("flying-monster",
                        Lists.newArrayList(EntityTypes.GHAST, EntityTypes.PHANTOM),
                        48, 20, 20, true, false
                ),
                new CustomActivationTypeImpl("monster",
                        Lists.newArrayList(EntityTypeTests.MONSTER),
                        32, 20, 20, true, false
                ),
                new CustomActivationTypeImpl("animal",
                        Lists.newArrayList(EntityTypeTests.ANIMAL, EntityTypeTests.AMBIENT),
                        16, 20, 60, false, false
                ),
                new CustomActivationTypeImpl("creature",
                        Lists.newArrayList(EntityTypeTests.MOB),
                        24, 20, 30, false, false
                )
        );
    }
}
