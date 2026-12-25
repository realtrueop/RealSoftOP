package com.realsoft.op;

public abstract class Module {
    public final String name;
    public boolean enabled;
    public Module(String name) { this.name = name; }
    public void toggle() { enabled = !enabled; }
    public abstract void onTick();
}
