package com.pao.laboratory06.exercise3;

public interface PlataOnlineSMS extends PlataOnline {
    default boolean trimiteSMS(String mesaj) {
        throw new UnsupportedOperationException("Entitate fara capabilitate SMS");
    }
}
