package org.example.modbudslavedesktopproject.Modbus;

import org.example.modbudslavedesktopproject.Data.SlaveData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ModbusRTUFrame {
    private static final byte READ_HOLDING_REGISTERS = 0x03;
    private static final byte READ_COILS = 0X01;
    private static final byte WRITE_MULTIPLE_COILS = 0x0F;

    public static byte[] createResponse(byte[] req) {
        return switch (req[1]) {
            case READ_COILS -> buildReadCoilsResponse(req);
            case READ_HOLDING_REGISTERS -> buildReadHoldingRegistersResponse(req);
            case WRITE_MULTIPLE_COILS -> buildWriteMultipleCoilsResponse(req);
            default -> null;
        };
    }


    public static byte[] buildReadHoldingRegistersResponse(
            byte[] req
    ) {
        byte[] exceptionFrame = resolveExceptions(req);
        if(exceptionFrame != null) {
            return exceptionFrame;
        }
        int reqStartAddress = ByteFunctions.uniteByte(req[2], req[3]);
        int reqQuantity = ByteFunctions.uniteByte(req[4], req[5]);
        byte[] pdu = ModbusPDU.buildReadHoldingRegistersResponse(reqStartAddress, reqQuantity);
        byte[] rawData = new byte[1 + pdu.length];
        rawData[0] = SlaveData.slaveId;
        System.arraycopy(pdu, 0, rawData, 1, pdu.length);
        int crc = ByteFunctions.calculateCRC(rawData);
        byte lowByteCRC = ByteFunctions.getLowByte(crc);
        byte highByteCRC = ByteFunctions.getHighByte(crc);
        byte[] frame = new byte[rawData.length + 2];
        System.arraycopy(rawData, 0, frame,0, rawData.length);
        frame[rawData.length] = lowByteCRC;
        frame[rawData.length + 1] = highByteCRC;
        return frame;
    }

    public static byte[] buildWriteMultipleCoilsResponse(
            byte[] req
    ){
        byte[] exceptionFrame = resolveExceptions(req);
        if(exceptionFrame != null) {
            return exceptionFrame;
        }
        int reqStartAddress = ByteFunctions.uniteByte(req[2], req[3]);
        int reqQuantity = ByteFunctions.uniteByte(req[4], req[5]);

        int byteCount = req[6] & 0xFF;
        byte[] dataBytes = Arrays.copyOfRange(req, 7, 7 + byteCount);
        byte[] pdu = ModbusPDU.buildWriteMultipleCoilsResponse(reqStartAddress, reqQuantity, dataBytes);
        byte[] rawData = new byte[1 + pdu.length];
        rawData[0] = SlaveData.slaveId;
        System.arraycopy(pdu, 0, rawData, 1, pdu.length);
        int crc = ByteFunctions.calculateCRC(rawData);
        byte lowByteCRC = ByteFunctions.getLowByte(crc);
        byte highByteCRC = ByteFunctions.getHighByte(crc);
        byte[] frame = new byte[rawData.length + 2];
        System.arraycopy(rawData, 0, frame, 0, rawData.length);
        frame[frame.length - 2] = lowByteCRC;
        frame[frame.length - 1] = highByteCRC;
//        ModbusResponse.printFrame(req, req.length);
//        ModbusResponse.printFrame(frame, frame.length);
        return frame;
    }



    // Function 01 - Read Coils
    public static byte[] buildReadCoilsResponse(
            byte[] req
    ){
        byte[] exceptionFrame = resolveExceptions(req);
        if(exceptionFrame != null) {
            return exceptionFrame;
        }
        int reqStartAddress = ByteFunctions.uniteByte(req[2], req[3]);
        int reqQuantity = ByteFunctions.uniteByte(req[4], req[5]);

        byte[] pdu = ModbusPDU.buildReadCoilsResponse(reqStartAddress, reqQuantity);
        byte[] rawData = new byte[1 + pdu.length];
        rawData[0] = SlaveData.slaveId;
        System.arraycopy(pdu, 0, rawData, 1, pdu.length);
        int crc = ByteFunctions.calculateCRC(rawData);
        byte lowByteCRC = ByteFunctions.getLowByte(crc);
        byte highByteCRC = ByteFunctions.getHighByte(crc);
        byte[] frame = new byte[rawData.length + 2];
        System.arraycopy(rawData, 0, frame,0, rawData.length);
        frame[rawData.length] = lowByteCRC;
        frame[rawData.length + 1] = highByteCRC;
        return frame;
    }

    private static byte[] resolveExceptions(
            byte[] req
    ){
        byte[] exceptionFrame = checkExceptions(req);
        if(exceptionFrame != null) {
            byte[] rawData = {
                    SlaveData.slaveId,
                    exceptionFrame[0],
                    exceptionFrame[1]
            };
            int crc = ByteFunctions.calculateCRC(rawData);
            byte[] exFrame = new byte[5];
            System.arraycopy(rawData, 0, exFrame, 0,3);
            exFrame[3] = ByteFunctions.getLowByte(crc);
            exFrame[4] = ByteFunctions.getHighByte(crc);
            return exFrame;
        }
        return null;
    }

    private static byte[] checkExceptions(byte[] req){
        byte functionCode = req[1];
        int reqStartAddress = ByteFunctions.uniteByte(req[2], req[3]);
        int reqQuantity = ByteFunctions.uniteByte(req[4], req[5]);
        //Lançando exceções
        byte exceptionCode = 0x00;
        boolean exception = false;
        int fc = functionCode & 0xFF;
        //Function 1 - Read Coils E Function 15 - Write Multiple Coils
        if(
                (
                        fc== READ_COILS
                        || (fc == WRITE_MULTIPLE_COILS)
                ) && reqStartAddress > SlaveData.coils.length - 1
                ||
                (
                        fc == READ_COILS
                        || fc == WRITE_MULTIPLE_COILS
                ) && (reqStartAddress + reqQuantity) > SlaveData.coils.length
                ||
                (
                        fc == READ_HOLDING_REGISTERS && reqStartAddress > SlaveData.holdingRegisters.length - 1
                )
        ){
            exception = true;
            exceptionCode = 0x02;
        }
        if(reqQuantity < 1 || reqQuantity > 1000) {
            exception = true;
            exceptionCode = 0x03;
        }

        //Caso haja exception
        if(exception) {
            return new byte[]{
                    (byte) (functionCode | 0x80),
                    exceptionCode
            };
        }
        return null;
    }
}
