package org.example.modbudslavedesktopproject.Modbus;


import lombok.Builder;
import org.example.modbudslavedesktopproject.Data.SlaveData;

import java.util.Arrays;

import static org.example.modbudslavedesktopproject.Data.SlaveData.*;

@Builder
public class ModbusTCPFrame {
    public static byte[] createHeader(
            int transactionId,
            byte unitId,
            int pduLength
    ){
        byte[] header = new byte[7];
        header[0] = ByteFunctions.getHighByte(transactionId);
        header[1] = ByteFunctions.getLowByte(transactionId);
        header[2] = ByteFunctions.getHighByte(0);
        header[3] = ByteFunctions.getLowByte(0);
        int length = pduLength + 1;
        header[4] = ByteFunctions.getHighByte(length);
        header[5] = ByteFunctions.getLowByte(length);
        header[6] = unitId;
        return header;
    }

    public static byte[] createResponse(byte[] req){
        int transactionId = ByteFunctions.uniteByte(req[0], req[1]);
        byte unitId = req[6];
        byte functionCode = req[7];
        int reqStartAddress = ByteFunctions.uniteByte(req[8], req[9]);
        int reqQuantity = ByteFunctions.uniteByte(req[10], req[11]);
        int reqSlaveId = req[6] & 0xFF;
        if(reqSlaveId != SlaveData.slaveId){
            return null;
        }

        if(functionCode == READ_COILS){
            byte[] exceptionsFrame = resolveExceptions(req);
            if(exceptionsFrame != null) {
                return exceptionsFrame;
            }
            byte[] PDU = ModbusPDU.buildReadCoilsResponse(reqStartAddress, reqQuantity);
            int pduLength = PDU.length;
            byte[] MBAP = createHeader(transactionId, unitId, pduLength);
            byte[] frame = new byte[MBAP.length + PDU.length];
            System.arraycopy(MBAP, 0, frame, 0, MBAP.length);
            System.arraycopy(PDU, 0, frame, MBAP.length, pduLength);
            return frame;
        }
        if(functionCode == READ_HOLDING_REGISTERS){
            byte[] exceptionsFrame = resolveExceptions(req);
            if(exceptionsFrame != null) {
                return exceptionsFrame;
            }
            byte[] PDU = ModbusPDU.buildReadHoldingRegistersResponse(reqStartAddress, reqQuantity);
            int pduLength = PDU.length;
            byte[] MBAP = createHeader(transactionId, unitId, pduLength);
            byte[] frame = new byte[MBAP.length + PDU.length];
            System.arraycopy(MBAP, 0, frame, 0, MBAP.length);
            System.arraycopy(PDU, 0, frame, MBAP.length, PDU.length);
            return frame;
        }

        if(functionCode == WRITE_MULTIPLE_COILS) {
            byte byteCount = req[12];
            byte[] dataBytes = Arrays.copyOfRange(req, 13, 13 + byteCount);
            byte[] exceptionsFrame = resolveExceptions(req);
            if(exceptionsFrame != null) {
                return exceptionsFrame;
            }
            byte[] PDU = ModbusPDU.buildWriteMultipleCoilsResponse(reqStartAddress, reqQuantity, dataBytes);
            int pduLength = PDU.length;
            byte[] MBAP = createHeader(transactionId, unitId, pduLength);
            byte[] frame = new byte[MBAP.length + PDU.length];
            System.arraycopy(MBAP, 0, frame, 0, MBAP.length);
            System.arraycopy(PDU, 0, frame, MBAP.length, PDU.length);
            return frame;
        }
        return null;
    }

    private static byte[] resolveExceptions(
            byte[] req
    ){
        int transactionId = ByteFunctions.uniteByte(req[0], req[1]);
        byte unitId = req[6];
        byte[] exceptionFrame = checkExceptions(req);
        if(exceptionFrame != null) {
            int exceptionLength = exceptionFrame.length;
            byte[] MBAP = createHeader(transactionId, unitId, exceptionLength);
            byte[] exFrame = new byte[MBAP.length + exceptionLength];
            System.arraycopy(MBAP, 0, exFrame, 0, MBAP.length);
            System.arraycopy(exceptionFrame, 0, exFrame, MBAP.length, exceptionLength);
            return exFrame;
        }
        return null;
    }

    private static byte[] checkExceptions(byte[] req){
        byte functionCode = req[7];
        int reqStartAddress = ByteFunctions.uniteByte(req[8], req[9]);
        int reqQuantity = ByteFunctions.uniteByte(req[10], req[11]);
        //Lançando exceções
        byte exceptionCode = 0x00;
        boolean exception = false;
        int fc = functionCode & 0xFF;
        //Function 1 - Read Coils E Function 15 - Write Multiple Coils
        if(
                (fc== READ_COILS || (fc == WRITE_MULTIPLE_COILS)) && reqStartAddress > SlaveData.coils.length - 1
                        || ((fc == READ_COILS) || (fc == WRITE_MULTIPLE_COILS)) && (reqStartAddress + reqQuantity) > SlaveData.coils.length
                        || (fc == READ_HOLDING_REGISTERS && reqStartAddress > SlaveData.holdingRegisters.length - 1)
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

