package com.example.touchbro;

public class Alarm {
    public int id;
    public String label;
    public String time;
    public int enabled; // 1 = enabled, 0 = disabled

    public Alarm(int id, String label, String time, int enabled) {
        this.id = id;
        this.label = label;
        this.time = time;
        this.enabled = enabled;
    }
}
