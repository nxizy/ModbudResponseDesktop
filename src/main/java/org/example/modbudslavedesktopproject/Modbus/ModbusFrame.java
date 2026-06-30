package org.example.modbudslavedesktopproject.Modbus;

import org.example.modbudslavedesktopproject.Data.SlaveData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ModbusFrame {
    private static final byte READ_HOLDING_REGISTERS = 0x03;
    private static final byte READ_COILS = 0X01;
    private static final byte WRITE_MULTIPLE_COILS = 0x0F;

    public static byte[] buildReadHoldingRegistersResponse(
            byte[] req
    ) {
        int reqSlaveId = req[0] & 0xFF;
        if(reqSlaveId != SlaveData.slaveId){
            return null;
        }
        int reqStartAddress = CRC16.uniteByte(req[2], req[3]);
        int reqQuantity = CRC16.uniteByte(req[4], req[5]);

        if(!CRC16.validateCRC(req, req.length)){
            return null;
        }

        //Lançando exceções
        byte exceptionCode = 0x00;
        boolean exception = false;
        if(reqStartAddress > SlaveData.holdingRegisters.length - 1){
            exception = true;
            exceptionCode = 0x02;
        }
        if((reqStartAddress + reqQuantity) > SlaveData.holdingRegisters.length){
            exception = true;
            exceptionCode = 0x02;
        }

        //Caso haja exception
        if(exception) {
            byte[] rawData = {
                    SlaveData.slaveId,
                    (byte) (READ_HOLDING_REGISTERS | 0x80),
                    exceptionCode
            };
            int crc = CRC16.calculate(rawData);
            byte[] frame = new byte[5];
            System.arraycopy(rawData, 0, frame, 0,3);
            frame[3] = CRC16.getLowByte(crc);
            frame[4] = CRC16.getHighByte(crc);

            return frame;
        }

        //Resgatando os valores
        List<Integer> resRawValues = new ArrayList<>();
        for(int i = reqStartAddress; i < (reqStartAddress + reqQuantity); i++){
            resRawValues.add(SlaveData.holdingRegisters[i - 1]);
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
        byte[] rawData = new byte[3 + resValues.length];
        rawData[0] = (byte) SlaveData.slaveId;
        rawData[1] = READ_HOLDING_REGISTERS;
        rawData[2] = resByteCount;
        int dataIndex = 3;
        for(byte valueByte: resValues){
            rawData[dataIndex++] = valueByte;
        }
        int crc = CRC16.calculate(rawData);
        byte lowByteCRC = CRC16.getLowByte(crc);
        byte highByteCRC = CRC16.getHighByte(crc);
        byte[] frame = new byte[rawData.length + 2];
        System.arraycopy(rawData, 0, frame,0, rawData.length);
        frame[rawData.length] = lowByteCRC;
        frame[rawData.length + 1] = highByteCRC;
        return frame;
    }

//    public static byte[] buildWriteMultipleCoilsResponse(
//            byte[] req
//    ){
//        if (quantity != coils.length) {
//            quantity = coils.length;
//        }
//        int byteCount = (coils.length + 7) / 8;
//        byte[] dataBytes = packCoils(coils);
//        byte[] rawData = new byte[7 + dataBytes.length];
//        rawData[0] = (byte) slaveId;
//        rawData[1] = WRITE_MULTIPLE_COILS;
//        rawData[2] = CRC16.getHighByte(startAddress);
//        rawData[3] = CRC16.getLowByte(startAddress);
//        rawData[4] = CRC16.getHighByte(quantity);
//        rawData[5] = CRC16.getLowByte(quantity);
//        rawData[6] = (byte) byteCount;
//        System.arraycopy(dataBytes, 0, rawData, 7, dataBytes.length);
//        int crc = CRC16.calculate(rawData);
//        byte lowByteCRC = CRC16.getLowByte(crc);
//        byte highByteCRC = CRC16.getHighByte(crc);
//        byte[] frame = new byte[rawData.length + 2];
//        System.arraycopy(rawData, 0, frame, 0, rawData.length);
//        frame[frame.length - 2] = lowByteCRC;
//        frame[frame.length - 1] = highByteCRC;
//        return frame;
//    }



    // Function 01 - Read Coils
    public static byte[] buildReadCoilsResponse(
            byte[] req
    ){
        int reqSlaveId = req[0] & 0xFF;
        if(reqSlaveId != SlaveData.slaveId){
            return null;
        }
        int reqStartAddress = CRC16.uniteByte(req[2], req[3]);
        int reqQuantity = CRC16.uniteByte(req[4], req[5]);

        if(!CRC16.validateCRC(req, req.length)){
            return null;
        }

        //Lançando exceções
        byte exceptionCode = 0x00;
        boolean exception = false;
        if(reqStartAddress > SlaveData.coils.length - 1){
            exception = true;
            exceptionCode = 0x02;
        }
        if((reqStartAddress + reqQuantity) > SlaveData.coils.length){
            exception = true;
            exceptionCode = 0x02;
        }
        if(reqQuantity < 1 || reqQuantity > 1000) {
            exception = true;
            exceptionCode = 0x03;
        }

        //Caso haja exception
        if(exception) {
            byte[] rawData = {
                    SlaveData.slaveId,
                    (byte) (READ_COILS | 0x80),
                    exceptionCode
            };
            int crc = CRC16.calculate(rawData);
            byte[] frame = new byte[5];
            System.arraycopy(rawData, 0, frame, 0,3);
            frame[3] = CRC16.getLowByte(crc);
            frame[4] = CRC16.getHighByte(crc);

            return frame;
        }

        //Resgatando os valores
        boolean[] resRawValues = new boolean[reqQuantity];
        for (int i = 0; i < reqQuantity; i++) {
            resRawValues[i] = SlaveData.coils[reqStartAddress + i];
        }
        System.out.println("StartAddress = " + reqStartAddress);

        for(int i = reqStartAddress; i < reqStartAddress + reqQuantity; i++) {
            System.out.println(
                    "coil[" + i + "] = " + resRawValues[i - reqStartAddress]
            );
        }
        byte[] coilBytes = packCoils(resRawValues);
        byte[] rawData = new byte[3 + coilBytes.length];
        rawData[0] = (byte) SlaveData.slaveId;
        rawData[1] = READ_COILS;
        rawData[2] = (byte) ((reqQuantity + 7) / 8);
        System.arraycopy(coilBytes, 0, rawData, 3, coilBytes.length);
        int crc = CRC16.calculate(rawData);
        byte lowByteCRC = CRC16.getLowByte(crc);
        byte highByteCRC = CRC16.getHighByte(crc);
        byte[] frame = new byte[rawData.length + 2];
        System.arraycopy(rawData, 0, frame,0, rawData.length);
        frame[rawData.length] = highByteCRC;
        frame[rawData.length + 1] = lowByteCRC;
        System.out.println("Requisicao FC01:");
        System.out.println(ModbusResponse.printFrame(req, req.length));
        System.out.println("Resposta FC01:");
        System.out.println(ModbusResponse.printFrame(frame, frame.length));
        System.out.println("Tamanho: " + frame.length);
        return frame;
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
}
