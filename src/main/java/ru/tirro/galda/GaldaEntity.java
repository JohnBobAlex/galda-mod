package ru.tirro.galda;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Random;

public class GaldaEntity extends Zombie {
    private static final List<String> LINES = List.of(
            "Чо маме — чо папе!",
            "Галда на районе. Все спокойно.",
            "Чо деду — по мопеду!",
            "Я не зомби, я легенда.",
            "Галда одобряет этот биом."
    );
    private int jokeCooldown = 100;

    public GaldaEntity(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
        this.setCustomName(Component.literal("Галда"));
        this.setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && --jokeCooldown <= 0) {
            jokeCooldown = 240 + random.nextInt(240);
            if (level() instanceof ServerLevel serverLevel) {
                serverLevel.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(10.0D))
                        .forEach(player -> player.displayClientMessage(
                                Component.literal("§a[Галда] §f" + LINES.get(random.nextInt(LINES.size()))),
                                false));
            }
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }
}
