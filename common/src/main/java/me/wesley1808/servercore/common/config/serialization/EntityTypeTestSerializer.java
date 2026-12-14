package me.wesley1808.servercore.common.config.serialization;

import me.wesley1808.servercore.common.activation_range.EntityTypeIdTest;
import me.wesley1808.servercore.common.activation_range.EntityTypeTests;
import net.minecraft.IdentifierException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.entity.EntityTypeTest;
import space.arim.dazzleconf.error.BadValueException;
import space.arim.dazzleconf.serialiser.Decomposer;
import space.arim.dazzleconf.serialiser.FlexibleType;
import space.arim.dazzleconf.serialiser.ValueSerialiser;

import java.util.Optional;

@SuppressWarnings("rawtypes")
public class EntityTypeTestSerializer implements ValueSerialiser<EntityTypeTest> {
    private static final String TYPEOF_PREFIX = "typeof:";

    @Override
    public Class<EntityTypeTest> getTargetClass() {
        return EntityTypeTest.class;
    }

    @Override
    public EntityTypeTest deserialise(FlexibleType flexibleType) throws BadValueException {
        String value = flexibleType.getString();
        if (value.startsWith(TYPEOF_PREFIX)) {
            return this.deserializeClassMatcher(flexibleType, value);
        }

        Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.tryParse(value));
        if (type.isPresent()) {
            return type.get();
        }

        return this.deserializeTypeIdTest(flexibleType, value);
    }

    private EntityTypeTest deserializeClassMatcher(FlexibleType flexibleType, String value) throws BadValueException {
        EntityTypeTest<?, ?> test = EntityTypeTests.get(value.substring(TYPEOF_PREFIX.length()));
        if (test == null) {
            throw flexibleType.badValueExceptionBuilder()
                    .message("Unknown typeof class matcher: " + value)
                    .build();
        }
        return test;
    }

    private EntityTypeIdTest deserializeTypeIdTest(FlexibleType flexibleType, String value) throws BadValueException {
        if (value.isEmpty()) {
            throw flexibleType.badValueExceptionBuilder()
                    .message("Identifier must not be empty")
                    .build();
        }

        String sanitized = value;
        boolean wildcard = false;
        int lastCharIndex = value.length() - 1;
        if (value.charAt(lastCharIndex) == '*') {
            wildcard = true;
            sanitized = value.substring(0, lastCharIndex);
        }

        Identifier id;
        try {
            id = Identifier.parse(sanitized);
        } catch (IdentifierException ex) {
            throw flexibleType.badValueExceptionBuilder()
                    .message(ex.getMessage())
                    .build();
        }

        if (!wildcard && id.getPath().isEmpty()) {
            throw flexibleType.badValueExceptionBuilder()
                    .message("Identifier path must not be empty")
                    .build();
        }

        return new EntityTypeIdTest(id, wildcard);
    }

    @Override
    public Object serialise(EntityTypeTest value, Decomposer decomposer) {
        if (value instanceof EntityType<?> type) {
            return EntityType.getKey(type).toString();
        }

        if (value instanceof EntityTypeIdTest typeIdTest) {
            return typeIdTest.serialize();
        }

        return TYPEOF_PREFIX + EntityTypeTests.getKey(value);
    }
}
