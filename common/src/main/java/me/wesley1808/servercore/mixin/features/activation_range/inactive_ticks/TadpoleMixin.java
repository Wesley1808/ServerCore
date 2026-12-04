package me.wesley1808.servercore.mixin.features.activation_range.inactive_ticks;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Tadpole.class)
public abstract class TadpoleMixin extends AbstractFish {
    @Shadow
    private int age;

    private TadpoleMixin(EntityType<? extends AbstractFish> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    protected abstract void setAge(int newAge);

    @Shadow
    public abstract boolean isAgeLocked();

    @Override
    public void servercore$inactiveTick() {
        super.servercore$inactiveTick();

        if (!this.isAgeLocked()) {
            this.setAge(this.age + 1);
        }
    }
}
