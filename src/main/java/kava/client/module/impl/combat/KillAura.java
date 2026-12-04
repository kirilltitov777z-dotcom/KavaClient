package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.ModuleManager;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.ModeSetting;
import kava.client.module.setting.MultiBoxSetting;
import kava.client.module.setting.SliderSetting;
import kava.client.util.AntiBot;
import kava.client.util.CombatUtil;
import kava.client.util.FriendManager;
import kava.client.util.InvUtil;
import kava.client.util.SpookyV3Rotator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * KillAura. Единственная ротация — SpookyTime V3 (порт pub.godweer.cc).
 * Никаких Rich / Smooth / Snap / джиттера — только саккады, дрейф и задержки V3.
 */
public class KillAura extends Module {
    public static LivingEntity target;

    /** Последние углы, которые мы поставили — читают HUD и соседние модули. */
    public static float rotateYaw;
    public static float rotatePitch;

    private float lastSentYaw;
    private float lastSentPitch;

    private long lastAttackMs;
    private final SpookyV3Rotator spooky = new SpookyV3Rotator();

    public final ModeSetting sortingMode = new ModeSetting("Сортировка", "Дистанция",
            "Дистанция", "Здоровье", "Поле зрения");

    public final ModeSetting sprintReset = new ModeSetting("Сброс спринта", "Легит",
            "Нет", "Легит", "Пакет");

    public final SliderSetting attackDistance = new SliderSetting("Дистанция", 3.2F, 2.5F, 6.0F, 0.1F);
    public final SliderSetting cps = new SliderSetting("CPS", 10.0F, 1.0F, 20.0F, 1.0F);
    public final SliderSetting hitChance = new SliderSetting("Шанс попадания %", 100.0F, 10.0F, 100.0F, 5.0F);

    public final MultiBoxSetting targetFilters = new MultiBoxSetting("Цели",
            new BooleanSetting("Игроки", true),
            new BooleanSetting("Мобы", true),
            new BooleanSetting("Животные", false),
            new BooleanSetting("Невидимки", true),
            new BooleanSetting("Только враги", true));

    public final MultiBoxSetting featureSettings = new MultiBoxSetting("Настройки",
            new BooleanSetting("Умные криты", false),
            new BooleanSetting("Сквозь стены", false),
            new BooleanSetting("Не бить при еде", true),
            new BooleanSetting("Бить только в прицел", true),
            new BooleanSetting("Автопрыжок для критов", true),
            new BooleanSetting("Ломать щит", true),
            new BooleanSetting("Плавный корпус", true));

    public KillAura() {
        super("KillAura", "Автоатака — только SpookyTime V3", Category.COMBAT);
        addSettings(sortingMode, sprintReset, attackDistance, cps, hitChance,
                targetFilters, featureSettings);
    }

    public static LivingEntity getTarget() {
        return target;
    }

    /** true, если KillAura сейчас крутит ротацию — остальным модулям уступаем. */
    public static boolean ownsRotation() {
        Module module = ModuleManager.get("KillAura");
        return module != null && module.isEnabled() && target != null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) {
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        target = findBestTarget();

        long now = System.currentTimeMillis();
        long sinceAttack = lastAttackMs == 0L ? 99_999L : now - lastAttackMs;
        long delay = (long) (1000.0D / Math.max(1.0D, cps.getValue()));
        boolean attackLikely = sinceAttack >= delay;

        if (target == null) {
            // Нет цели — взгляд вообще не трогаем, мышь у игрока.
            rotateYaw = mc.player.getYaw();
            rotatePitch = mc.player.getPitch();
            lastSentYaw = rotateYaw;
            lastSentPitch = rotatePitch;
            spooky.reset();
            return;
        }

        // SpookyTime V3: сам считает шаги, дрейф и саккады по живой цели
        spooky.tick(mc.player, target, target.getEyePos(), attackLikely);
        if (spooky.updated) {
            rotateYaw = spooky.yaw;
            rotatePitch = spooky.pitch;
            applyToPlayer();
        }

        if (!attackLikely) {
            return;
        }
        if (featureSettings.get("Бить только в прицел") && !aimedAt(target)) {
            return;
        }
        if (!canAttack(target)) {
            return;
        }

        // Сброс спринта до удара (иначе часть ударов — с мылом на сервере)
        sprintReset();

        Module autoSword = ModuleManager.get("AutoSword");
        if (autoSword != null && autoSword.isEnabled()) {
            ((AutoSword) autoSword).prepareWeapon();
        }

        if (featureSettings.get("Ломать щит") && target.isUsingItem()) {
            breakShieldWithAxe();
        }

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        lastAttackMs = now;
    }

    /** Взгляд доведён до цели? */
    private boolean aimedAt(LivingEntity living) {
        float[] angles = CombatUtil.rotationsTo(living);
        float yawDiff = Math.abs(MathHelper.wrapDegrees(angles[0] - rotateYaw));
        float pitchDiff = Math.abs(MathHelper.wrapDegrees(angles[1] - rotatePitch));
        return yawDiff <= 12.0F && pitchDiff <= 10.0F;
    }

    private boolean canAttack(LivingEntity living) {
        if (featureSettings.get("Не бить при еде") && mc.player.isUsingItem()
                && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
            return false;
        }

        if (mc.player.getAttackCooldownProgress(0.5F) < 0.9F) {
            return false;
        }

        if (featureSettings.get("Умные криты")) {
            if (!inCritState()) {
                if (featureSettings.get("Автопрыжок для критов") && mc.player.isOnGround()) {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.42D, mc.player.getVelocity().z);
                }
                return false;
            }
        }

        if (hitChance.getValue() < 100.0F && Math.random() * 100.0D > hitChance.getValue()) {
            return false;
        }
        return true;
    }

    private boolean inCritState() {
        return !mc.player.isOnGround()
                && mc.player.fallDistance > 0.0F
                && !mc.player.isTouchingWater()
                && !mc.player.isClimbing()
                && mc.player.getStatusEffect(StatusEffects.LEVITATION) == null
                && !mc.player.getAbilities().flying;
    }

    private void sprintReset() {
        String mode = sprintReset.getValue();
        if ("Нет".equals(mode)) {
            return;
        }
        if ("Легит".equals(mode)) {
            if (mc.player.isSprinting()) {
                mc.options.sprintKey.setPressed(false);
                mc.player.setSprinting(false);
            }
            return;
        }
        if (mc.getNetworkHandler() != null) {
            mc.player.setSprinting(false);
            mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket(
                    mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.STOP_SPRINTING));
            mc.getNetworkHandler().sendPacket(new net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket(
                    mc.player, net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode.START_SPRINTING));
        }
    }

    /** Если цель держит щит — достаём топор (удар топором сбивает щит). */
    private void breakShieldWithAxe() {
        int axe = InvUtil.findHotbarSlot(stack -> stack.getItem() instanceof AxeItem);
        if (axe >= 0) {
            InvUtil.selectSlot(axe);
        }
    }

    // ===================== ПОИСК ЦЕЛИ =====================

    private double effectiveRange() {
        double range = attackDistance.getValue();
        Module reach = ModuleManager.get("Reach");
        if (reach != null && reach.isEnabled()) {
            range += ((kava.client.module.impl.combat.Reach) reach).getBonus();
        }
        return range;
    }

    private double hitBoxExpand() {
        Module hitBox = ModuleManager.get("HitBox");
        if (hitBox != null && hitBox.isEnabled()) {
            return ((kava.client.module.impl.combat.HitBox) hitBox).getExpand();
        }
        return 0.0D;
    }

    private LivingEntity findBestTarget() {
        double range = effectiveRange();
        double expand = hitBoxExpand();

        List<LivingEntity> candidates = new ArrayList<>();
        Box box = mc.player.getBoundingBox().expand(range + 1.0D + expand);
        for (Entity entity : mc.world.getOtherEntities(mc.player, box)) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }
            if (!isValidTarget(living, range + expand)) {
                continue;
            }
            candidates.add(living);
        }

        if (candidates.isEmpty()) {
            return null;
        }
        sortTargets(candidates);
        return candidates.get(0);
    }

    private boolean isValidTarget(LivingEntity living, double range) {
        if (living == null || living == mc.player || !living.isAlive() || living.getHealth() <= 0.0F) {
            return false;
        }
        if (AntiBot.isBot(living)) {
            return false;
        }
        if (mc.player.distanceTo(living) > range) {
            return false;
        }
        if (!targetFilters.get("Невидимки") && living.isInvisible()) {
            return false;
        }
        if (!featureSettings.get("Сквозь стены") && !CombatUtil.canSee(mc.player, living)) {
            return false;
        }
        if (living instanceof PlayerEntity player) {
            if (FriendManager.isFriend(player.getName().getString())) {
                return false;
            }
            if (targetFilters.get("Только враги") && isTeammate(player)) {
                return false;
            }
            return targetFilters.get("Игроки");
        }
        if (living instanceof Monster) {
            return targetFilters.get("Мобы");
        }
        if (living instanceof AnimalEntity) {
            return targetFilters.get("Животные");
        }
        return targetFilters.get("Мобы");
    }

    private boolean isTeammate(PlayerEntity player) {
        Team mine = mc.world.getScoreboard().getScoreHolderTeam(mc.player.getName().getString());
        Team theirs = mc.world.getScoreboard().getScoreHolderTeam(player.getName().getString());
        return mine != null && mine == theirs;
    }

    private void sortTargets(List<LivingEntity> targets) {
        if (sortingMode.is("Здоровье")) {
            targets.sort(Comparator.comparingDouble(LivingEntity::getHealth));
            return;
        }
        if (sortingMode.is("Поле зрения")) {
            targets.sort(Comparator.comparingDouble(t -> CombatUtil.fovDiff(t, rotateYaw, rotatePitch)));
            return;
        }
        targets.sort(Comparator.comparingDouble(mc.player::distanceTo));
    }

    // ===================== ПРИМЕНЕНИЕ УГЛОВ =====================

    /** Плавный корпус — чистый визуальный обход, без лишних пакетов. */
    private void applyToPlayer() {
        mc.player.setYaw(rotateYaw);
        mc.player.setPitch(MathHelper.clamp(rotatePitch, -90.0F, 90.0F));
        lastSentYaw = rotateYaw;
        lastSentPitch = rotatePitch;

        mc.player.headYaw = rotateYaw;
        mc.player.prevHeadYaw = rotateYaw;

        if (!featureSettings.get("Плавный корпус")) {
            mc.player.bodyYaw = rotateYaw;
            mc.player.prevBodyYaw = rotateYaw;
            return;
        }

        float delta = MathHelper.wrapDegrees(rotateYaw - mc.player.bodyYaw);
        float bodyYaw = mc.player.bodyYaw + MathHelper.clamp(delta, -30.0F, 30.0F);
        mc.player.bodyYaw = bodyYaw;
        mc.player.prevBodyYaw = bodyYaw;
    }

    @Override
    protected void onEnable() {
        lastAttackMs = 0L;
        if (mc.player != null) {
            rotateYaw = mc.player.getYaw();
            rotatePitch = mc.player.getPitch();
            lastSentYaw = rotateYaw;
            lastSentPitch = rotatePitch;
        }
        spooky.reset();
    }

    @Override
    protected void onDisable() {
        target = null;
        spooky.reset();
        if (mc.player != null) {
            rotateYaw = mc.player.getYaw();
            rotatePitch = mc.player.getPitch();
        }
    }
}
