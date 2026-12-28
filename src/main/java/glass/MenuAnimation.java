package glass;

/** Frame-rate-independent easing shared by menu transitions and controls. */
final class MenuAnimation {
    private MenuAnimation() { }

    static float approach(float current, float target, float speed, float deltaSeconds) {
        if (!Float.isFinite(target)) return Float.isFinite(current) ? current : 0f;
        if (!Float.isFinite(current)) return target;
        if (!Float.isFinite(speed) || speed <= 0f) return current;
        float delta = Float.isFinite(deltaSeconds)
                ? Math.max(0.001f, Math.min(0.05f, deltaSeconds))
                : 1f / 60f;
        float blend = 1f - (float) Math.exp(-speed * delta);
        return current + (target - current) * blend;
    }
}
