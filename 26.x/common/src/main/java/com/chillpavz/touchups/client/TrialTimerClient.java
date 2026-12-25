package com.chillpavz.touchups.client;

import com.chillpavz.touchups.config.Tweak;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client half of the trial spawner timer: the remaining cooldown, as m:ss, floats above a trial
 * spawner while the server keeps reporting it (once a second, within 32 blocks).
 */
public final class TrialTimerClient {
    private static final int COLOR = 0xFFFFC56A;
    /** Forget a spawner the server has not mentioned for this long (out of range, cooldown over). */
    private static final long STALE_MS = 2500;
    private static final Map<BlockPos, long[]> TIMERS = new ConcurrentHashMap<>();

    private TrialTimerClient() {
    }

    /** May run on the network thread. */
    public static void receive(BlockPos pos, int ticksLeft) {
        TIMERS.put(pos.immutable(), new long[]{System.currentTimeMillis() + ticksLeft * 50L, System.currentTimeMillis()});
    }

    /** Client tick: emits one text gizmo per live timer. */
    public static void tick(Minecraft mc) {
        if (TIMERS.isEmpty()) {
            return;
        }
        if (mc.level == null || !Tweak.TRIAL_SPAWNER_TIMER.on()) {
            TIMERS.clear();
            return;
        }
        try {
            long now = System.currentTimeMillis();
            for (Iterator<Map.Entry<BlockPos, long[]>> it = TIMERS.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<BlockPos, long[]> e = it.next();
                long left = e.getValue()[0] - now;
                if (left <= 0 || now - e.getValue()[1] > STALE_MS) {
                    it.remove();
                    continue;
                }
                long s = (left + 999) / 1000;
                String text = (s / 60) + ":" + String.format("%02d", s % 60);
                Gizmos.billboardText(text, Vec3.atLowerCornerWithOffset(e.getKey(), 0.5, 1.35, 0.5),
                        TextGizmo.Style.forColorAndCentered(COLOR));
            }
        } catch (Throwable t) {
            Tweak.TRIAL_SPAWNER_TIMER.fail(t);
        }
    }
}
