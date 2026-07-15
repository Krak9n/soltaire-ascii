package org.batista.backbone;

import java.io.Serializable;

public class Carta implements Serializable {
    private String name;
    private int value;

    public Carta() {}
    public Carta(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

    public String getNameAndValue() {
        return this.name + " " + this.value;
    }
}
