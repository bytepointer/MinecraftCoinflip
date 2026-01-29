package com.byterpointer.minecraft.coinflip.utils;

public class DataMethods {

    public boolean isNaN(String number) {
        try {
            Integer.parseInt(number);
            return false;
        } catch(NumberFormatException e) {
            return true;
        }
    }
}
