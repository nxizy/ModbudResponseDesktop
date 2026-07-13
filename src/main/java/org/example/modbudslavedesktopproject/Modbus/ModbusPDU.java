package org.example.modbudslavedesktopproject.Modbus;

import org.example.modbudslavedesktopproject.Data.SlaveData;

import java.util.ArrayList;
import java.util.List;

import static org.example.modbudslavedesktopproject.Data.SlaveData.*;


public class ModbusPDU {
    //Function 3 - Holding Registers
    public static byte[] buildReadHoldingRegistersResponse(
            int reqStartAddress,
            int reqQuantity
    ) {


        //Resgatando os valores
        List<Integer> resRawValues = new ArrayList<>();
        for(int i = reqStartAddress; i < (reqStartAddress + reqQuantity); i++){
            resRawValues.add(SlaveData.holdingRegisters[i]);
        }

        byte resByteCount = (byte) (reqQuantity * 2);
        byte[] resValues = new byte[resRawValues.size() * 2];
        int index = 0;
        //Gerando os bytes dos valores
        for(Integer value: resRawValues){
            byte resValueHighByte = (byte) ((value >> 8) & 0xFF);
            byte resValueLowByte = (byte) (value & 0xFF);

            resValues[index++] = resValueHighByte;
            resValues[index++] = resValueLowByte;
        }
        byte[] pduResponse = new byte[2 + resValues.length];
        pduResponse[0] = READ_HOLDING_REGISTERS;
        pduResponse[1] = resByteCount;
        int dataIndex = 2;
        for(byte valueByte: resValues){
            pduResponse[dataIndex++] = valueByte;
        }
        return pduResponse;
    }

    //Function 15 - Write Multiple Coils
    public static byte[] buildWriteMultipleCoilsResponse(
            int reqStartAddress,
            int reqQuantity,
            byte[] dataBytes
    ){
        //Escrevendo os valores
        boolean[] reqCoils = unpackCoils(dataBytes, reqQuantity);
        for(int i = 0; i < reqQuantity; i++) {
            SlaveData.coils[reqStartAddress + i] = reqCoils[i];
        }
        byte[] pduResponse = new byte[5];
        pduResponse[0] = WRITE_MULTIPLE_COILS;
        pduResponse[1] = ByteFunctions.getHighByte(reqStartAddress);
        pduResponse[2] = ByteFunctions.getLowByte(reqStartAddress);
        pduResponse[3] = ByteFunctions.getHighByte(reqQuantity);
        pduResponse[4] = ByteFunctions.getLowByte(reqQuantity);
        return pduResponse;
    }
    // Function 01 - Read Coils
    public static byte[] buildReadCoilsResponse(
            int reqStartAddress,
            int reqQuantity
    ){
        //Resgatando os valores
        boolean[] resRawValues = new boolean[reqQuantity];
        for (int i = 0; i < reqQuantity; i++) {
            resRawValues[i] = SlaveData.coils[reqStartAddress + i];
        }
//        System.out.println("StartAddress = " + reqStartAddress);

//        for(int i = reqStartAddress; i < reqStartAddress + reqQuantity; i++) {
//            System.out.println(
//                    "coil[" + i + "] = " + resRawValues[i - reqStartAddress]
//            );
//        }

        byte byteCount = (byte) ((reqQuantity + 7) / 8);
        byte[] coilBytes = packCoils(resRawValues);
        byte[] pduResponse = new byte[2 + coilBytes.length];
        pduResponse[0] = READ_COILS;
        pduResponse[1] = byteCount;
        System.arraycopy(coilBytes, 0, pduResponse, 2, coilBytes.length);
        return pduResponse;
    }

    private static byte[] packCoils(boolean[] coils){
        int byteCount = (coils.length + 7) / 8;
        byte[] dataBytes = new byte[byteCount];
        for (int i = 0; i < coils.length; i++) {
            int currentByte = i / 8;
            int currentBit = i % 8;
            if (coils[i]) {
                dataBytes[currentByte] |= (byte) (1 << currentBit);
            }
        }
        return dataBytes;
    }

    private static boolean[] unpackCoils(byte[] dataBytes, int quantity){
        boolean[] coils = new boolean[quantity];
        for (int i = 0; i < quantity; i++) {
            int currentByte = i / 8;
            int currentBit = i % 8;
            coils[i] = (dataBytes[currentByte] & (1 << currentBit)) != 0;
        }

        return coils;
    }


}
