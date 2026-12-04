package kava.client.module.impl.render;

import kava.client.module.Category;
import kava.client.module.Module;

/**
 * NoHurtCam — тряска камеры при уроне отключена (см. HurtCamMixin).
 */
public class NoHurtCam extends Module {

    public NoHurtCam() {
        super("NoHurtCam", "Без тряски камеры при уроне", Category.RENDER);
    }
}
