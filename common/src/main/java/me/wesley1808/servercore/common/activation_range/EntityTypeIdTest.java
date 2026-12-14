package me.wesley1808.servercore.common.activation_range;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.entity.EntityTypeTest;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public final class EntityTypeIdTest implements EntityTypeTest<Entity, Entity> {
    private final Identifier id;
    private final boolean wildcard;

    public EntityTypeIdTest(Identifier id, boolean wildcard) {
        this.id = id;
        this.wildcard = wildcard;
    }

    public static EntityTypeIdTest of(EntityType<?> type) {
        return of(EntityType.getKey(type));
    }

    public static EntityTypeIdTest of(Identifier id) {
        return new EntityTypeIdTest(id, false);
    }

    public String serialize() {
        String serialized = this.id.toString();
        if (this.wildcard) {
            serialized += '*';
        }
        return serialized;
    }

    @Override
    public @Nullable Entity tryCast(Entity entity) {
        Identifier id = EntityType.getKey(entity.getType());
        return this.matches(id) ? entity : null;
    }

    private boolean matches(Identifier id) {
        return Objects.equals(id.getNamespace(), this.id.getNamespace()) && this.pathMatches(id.getPath());
    }

    private boolean pathMatches(String path) {
        String cmpPath = this.id.getPath();
        if (cmpPath.isEmpty()) {
            // Only possible if path has a wildcard, otherwise config will reject it
            return true;
        }
        return this.wildcard ? path.startsWith(cmpPath) : Objects.equals(path, cmpPath);
    }

    @Override
    public Class<? extends Entity> getBaseClass() {
        return Entity.class;
    }
}
