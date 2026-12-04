package kava.client.module.impl.combat;

import kava.client.module.Category;
import kava.client.module.Module;
import kava.client.module.setting.SliderSetting;

/**
 * Reach — увеличивает боевую дистанцию (клиентскую). Вызывается из KillAura/TriggerBot.
 * Для обычных кликов поднимает атрибуты взаимодействия игрока.
 */
public class Reach extends Module {

    private final SliderSetting bonus = new SliderSetting("Бонус", 1.0F, 0.1F, 3.0F, 0.1F);

    private double savedEntity = -1.0D;
    private double savedBlock = -1.0D;

    public Reach() {
        super("Reach", "Увеличенная дистанция атаки", Category.COMBAT);
        addSettings(bonus);
    }

    public double getBonus() {
        return bonus.getValue();
    }

    @Override
    protected void onEnable() {
        if (mc.player == null) {
            return;
        }
        var entityAttr = mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.ENTITY_INTERACTION_RANGE);
        var blockAttr = mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.BLOCK_INTERACTION_RANGE);
        if (entityAttr != null && savedEntity < 0.0D) {
            savedEntity = entityAttr.getBaseValue();
            entityAttr.setBaseValue(savedEntity + bonus.getValue());
        }
        if (blockAttr != null && savedBlock < 0.0D) {
            savedBlock = blockAttr.getBaseValue();
            blockAttr.setBaseValue(savedBlock + bonus.getValue());
        }
    }

    @Override
    protected void onDisable() {
        if (mc.player == null) {
            return;
        }
        var entityAttr = mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.ENTITY_INTERACTION_RANGE);
        var blockAttr = mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.BLOCK_INTERACTION_RANGE);
        if (entityAttr != null && savedEntity >= 0.0D) {
            entityAttr.setBaseValue(savedEntity);
        }
        if (blockAttr != null && savedBlock >= 0.0D) {
            blockAttr.setBaseValue(savedBlock);
        }
        savedEntity = -1.0D;
        savedBlock = -1.0D;
    }
}
