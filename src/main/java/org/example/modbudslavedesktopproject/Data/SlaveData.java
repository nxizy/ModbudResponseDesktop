package org.example.modbudslavedesktopproject.Data;

import lombok.Builder;
import lombok.Data;

import java.util.Random;

public class SlaveData {
    public static final int slaveId = 1;
    public static final boolean[] coils = new boolean[1000];
    public static final int[] holdingRegisters = new int[1000];

    //Alimentando os endereços
    static {
        Random random = new Random();
        for (int i = 0; i < coils.length; i++) {
            coils[i] = random.nextBoolean();
        }
        for (int i = 0; i < holdingRegisters.length; i++) {
            holdingRegisters[i] = random.nextInt(65536); // 0 a 65535
        }
    }
}
