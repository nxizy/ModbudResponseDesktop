package org.example.modbudslavedesktopproject.Services;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;
import org.example.modbudslavedesktopproject.Modbus.CRC16;
import org.example.modbudslavedesktopproject.Modbus.ModbusFrame;
import org.example.modbudslavedesktopproject.Models.ModbusListener;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

public class ModbusService {
    private static final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private static long lastByteTime = 0;
    private static final long FRAME_TIMEOUT_MS = 10; // pode ajustar depois
    private static final List<ModbusListener> listeners = new ArrayList<>();

    public static void startSlave(SerialPort port) {

        lastByteTime = System.currentTimeMillis();

        port.addDataListener(new SerialPortDataListener() {

            @Override
            public int getListeningEvents() {
                return SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
            }

            @Override
            public void serialEvent(SerialPortEvent event) {

                SerialPort port = event.getSerialPort();

                byte[] temp = new byte[port.bytesAvailable()];
                port.readBytes(temp, temp.length);

                synchronized (buffer) {

                    try {
                        buffer.write(temp);
                        lastByteTime = System.currentTimeMillis();
                    } catch (Exception e) {
                        buffer.reset();
                    }
                }
            }
        });

        startFrameWatcher(port);
    }

    private static void startFrameWatcher(SerialPort port) {

        new Thread(() -> {

            while (port.isOpen()) {

                try {
                    Thread.sleep(2); // leve, não pesado

                    byte[] frame;
                    synchronized (buffer) {

                        if (buffer.size() == 0) continue;

                        long now = System.currentTimeMillis();

                        long silence = now - lastByteTime;

                        if (silence < FRAME_TIMEOUT_MS) {
                            continue; // ainda recebendo bytes
                        }

                        frame = buffer.toByteArray();
                        buffer.reset();
                    }
                    notifyRequest(frame);
                    // aqui SIM temos frame "fechado"
                    handleFrame(frame, port);

                } catch (Exception e) {
                    e.printStackTrace();
                    synchronized (buffer) {
                        buffer.reset();
                    }
                }
            }

        }).start();
    }

    private static void handleFrame(byte[] frame, SerialPort port) {

        if (frame.length < 8) return;

        if (!CRC16.validateCRC(frame, frame.length)) {
            return;
        }

        byte[] res = handleFunction(frame);

        if (res != null) {
            port.writeBytes(res, res.length);
            notifyResponse(res);
        }
    }

    private static byte[] handleFunction(byte[] req) {
        int functionCode = req[1] & 0xFF;
        byte[] res;
        switch(functionCode){
            case 1:
                res = ModbusFrame.buildReadCoilsResponse(
                        req
                );
                break;

            case 3:
                res = ModbusFrame.buildReadHoldingRegistersResponse(
                        req
                );
                break;
            case 15:
                res = ModbusFrame.buildWriteMultipleCoilsResponse(
                        req
                );
                break;
            default:
                return null;
        }
        return res;
    }

    public static void addListener(ModbusListener listener) {
        listeners.add(listener);
    }
    public static void removeListener(ModbusListener listener){
        listeners.remove(listener);
    }

    private static void notifyRequest(byte[] req) {
        for (ModbusListener listener : listeners) {
            listener.onRequestReceived(req);
        }
    }

    private static void notifyResponse(byte[] res) {
        for (ModbusListener listener : listeners) {
            listener.onResponseSent(res);
        }
    }
}
