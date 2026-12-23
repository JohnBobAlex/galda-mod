package ru.tirro.galda;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

import java.util.List;

/** A friendly, non-combat Galda NPC. */
public class GaldaEntity extends PathfinderMob {
    private static final List<String> LINES = List.of(
            "Чо маме — чо папе!",
            "Чо деду — по мопеду!",
            "Галда на районе. Все спокойно.",
            "Золотишко подъехало!",
            "Не мешай легенде сиять!",
            "Чо бабке — в тапки!"
    );

    private int tossCooldown = 20 * 9;
    private int phraseCooldown = 20 * 13;

    public GaldaEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setCustomName(Component.literal("Галда"));
        setCustomNameVisible(true);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }

        tossCooldown--;
        if (tossCooldown <= 0) {
            tossCooldown = 20 * 10 + random.nextInt(20 * 8);
            Player nearbyPlayer = level().getNearestPlayer(
                    getX(), getY(), getZ(), 12.0D, entity -> entity instanceof Player);
            if (nearbyPlayer != null) {
                tossGoldForShow(nearbyPlayer);
            }
        }

        phraseCooldown--;
        if (phraseCooldown <= 0) {
            phraseCooldown = 20 * 14 + random.nextInt(20 * 12);
            String line = LINES.get(random.nextInt(LINES.size()));
            for (ServerPlayer player : serverLevel.getPlayers(
                    player -> player.distanceToSqr(this) <= 14.0D * 14.0D)) {
                player.displayClientMessage(Component.literal("§6[Галда] §f" + line), false);
            }
        }
    }

    /** Tosses a harmless visual ingot; the projectile disappears on impact and deals no damage. */
    private void tossGoldForShow(Player target) {
        GoldIngotProjectile gold = new GoldIngotProjectile(level(), this);
        gold.setPos(getX(), getEyeY() - 0.15D, getZ());

        double dx = target.getX() - getX();
        double dy = target.getY(0.5D) - gold.getY();
        double dz = target.getZ() - getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        gold.shoot(dx, dy + horizontalDistance * 0.12D, dz, 0.9F, 2.0F);
        level().playSound(
                null,
                blockPosition(),
                GaldaMod.GOLD_THROW.get(),
                SoundSource.NEUTRAL,
                1.0F,
                0.94F + random.nextFloat() * 0.12F
        );
        level().addFreshEntity(gold);
    }
}
