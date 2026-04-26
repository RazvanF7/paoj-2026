package com.pao.proiect.magazin.model;

import java.util.Objects;

public final class CodProdus {
    private final String prefix;
    private final int numar;

    public CodProdus(String prefix, int numar) {
        this.prefix = prefix;
        this.numar = numar;
    }

    public String getPrefix() {
        return prefix;
    }

    public int getNumar() {
        return numar;
    }

    public String getCodComplet() {
        return prefix + "-" + String.format("%03d", numar);
    }

    @Override
    public String toString() {
        return getCodComplet();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CodProdus codProdus = (CodProdus) o;
        return numar == codProdus.numar && Objects.equals(prefix, codProdus.prefix);
    }

    @Override
    public int hashCode() {
        return Objects.hash(prefix, numar);
    }
}
