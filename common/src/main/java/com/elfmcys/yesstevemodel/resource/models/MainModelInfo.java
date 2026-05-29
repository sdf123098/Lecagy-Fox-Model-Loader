package com.elfmcys.yesstevemodel.resource.models;

import java.util.Objects;

public final class MainModelInfo {
    private final int bones;
    private final int cubes;
    private final int faces;

    public MainModelInfo(int bones, int cubes, int faces) {
        this.bones = bones;
        this.cubes = cubes;
        this.faces = faces;
    }

    public int bones() {
        return this.bones;
    }

    public int cubes() {
        return this.cubes;
    }

    public int faces() {
        return this.faces;
    }

    public int getBones() {
        return this.bones;
    }

    public int getCubes() {
        return this.cubes;
    }

    public int getFaces() {
        return this.faces;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MainModelInfo)) return false;
        MainModelInfo that = (MainModelInfo) o;
        return this.bones == that.bones && this.cubes == that.cubes && this.faces == that.faces;
    }

    @Override
    public int hashCode() {
        return Objects.hash(bones, cubes, faces);
    }

    @Override
    public String toString() {
        return "MainModelInfo[bones=" + bones + ", cubes=" + cubes + ", faces=" + faces + "]";
    }
}
