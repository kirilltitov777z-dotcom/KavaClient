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
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.scoreboard.Team;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * KillAura — порт Rich-логики (StrikeManager + LegitAngle) на yarn 1.21.4.
 *
 * Как считается:
 *  - ротация каждый тик берётся от ЖИВОГО yaw/pitch игрока (мышь не перебивается);
 *  - скорость доводки зависит от времени с последнего удара: сразу после удара доводка
 *    медленная (выглядит как человек), к моменту готовности — быстрая;
 *  - пока взгляд не доведён до цели — не бьём;
 *  - джиттер выключен по умолчанию (он и был причиной тряски).
 */
public class KillAura extends Module {
    public static LivingEntity target;

    public static float rotateYaw;
    public static float rotatePitch;

    private float lastSentYaw;
    private float lastSentPitch;

    private long lastAttackMs;
    private final SpookyTimeState spookyState = new SpookyTimeState();

    public final ModeSetting sortingMode = new ModeSetting("Сортировка", "Дистанция",
            "Дистанция", "Здоровье", "Поле зрения");

    public final ModeSetting rotationMode = new ModeSetting("Ротация", "Rich",
            "Rich", "Smooth", "Snap", "SpookyTime");

    public final ModeSetting sprintReset = new ModeSetting("Сброс спринта", "Легит",
            "Нет", "Легит", "Пакет");

    public final SliderSetting attackDistance = new SliderSetting("Дистанция", 3.2F, 2.5F, 6.0F, 0.1F);
    public final SliderSetting rotationSpeed = new SliderSetting("Скорость ротации", 28.0F, 1.0F, 180.0F, 1.0F);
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
            new BooleanSetting("Плавный корпус", true),
            new BooleanSetting("Джиттер", false));

    public KillAura() {
        super("KillAura", "Автоатака с ротациями (Rich-логика)", Category.COMBAT);
        addSettings(sortingMode, rotationMode, sprintReset, attackDistance, rotationSpeed,
                cps, hitChance, targetFilters, featureSettings);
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

        if (target == null) {
            // Нет цели — взгляд вообще не трогаем, мышь у игрока.
            rotateYaw = mc.player.getYaw();
            rotatePitch = mc.player.getPitch();
            lastSentYaw = rotateYaw;
            lastSentPitch = rotatePitch;
            spookyState.reset();
            return;
        }

        float[] targetAngles = CombatUtil.rotationsTo(target);
        applyRotation(targetAngles[0], targetAngles[1]);

        long now = System.currentTimeMillis();
        long sinceAttack = lastAttackMs == 0L ? 99_999L : now - lastAttackMs;
        long delay = (long) (1000.0D / Math.max(1.0D, cps.getValue()));
        if (sinceAttack < delay) {
            return;
        }

        if (featureSettings.get("Бить только в прицел") && !aimedAt(targetAngles)) {
            return;
        }

        if (!canAttack(target)) {
            return;
        }

        // Сброс спринта до удара (иначе часть ударов — с мылом на сервере)
        sprintReset();

        // Автовыбор оружия, если модуль включён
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
    private boolean aimedAt(float[] targetAngles) {
        float yawDiff = Math.abs(MathHelper.wrapDegrees(targetAngles[0] - rotateYaw));
        float pitchDiff = Math.abs(MathHelper.wrapDegrees(targetAngles[1] - rotatePitch));
        return yawDiff <= 9.0F && pitchDiff <= 7.0F;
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
                // Подскок, чтобы зайти в крит-состояние (падение + fallDistance > 0)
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
        // Пакетный режим: стоп спринта перед ударом, старт после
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
            range += ((Reach) reach).getBonus();
        }
        return range;
    }

    private double hitBoxExpand() {
        Module hitBox = ModuleManager.get("HitBox");
        if (hitBox != null && hitBox.isEnabled()) {
            return ((HitBox) hitBox).getExpand();
        }
        return 0.0D;
    }

    private LivingEntity findBestTarget() {
        double range = effectiveRange();
        double expand = hitBoxExpand();

        List<LivingEntity> candidates = new ArrayList<>();
        Box box = mc.player.getBoundingBox().expand(range + 1.0D + expand);
        for (Entity entity : mc.world.getOtherEntities(mc.player, box)) {
            if (!(entity instanceof LivingEntity)) {
                continue;
            }
            LivingEntity living = (LivingEntity) entity;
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

    // ===================== РОТАЦИЯ =====================

    private void applyRotation(float targetYaw, float targetPitch) {
        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();
        long now = System.currentTimeMillis();

        if (rotationMode.is("Rich")) {
            richRotation(currentYaw, currentPitch, targetYaw, targetPitch, now);
        } else if (rotationMode.is("Snap")) {
            rotateYaw = MathHelper.wrapDegrees(targetYaw);
            rotatePitch = MathHelper.clamp(targetPitch, -90.0F, 90.0F);
        } else if (rotationMode.is("SpookyTime")) {
            SpookyTimeRotation.RotationResult result = spookyState.calculate(
                    now, currentYaw, currentPitch, targetYaw, targetPitch,
                    lastSentYaw, lastSentPitch, 0.005, isEnabled(), true);
            if (result != null) {
                rotateYaw = result.yaw;
                rotatePitch = MathHelper.clamp(result.pitch, -90.0F, 90.0F);
            } else {
                rotateYaw = currentYaw;
                rotatePitch = currentPitch;
            }
        } else {
            // Smooth
            float speed = rotationSpeed.getValue();
            rotateYaw = CombatUtil.smooth(currentYaw, targetYaw, speed);
            rotatePitch = MathHelper.clamp(CombatUtil.smooth(currentPitch, targetPitch, speed), -90.0F, 90.0F);
        }

        applyToPlayer();
        spookyState.resetOnTarget();
    }

    /**
     * LegitAngle из Rich: шаг к цели ограничен "линией" до цели, а множитель
     * берётся от времени с последнего удара — после удара наводка медленная,
     * к моменту готовности к удару — быстрая. Джиттер опционален (по умолчанию выкл).
     */
    private void richRotation(float currentYaw, float currentPitch, float targetYaw, float targetPitch, long now) {
        float yawDelta = MathHelper.wrapDegrees(targetYaw - currentYaw);
        float pitchDelta = MathHelper.wrapDegrees(targetPitch - currentPitch);

        float difference = (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
        if (difference < 0.001F) {
            rotateYaw = targetYaw;
            rotatePitch = MathHelper.clamp(targetPitch, -90.0F, 90.0F);
            return;
        }

        long sinceAttack = lastAttackMs == 0L ? 99_999L : now - lastAttackMs;
        float speed;
        if (sinceAttack < 250L) {
            speed = 0.10F;
        } else if (sinceAttack < 350L) {
            speed = 0.18F;
        } else if (sinceAttack < 500L) {
            speed = 0.35F;
        } else {
            speed = 0.75F;
        }

        long delay = (long) (1000.0D / Math.max(1.0D, cps.getValue()));
        boolean readyToHit = sinceAttack >= delay;

        float lineYaw = (Math.abs(yawDelta) / difference) * (readyToHit ? 360.0F : 140.0F);
        float linePitch = (Math.abs(pitchDelta) / difference) * 180.0F;

        float moveYaw = MathHelper.clamp(yawDelta, -lineYaw, lineYaw);
        float movePitch = MathHelper.clamp(pitchDelta, -linePitch, linePitch);

        float jitterYaw = 0.0F;
        float jitterPitch = 0.0F;
        if (featureSettings.get("Джиттер")) {
            jitterYaw = (float) (3.0D * Math.sin(now / 85.0D));
            jitterPitch = (float) (2.0D * Math.cos(now / 85.0D));
        }

        rotateYaw = currentYaw + moveYaw * speed + jitterYaw;
        rotatePitch = MathHelper.clamp(currentPitch + movePitch * speed + jitterPitch, -90.0F, 90.0F);
    }

    private void applyToPlayer() {
        mc.player.setYaw(rotateYaw);
        mc.player.setPitch(MathHelper.clamp(rotatePitch, -90.0F, 90.0F));
        lastSentYaw = rotateYaw;
        lastSentPitch = rotatePitch;

        if (!featureSettings.get("Плавный корпус")) {
            mc.player.headYaw = rotateYaw;
            mc.player.prevHeadYaw = rotateYaw;
            mc.player.bodyYaw = rotateYaw;
            mc.player.prevBodyYaw = rotateYaw;
            return;
        }

        float delta = MathHelper.wrapDegrees(rotateYaw - mc.player.bodyYaw);
        float step = Math.max(1.0F, rotationSpeed.getValue() * 0.5F);
        float bodyYaw = mc.player.bodyYaw + MathHelper.clamp(delta, -step, step);

        mc.player.headYaw = rotateYaw;
        mc.player.prevHeadYaw = rotateYaw;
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
        spookyState.reset();
    }

    @Override
    protected void onDisable() {
        target = null;
        if (mc.player != null) {
            rotateYaw = mc.player.getYaw();
            rotatePitch = mc.player.getPitch();
        }
    }

    // ================== SPOOKY TIME ==================
    private static class SpookyTimeState {
        private static final long HOLD_LAST_ROTATION_MS = 20L;
        private static final long RETURN_DURATION_MS = 70L;

        private boolean returningToPreviousRotation = false;
        private long holdUntilTimeMs = 0L;
        private boolean smoothingBackToPreviousRotation = false;
        private long smoothingStartTimeMs = 0L;
        private float savedStartYaw = 0.0f;
        private float savedStartPitch = 0.0f;
        private float savedEndYaw = 0.0f;
        private float savedEndPitch = 0.0f;
        private boolean hadTargetOnPreviousTick = false;
        private boolean moduleEnabledOnPreviousTick = false;

        public void reset() {
            returningToPreviousRotation = false;
            holdUntilTimeMs = 0L;
            smoothingBackToPreviousRotation = false;
            smoothingStartTimeMs = 0L;
            hadTargetOnPreviousTick = false;
            moduleEnabledOnPreviousTick = false;
        }

        public void resetOnTarget() {
            hadTargetOnPreviousTick = true;
            moduleEnabledOnPreviousTick = true;
            returningToPreviousRotation = false;
            holdUntilTimeMs = 0L;
            smoothingBackToPreviousRotation = false;
            smoothingStartTimeMs = 0L;
        }

        public SpookyTimeRotation.RotationResult calculate(
                long currentTimeMs,
                float currentYaw,
                float currentPitch,
                float targetYaw,
                float targetPitch,
                float lastServerYaw,
                float lastServerPitch,
                double mouseStep,
                boolean moduleEnabled,
                boolean hasTarget
        ) {
            currentYaw = validateAngle(currentYaw);
            currentPitch = validateAngle(currentPitch);
            targetYaw = validateAngle(targetYaw);
            targetPitch = validateAngle(targetPitch);
            lastServerYaw = validateAngle(lastServerYaw);
            lastServerPitch = validateAngle(lastServerPitch);

            boolean hasCombatTarget = moduleEnabled && hasTarget;

            if (!hasCombatTarget) {
                boolean targetWasLost = hadTargetOnPreviousTick;
                boolean moduleWasDisabled = moduleEnabledOnPreviousTick && !moduleEnabled;

                if ((targetWasLost || moduleWasDisabled) && !returningToPreviousRotation && !smoothingBackToPreviousRotation) {
                    returningToPreviousRotation = true;
                    holdUntilTimeMs = currentTimeMs + HOLD_LAST_ROTATION_MS;
                    smoothingBackToPreviousRotation = false;
                    smoothingStartTimeMs = 0L;
                    savedStartYaw = currentYaw;
                    savedStartPitch = currentPitch;
                    savedEndYaw = targetYaw;
                    savedEndPitch = targetPitch;
                }

                hadTargetOnPreviousTick = false;
                moduleEnabledOnPreviousTick = moduleEnabled;

                if (returningToPreviousRotation && currentTimeMs < holdUntilTimeMs) {
                    return snapToMouseStep(savedStartYaw, savedStartPitch, mouseStep, lastServerYaw, lastServerPitch);
                }

                if (returningToPreviousRotation && !smoothingBackToPreviousRotation) {
                    smoothingBackToPreviousRotation = true;
                    smoothingStartTimeMs = currentTimeMs;
                }

                if (!smoothingBackToPreviousRotation) {
                    return snapToMouseStep(targetYaw, targetPitch, mouseStep, lastServerYaw, lastServerPitch);
                }

                float returnProgress = clamp((currentTimeMs - smoothingStartTimeMs) / (float) RETURN_DURATION_MS, 0.0f, 1.0f);
                float easedProgress = returnProgress * (0.5f + 0.5f * returnProgress);

                float interpolatedYaw = lerpAngle(easedProgress, savedStartYaw, savedEndYaw);
                float interpolatedPitch = clamp(lerp(easedProgress, savedStartPitch, savedEndPitch), -89.0f, 90.0f);

                if (returnProgress >= 1.0f) {
                    returningToPreviousRotation = false;
                    holdUntilTimeMs = 0L;
                    smoothingBackToPreviousRotation = false;
                    smoothingStartTimeMs = 0L;
                }

                return snapToMouseStep(interpolatedYaw, interpolatedPitch, mouseStep, lastServerYaw, lastServerPitch);
            }

            float yawDelta = wrapDegrees(targetYaw - currentYaw);
            float pitchDelta = wrapDegrees(targetPitch - currentPitch);

            float totalDelta = (float) Math.hypot(Math.abs(yawDelta), Math.abs(pitchDelta));
            if (totalDelta < 0.0001f) {
                totalDelta = 0.0001f;
            }

            float maxYawStep = Math.abs(yawDelta / totalDelta) * 130.0f;
            float maxPitchStep = Math.abs(pitchDelta / totalDelta) * 130.0f;

            float baseYaw = lerp(0.85f, currentYaw, currentYaw + clamp(yawDelta, -maxYawStep, maxYawStep));
            float basePitch = lerp(0.85f, currentPitch, currentPitch + clamp(pitchDelta, -maxPitchStep, maxPitchStep));

            float yawNoise = (float) (0.6 * Math.sin(currentTimeMs / 160.0));
            float pitchNoise = (float) (0.3 * Math.cos(currentTimeMs / 160.0));

            float finalYaw = baseYaw + yawNoise;
            float finalPitch = clamp(basePitch + pitchNoise, -89.0f, 90.0f);

            return snapToMouseStep(finalYaw, finalPitch, mouseStep, lastServerYaw, lastServerPitch);
        }

        private SpookyTimeRotation.RotationResult snapToMouseStep(
                float targetYaw,
                float targetPitch,
                double mouseStep,
                float lastServerYaw,
                float lastServerPitch
        ) {
            if (mouseStep <= 0.0) {
                return new SpookyTimeRotation.RotationResult(targetYaw, targetPitch, 0.0, 0.0, 0.0);
            }

            float snappedYaw = quantize(targetYaw, lastServerYaw, mouseStep, true);
            float snappedPitch = quantize(targetPitch, lastServerPitch, mouseStep, false);

            return new SpookyTimeRotation.RotationResult(
                    snappedYaw,
                    clamp(snappedPitch, -90.0f, 90.0f),
                    0.0, 0.0, 0.0
            );
        }

        private float quantize(float targetValue, float previousValue, double step, boolean wrapAngle) {
            float deltaValue = wrapAngle ? wrapDegrees(targetValue - previousValue) : (targetValue - previousValue);
            return previousValue + Math.round(deltaValue / (float) step) * (float) step;
        }

        private float clamp(float value, float minValue, float maxValue) {
            return Math.max(minValue, Math.min(maxValue, value));
        }

        private float lerp(float progress, float startValue, float endValue) {
            return startValue + progress * (endValue - startValue);
        }

        private float lerpAngle(float progress, float startAngle, float endAngle) {
            return startAngle + progress * wrapDegrees(endAngle - startAngle);
        }

        private float wrapDegrees(float angle) {
            if (Float.isNaN(angle) || Float.isInfinite(angle)) return 0.0f;
            float wrappedAngle = angle % 360.0f;
            if (wrappedAngle >= 180.0f) {
                wrappedAngle -= 360.0f;
            }
            if (wrappedAngle < -180.0f) {
                wrappedAngle += 360.0f;
            }
            return wrappedAngle;
        }

        private float validateAngle(float angle) {
            if (Float.isNaN(angle) || Float.isInfinite(angle)) return 0.0f;
            return angle;
        }
    }

    public static final class SpookyTimeRotation {
        public static final class RotationResult {
            public final float yaw;
            public final float pitch;
            public final double aimOffsetX;
            public final double aimOffsetY;
            public final double aimOffsetZ;

            public RotationResult(float yaw, float pitch, double aimOffsetX, double aimOffsetY, double aimOffsetZ) {
                this.yaw = yaw;
                this.pitch = pitch;
                this.aimOffsetX = aimOffsetX;
                this.aimOffsetY = aimOffsetY;
                this.aimOffsetZ = aimOffsetZ;
            }
        }
    }
}
