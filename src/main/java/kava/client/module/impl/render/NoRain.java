package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;

/**
 * NoRain — дождь и гром гасятся каждый тик, мир остаётся чистым.
 */
public class NoRain extends Module {

    public NoRain() {
        super("NoRain", "Убрать дождь и гром", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.world == null) {
            return;
        }
        mc.world.setRainGradient(0.0F);
        mc.world.setThunderGradient(0.0F);
    }
}
