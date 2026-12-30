package me.anarchy;

/** One option shown in the menu: a number with - / +, or an on/off switch. */
public class Setting {
    final String name;
    final double min, max, step;
    final boolean toggle;
    double value;

    private Setting(String name, double value, double min, double max, double step, boolean toggle) {
        this.name = name; this.value = value; this.min = min; this.max = max;
        this.step = step; this.toggle = toggle;
    }

    static Setting num(String name, double value, double min, double max, double step) {
        return new Setting(name, value, min, max, step, false);
    }

    static Setting bool(String name, boolean value) {
        return new Setting(name, value ? 1 : 0, 0, 1, 1, true);
    }

    boolean on() { return value > 0.5; }

    void change(int direction) {
        value = Math.max(min, Math.min(max, value + direction * step));
    }

    String text() {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.format("%.2f", value);
    }
}
