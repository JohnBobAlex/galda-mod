package ru.tirro.galda;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;\nimport net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class GaldaEntity extends Monster implements RangedAttackMob {
    private static final List<String> LINES = List.of(
            "Чо маме — чо папе!",
            "Чо деду — по мопеду!",
            "Галда на районе. Все спокойно.",
            "Золотишко подъехало!",
            "Не мешай легенде сиять!",
            "Чо бабке — в тапки!"
    );
    private int phraseCooldown = 180;

    public GaldaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setCustomName(Component.literal("Галда"));
        setCustomNameVisible(true);
        xpReward = 12;
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }
    @Override protected void registerGoals() {
        goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0D, 35, 18.0F));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }
    @Override public void performRangedAttack(LivingEntity target, float distanceFactor) {
        GoldIngotProjectile gold = new GoldIngotProjectile(level(), this);
        double dx = target.getX() - getX();
        double dy = target.getY(0.3333333333333333D) - gold.getY();
        double dz = target.getZ() - getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        gold.shoot(dx, dy + horizontal * 0.12D, dz, 1.35F, 2.0F);
        level().playSound(null, blockPosition(), GaldaMod.GOLD_THROW.get(), SoundSource.HOSTILE, 1.0F, 1.0F);\n        level().addFreshEntity(gold);
    }
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && --phraseCooldown <= 0) {
            phraseCooldown = 260 + random.nextInt(260);
            if (level() instanceof net.minecraft.server.level.ServerLevel server) {
                for (ServerPlayer player : server.getPlayers(p -> p.distanceToSqr(this) < 14 * 14)) {
                    player.displayClientMessage(Component.literal("§6[Галда] §f" +
                            LINES.get(random.nextInt(LINES.size()))), false);
                }
            }
        }
    }
}
