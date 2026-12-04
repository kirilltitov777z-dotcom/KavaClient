package kava.client;

import kava.client.gui.DropDownGui;
import kava.client.hud.HudRenderer;
import kava.client.module.ModuleManager;
import kava.client.module.impl.combat.AimBot;
import kava.client.module.impl.combat.AntiKnockback;
import kava.client.module.impl.combat.ArrowBlock;
import kava.client.module.impl.combat.AutoBlock;
import kava.client.module.impl.combat.AutoClicker;
import kava.client.module.impl.combat.AutoSword;
import kava.client.module.impl.combat.BowAimbot;
import kava.client.module.impl.combat.BreakAura;
import kava.client.module.impl.combat.ClickAimbot;
import kava.client.module.impl.combat.Criticals;
import kava.client.module.impl.combat.FastBow;
import kava.client.module.impl.combat.HitBox;
import kava.client.module.impl.combat.KillAura;
import kava.client.module.impl.combat.Reach;
import kava.client.module.impl.combat.TriggerBot;
import kava.client.module.impl.misc.AutoArmor;
import kava.client.module.impl.misc.AutoDisconnect;
import kava.client.module.impl.misc.AutoEat;
import kava.client.module.impl.misc.AutoRespawn;
import kava.client.module.impl.misc.AutoTool;
import kava.client.module.impl.misc.AutoTotem;
import kava.client.module.impl.misc.ChestAura;
import kava.client.module.impl.misc.ChestStealer;
import kava.client.module.impl.misc.FastBreak;
import kava.client.module.impl.misc.MiddleClickFriend;
import kava.client.module.impl.misc.Optimizer;
import kava.client.module.impl.movement.AirJump;
import kava.client.module.impl.movement.AntiVoid;
import kava.client.module.impl.movement.AutoSprint;
import kava.client.module.impl.movement.AutoWalk;
import kava.client.module.impl.movement.ClickTP;
import kava.client.module.impl.movement.ElytraFly;
import kava.client.module.impl.movement.FastLadder;
import kava.client.module.impl.movement.Fly;
import kava.client.module.impl.movement.HighJump;
import kava.client.module.impl.movement.InventoryMove;
import kava.client.module.impl.movement.Jesus;
import kava.client.module.impl.movement.NoFall;
import kava.client.module.impl.movement.NoPush;
import kava.client.module.impl.movement.NoSlowDown;
import kava.client.module.impl.movement.NoWeb;
import kava.client.module.impl.movement.Sneak;
import kava.client.module.impl.movement.Speed;
import kava.client.module.impl.movement.Spiders;
import kava.client.module.impl.movement.Step;
import kava.client.module.impl.movement.Strafe;
import kava.client.module.impl.render.BetterCrosshair;
import kava.client.module.impl.render.BlockOverlay;
import kava.client.module.impl.render.ChestESP;
import kava.client.module.impl.render.CombatInfo;
import kava.client.module.impl.render.DeathCoords;
import kava.client.module.impl.render.FreeCam;
import kava.client.module.impl.render.FullBright;
import kava.client.module.impl.render.HitBoxes;
import kava.client.module.impl.render.NameTags;
import kava.client.module.impl.render.NoHurtCam;
import kava.client.module.impl.render.NoRain;
import kava.client.module.impl.render.PlayerESP;
import kava.client.module.impl.render.Radar;
import kava.client.module.impl.render.Tracers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KavaClient implements ClientModInitializer {
    public static final String NAME = "KavaClient";
    public static final String VERSION = "1.1.0";

    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        register(new KillAura());
        register(new TriggerBot());
        register(new AimBot());
        register(new AntiKnockback());
        register(new Criticals());
        register(new Reach());
        register(new HitBox());
        register(new AutoSword());
        register(new AutoBlock());
        register(new ArrowBlock());
        register(new BowAimbot());
        register(new FastBow());
        register(new AutoClicker());
        register(new ClickAimbot());
        register(new BreakAura());

        register(new AutoSprint());
        register(new AutoWalk());
        register(new Speed());
        register(new Fly());
        register(new HighJump());
        register(new AirJump());
        register(new Jesus());
        register(new NoFall());
        register(new NoSlowDown());
        register(new NoPush());
        register(new NoWeb());
        register(new Step());
        register(new Spiders());
        register(new Sneak());
        register(new InventoryMove());
        register(new FastLadder());
        register(new AntiVoid());
        register(new ClickTP());
        register(new ElytraFly());
        register(new Strafe());

        register(new FullBright());
        register(new NameTags());
        register(new PlayerESP());
        register(new Tracers());
        register(new HitBoxes());
        register(new ChestESP());
        register(new BlockOverlay());
        register(new NoRain());
        register(new NoHurtCam());
        register(new FreeCam());
        register(new Radar());
        register(new CombatInfo());
        register(new DeathCoords());
        register(new BetterCrosshair());

        register(new Optimizer());
        register(new AutoArmor());
        register(new AutoTotem());
        register(new ChestStealer());
        register(new AutoEat());
        register(new AutoTool());
        register(new AutoRespawn());
        register(new AutoDisconnect());
        register(new ChestAura());
        register(new FastBreak());
        register(new MiddleClickFriend());

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kavaclient.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.kavaclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (guiKey.wasPressed()) {
                client.setScreen(new DropDownGui());
            }
            ModuleManager.onTick();
        });

        WorldRenderEvents.AFTER_ENTITIES.register(ModuleManager::onWorldRender);
        HudRenderCallback.EVENT.register(new HudRenderer());
    }

    private static void register(kava.client.module.Module module) {
        ModuleManager.register(module);
    }
}
