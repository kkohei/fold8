package app.ducktail73.gfx;

import java.util.Random;

/**
 * Everything that moves on the live wallpaper comes from this small model of a car being driven:
 * while music plays it pulls away, runs up through five gears, cruises, brakes and repeats; when
 * the music stops it rolls to a halt and idles. At ignition (screen on) the gauges do their
 * full-scale test sweep. Needles follow their targets through damped springs, so they move with
 * mechanical inertia. No audio is analysed: the app never records sound.
 */
public final class Motion {
    public static final int TACH = 0, SPEED = 1, OILTEMP = 2, OILPRESS = 3, FUEL = 4, OILLEVEL = 5,
            SW_SEC = 6, SW_MIN = 7;
    private static final int N = 8;

    private static final float[] RATIO = {3.18f, 1.83f, 1.26f, 0.97f, 0.76f};
    private static final float K = 34.5f;     // rpm per (km/h x gear ratio)
    private static final float IDLE = 900f;
    private static final float SWEEP = 1.7f;  // seconds of the ignition test sweep

    private static final int ACCEL = 0, SHIFT = 1, CRUISE = 2, BRAKE = 3, COAST = 4;

    /** Rest value (engine off) and full-scale value of each gauge. */
    private static final float[] MIN = {0f, 0f, 25f, 0f, 0f, 0f, 0f, 0f};
    private static final float[] MAX = {8f, 260f, 150f, 10f, 1f, 1f, 0f, 0f};
    private static final float[] OMEGA = {15f, 7f, 3f, 6f, 3f, 3f, 40f, 40f};
    private static final float[] ZETA = {0.5f, 0.85f, 1f, 0.9f, 1f, 1f, 1f, 1f};

    private final Spring[] needle = new Spring[N];
    private final float[] target = new float[N];
    private final Random rnd;

    private boolean engineOn;
    private boolean driving;
    private float sweepT = -1f;
    private int gear = 1;
    private int phase = ACCEL;
    private float phaseT, phaseLen;
    private float speed, rpm;
    private float cruiseTarget = 170f, shiftRpm = 6400f, brakeTarget = 70f;
    private float oilTemp = 84f;
    private float fuel = 0.78f;
    private float swTarget;
    private float wheelAngle;
    private float reflPhase;

    public Motion(long seed) {
        rnd = new Random(seed);
        for (int i = 0; i < N; i++) {
            needle[i] = new Spring(OMEGA[i], ZETA[i]);
            needle[i].x = MIN[i];
        }
        newTargets();
    }

    /** Role name from layout.properties to index, or -1 for parts this model does not drive. */
    public static int role(String name) {
        if ("tach".equals(name)) return TACH;
        if ("speed".equals(name)) return SPEED;
        if ("oiltemp".equals(name)) return OILTEMP;
        if ("oilpress".equals(name)) return OILPRESS;
        if ("fuel".equals(name)) return FUEL;
        if ("oillevel".equals(name)) return OILLEVEL;
        if ("stopwatch".equals(name)) return SW_SEC;
        if ("stopwatch_min".equals(name)) return SW_MIN;
        return -1;
    }

    // ---------------------------------------------------------------------------------------------
    // Inputs
    // ---------------------------------------------------------------------------------------------

    /** Screen came on: needles start from rest and do the test sweep, then the engine idles. */
    public void ignition() {
        engineOn = true;
        sweepT = 0f;
        speed = 0f;
        rpm = 0f;
        gear = 1;
        phase = driving ? ACCEL : COAST;
        for (int i = 0; i < N; i++) {
            if (i == SW_SEC || i == SW_MIN) continue;
            needle[i].x = MIN[i];
            needle[i].v = 0f;
        }
    }

    /** Engine running without the sweep (e.g. wallpaper shown again after an app). */
    public void engineOnQuiet() {
        if (engineOn) return;
        engineOn = true;
        rpm = IDLE;
        snapToTargets();
    }

    /** Screen off: everything electric drops to rest at once (nobody is watching). */
    public void engineOff() {
        engineOn = false;
        driving = false;
        sweepT = -1f;
        speed = 0f;
        rpm = 0f;
        gear = 1;
        phase = COAST;
        snapToTargets();
    }

    public boolean isEngineOn() {
        return engineOn;
    }

    public void setDriving(boolean on) {
        if (on == driving) return;
        driving = on;
        if (on) {
            if (phase == COAST) {
                phase = ACCEL;
                newTargets();
            }
        } else if (phase != SHIFT) {
            phase = COAST;
        }
    }

    public boolean isDriving() {
        return driving;
    }

    /** Track position for the stopwatch hands; negative when unknown. */
    public void setTrackPosition(long ms) {
        float s = ms < 0 ? 0f : ms / 1000f;
        if (s + 2f < swTarget) {
            // Reset or rewind: fly back the short way, like a real stopwatch.
            needle[SW_SEC].x = mod(needle[SW_SEC].x, 60f);
            needle[SW_MIN].x = mod(needle[SW_MIN].x, 30f);
            needle[SW_SEC].v = 0f;
            needle[SW_MIN].v = 0f;
        }
        swTarget = s;
        // Far ahead (first sighting of a long track): jump by whole turns instead of spinning.
        float d = s - needle[SW_SEC].x;
        if (d > 45f) needle[SW_SEC].x += 60f * (float) Math.floor(d / 60f);
        float dm = s / 60f - needle[SW_MIN].x;
        if (dm > 25f) needle[SW_MIN].x += 30f * (float) Math.floor(dm / 30f);
    }

    // ---------------------------------------------------------------------------------------------
    // Simulation
    // ---------------------------------------------------------------------------------------------

    public void step(float dt) {
        if (dt <= 0f) return;
        if (dt > 0.1f) dt = 0.1f;
        if (engineOn) {
            drive(dt);
        }
        if (sweepT >= 0f) {
            sweepT += dt;
            if (sweepT > SWEEP + 0.6f) sweepT = -1f;
        }
        computeTargets();
        boolean sweeping = sweepT >= 0f && sweepT < SWEEP;
        for (int i = 0; i < N; i++) {
            Spring s = needle[i];
            if (sweeping && i != SW_SEC && i != SW_MIN && i != OILTEMP) {
                s.omega = 6.5f;
                s.zeta = 0.92f;
            } else {
                s.omega = OMEGA[i];
                s.zeta = ZETA[i];
            }
            s.step(target[i], dt);
        }
        // Wheel and body reflections follow road speed, stylised (a real wheel would strobe).
        float sn = Math.min(1f, speed / 220f);
        wheelAngle -= 360f * 0.6f * (float) Math.sqrt(sn) * dt;
        if (wheelAngle < -36000f) wheelAngle += 36000f;
        reflPhase += dt * 0.5f * (float) Math.pow(sn, 0.7);
        if (reflPhase > 1000f) reflPhase -= 1000f;
    }

    private void drive(float dt) {
        if (sweepT >= 0f && sweepT < SWEEP) {
            // Hold still during the gauge test, then pull away.
            rpm = approach(rpm, IDLE, dt, 5f);
            return;
        }
        switch (phase) {
            case ACCEL: {
                if (!driving) {
                    phase = COAST;
                    break;
                }
                float r = RATIO[gear - 1];
                speed += (8.6f * r * 0.92f - drag(speed)) * dt;
                float rt = speed * r * K;
                if (gear == 1 && speed < 22f) rt = Math.max(rt, 2600f); // clutch slip at launch
                rpm = approach(rpm, Math.max(IDLE, rt), dt, 9f);
                if (rpm >= shiftRpm && gear < 5) {
                    shift();
                } else if (speed >= cruiseTarget) {
                    if (gear < 5 && rpm > 4000f) shift();
                    else startCruise();
                }
                break;
            }
            case SHIFT: {
                phaseT += dt;
                speed = Math.max(0f, speed - drag(speed) * 0.6f * dt);
                rpm = approach(rpm, Math.max(IDLE, speed * RATIO[gear - 1] * K), dt, 14f);
                if (phaseT > 0.32f) {
                    if (!driving) phase = COAST;
                    else if (speed >= cruiseTarget - 2f) startCruise();
                    else phase = ACCEL;
                }
                break;
            }
            case CRUISE: {
                if (!driving) {
                    phase = COAST;
                    break;
                }
                phaseT += dt;
                float tgt = cruiseTarget + 5f * (float) Math.sin(phaseT * 0.45f) + 2.5f * (float) Math.sin(phaseT * 1.3f + 1f);
                speed += clamp((tgt - speed) * 0.8f, -6f, 4f) * dt;
                rpm = approach(rpm, Math.max(IDLE, speed * RATIO[gear - 1] * K), dt, 6f);
                if (gear < 5 && rpm > 4300f) shift();
                else if (phaseT > phaseLen) {
                    phase = BRAKE;
                    brakeTarget = 55f + rnd.nextFloat() * 40f;
                }
                break;
            }
            case BRAKE: {
                if (!driving) {
                    phase = COAST;
                    break;
                }
                speed = Math.max(0f, speed - 22f * dt);
                if (gear > 2 && speed * RATIO[gear - 1] * K < 2600f) {
                    gear--;
                    rpm += 500f; // throttle blip on the downshift
                }
                rpm = approach(rpm, Math.max(IDLE, speed * RATIO[gear - 1] * K), dt, 10f);
                if (speed <= brakeTarget) {
                    phase = ACCEL;
                    newTargets();
                }
                break;
            }
            default: { // COAST: music stopped, roll to a halt and idle
                if (driving) {
                    phase = ACCEL;
                    newTargets();
                    break;
                }
                speed = Math.max(0f, speed - 16f * dt);
                if (gear > 1 && speed * RATIO[gear - 1] * K < 2000f) gear--;
                float rt = speed < 18f ? IDLE : Math.max(IDLE, speed * RATIO[gear - 1] * K);
                rpm = approach(rpm, rt, dt, 5f);
                if (speed <= 0f) gear = 1;
                break;
            }
        }
        float load = clamp((rpm - IDLE) / 5400f, 0f, 1f);
        oilTemp += ((80f + 18f * load) - oilTemp) * (1f - (float) Math.exp(-dt / 25f));
        if (speed > 0f) fuel = Math.max(0.12f, fuel - speed * dt * 2.5e-7f);
    }

    private void shift() {
        phase = SHIFT;
        phaseT = 0f;
        gear++;
    }

    private void startCruise() {
        phase = CRUISE;
        phaseT = 0f;
        phaseLen = 12f + rnd.nextFloat() * 16f;
    }

    private void newTargets() {
        cruiseTarget = 140f + rnd.nextFloat() * 70f;
        shiftRpm = 6100f + rnd.nextFloat() * 900f;
    }

    private static float drag(float v) {
        float x = v / 240f;
        return 0.6f + 6.5f * x * x;
    }

    private void computeTargets() {
        boolean full = sweepT >= 0f && sweepT < SWEEP * 0.42f;
        for (int i = 0; i < N; i++) {
            if (i == SW_SEC) {
                target[i] = swTarget;
            } else if (i == SW_MIN) {
                target[i] = swTarget / 60f;
            } else if (!engineOn) {
                target[i] = MIN[i];
            } else if (full && i != OILTEMP) {
                target[i] = MAX[i];
            } else {
                target[i] = running(i);
            }
        }
    }

    private float running(int i) {
        switch (i) {
            case TACH: return rpm / 1000f;
            case SPEED: return speed;
            case OILTEMP: return oilTemp;
            case OILPRESS: return Math.min(10f, 0.8f + rpm * 0.0013f);
            case FUEL: return fuel;
            case OILLEVEL: return 0.82f;
            default: return 0f;
        }
    }

    private void snapToTargets() {
        computeTargets();
        for (int i = 0; i < N; i++) {
            needle[i].x = target[i];
            needle[i].v = 0f;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Outputs
    // ---------------------------------------------------------------------------------------------

    /** Current needle value for a role index (see {@link #role}). */
    public float value(int role) {
        return needle[role].x;
    }

    public float wheelAngle() {
        return wheelAngle;
    }

    /** Grows with distance travelled; the scene maps it to moving reflections. */
    public float reflectionPhase() {
        return reflPhase;
    }

    /** 0 at standstill, 1 from ~40 km/h. */
    public float reflectionAlpha() {
        float x = clamp(speed / 40f, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    public float speedKmh() {
        return speed;
    }

    public boolean isAnimating() {
        if (sweepT >= 0f || driving || speed > 0.01f) return true;
        if (engineOn && Math.abs(rpm - IDLE) > 1f) return true;
        for (int i = 0; i < N; i++) {
            if (!needle[i].settled(target[i], (MAX[i] - MIN[i] + 1f) * 0.0005f)) return true;
        }
        return false;
    }

    private static float approach(float x, float target, float dt, float rate) {
        return x + (target - x) * (1f - (float) Math.exp(-rate * dt));
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    static float mod(float v, float m) {
        float r = v % m;
        return r < 0f ? r + m : r;
    }

    static final class Spring {
        float x, v, omega, zeta;

        Spring(float omega, float zeta) {
            this.omega = omega;
            this.zeta = zeta;
        }

        void step(float target, float dt) {
            int n = Math.max(1, (int) Math.ceil(dt * 240f));
            float h = dt / n;
            for (int i = 0; i < n; i++) {
                float a = omega * omega * (target - x) - 2f * zeta * omega * v;
                v += a * h;
                x += v * h;
            }
        }

        boolean settled(float target, float eps) {
            return Math.abs(target - x) < eps && Math.abs(v) < eps * 6f;
        }
    }
}
