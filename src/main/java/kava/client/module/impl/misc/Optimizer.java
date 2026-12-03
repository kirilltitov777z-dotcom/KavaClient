package kava.client.module.impl.misc;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.BooleanSetting;
import kava.client.module.setting.SliderSetting;

/**
 * Optimizer — FPS-лимит, дистанция рендера/сущностей, авто-подстройка под целевой FPS.
 */
public class Optimizer extends Module {

    private final SliderSetting fpsLimit = new SliderSetting("FPS лимит", 120.0F, 30.0F, 260.0F, 10.0F);
    private final SliderSetting renderDistance = new SliderSetting("Дистанция рендера", 8.0F, 2.0F, 24.0F, 1.0F);
    private final SliderSetting entityDistance = new SliderSetting("Дистанция сущностей", 2.0F, 0.5F, 4.0F, 0.5F);
    private final BooleanSetting autoMode = new BooleanSetting("Авто-оптимизация", false);
    private final SliderSetting targetFps = new SliderSetting("Целевой FPS", 60.0F, 30.0F, 160.0F, 10.0F);

    private Integer savedFps;
    private Integer savedRender;
    private Double savedEntity;
    private int cooldown;

    public Optimizer() {
        super("Optimizer", "Оптимизация производительности", Category.RENDER);
        addSettings(fpsLimit, renderDistance, entityDistance, autoMode, targetFps);
    }

    @Override
    protected void onEnable() {
        if (mc.options == null) {
            return;
        }
        savedFps = mc.options.getFramerateLimit().getValue();
        savedRender = mc.options.getRenderDistance().getValue();
        savedEntity = mc.options.getEntityDistanceScaling().getValue();
        cooldown = 40;
        apply();
    }

    @Override
    protected void onDisable() {
        if (mc.options == null) {
            return;
        }
        if (savedFps != null) {
            mc.options.getFramerateLimit().setValue(savedFps);
        }
        if (savedRender != null) {
            mc.options.getRenderDistance().setValue(savedRender);
        }
        if (savedEntity != null) {
            mc.options.getEntityDistanceScaling().setValue(savedEntity);
        }
        savedFps = null;
        savedRender = null;
        savedEntity = null;
    }

    @Override
    public void onTick() {
        if (mc.options == null) {
            return;
        }

        apply();

        if (!autoMode.getValue()) {
            return;
        }

        if (--cooldown > 0) {
            return;
        }
        cooldown = 40;

        int fps = mc.getCurrentFps();
        int current = mc.options.getRenderDistance().getValue();
        int wanted = renderDistance.getValue().intValue();
        int target = targetFps.getValue().intValue();

        if (fps < target - 10 && current > 2) {
            mc.options.getRenderDistance().setValue(current - 1);
        } else if (fps > target + 25 && current < wanted) {
            mc.options.getRenderDistance().setValue(current + 1);
        }
    }

    private void apply() {
        mc.options.getFramerateLimit().setValue(fpsLimit.getValue().intValue());
        mc.options.getEntityDistanceScaling().setValue(entityDistance.getValue().doubleValue());
    }
}
