package org.example.modbudslavedesktopproject.Services;

import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;
import org.example.modbudslavedesktopproject.Modbus.ByteFunctions;
import org.example.modbudslavedesktopproject.Modbus.ModbusRTUFrame;
import org.example.modbudslavedesktopproject.Models.ENUMs.Protocol;
import org.example.modbudslavedesktopproject.Models.ModbusListener;

import java.io.ByteArrayOutputStream;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

public class RTUService implements ModbusService{
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private long lastByteTime = 0;
    private static final long FRAME_TIMEOUT_MS = 10;
    private final List<ModbusListener> listeners = new ArrayList<>();
    private SerialPort port;
    private volatile boolean running;
    private Thread frameWatcherThread;
    private SerialPortDataListener listener;

    public RTUService(SerialPort port) {
        this.port = port;
    }

    public void startSlave(SerialPort port) {
        this.port = port;
        lastByteTime = System.currentTimeMillis();

        if(running) {
            return;
        }

        listener = new SerialPortDataListener() {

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
        };
        port.addDataListener(listener);

        startFrameWatcher();
    }

    public void stopSlave(){

        running = false;

        if(port != null){

            port.removeDataListener();
            port = null;
        }

        if(frameWatcherThread != null){

            frameWatcherThread.interrupt();
            frameWatcherThread = null;
        }

        synchronized(buffer){

            buffer.reset();

        }

    }

    private void startFrameWatcher() {
        running = true;

        frameWatcherThread = new Thread(() -> {

            while (running) {

                try {
                    Thread.sleep(2);

                    byte[] frame;
                    synchronized (buffer) {

                        if (buffer.size() == 0) continue;

                        long now = System.currentTimeMillis();

                        long silence = now - lastByteTime;

                        if (silence < FRAME_TIMEOUT_MS) {
                            continue;
                        }

                        frame = buffer.toByteArray();
                        buffer.reset();
                    }
                    notifyRequest(frame);
                    handleFrame(frame);

                }
                catch (InterruptedException e) {
                    return;
                }
                catch (Exception e) {
                    e.printStackTrace();
                    synchronized (buffer) {
                        buffer.reset();
                    }
                }
            }

        }, "RTU-FrameWatcher");
        frameWatcherThread.start();
    }

    private void handleFrame(byte[] frame) {
        if (frame.length < 8) return;

        if (!ByteFunctions.validateCRC(frame, frame.length)) {
            return;
        }

        byte[] res = handleFunction(frame);

        if (res != null) {
            this.port.writeBytes(res, res.length);
            notifyResponse(res);
        }
    }

    private byte[] handleFunction(byte[] req) {
        int functionCode = req[1] & 0xFF;
        byte[] res;
        switch(functionCode){
            case 1:
                res = ModbusRTUFrame.buildReadCoilsResponse(
                        req
                );
                break;

            case 3:
                res = ModbusRTUFrame.buildReadHoldingRegistersResponse(
                        req
                );
                break;
            case 15:
                res = ModbusRTUFrame.buildWriteMultipleCoilsResponse(
                        req
                );
                break;
            default:
                return null;
        }
        return res;
    }

    @Override
    public void start() {
        startSlave(port);
    }

    @Override
    public void stop() {
        stopSlave();
    }

    public void addListener(ModbusListener listener) {
        listeners.add(listener);
    }
    public void removeListener(ModbusListener listener){
        listeners.remove(listener);
    }

    @Override
    public Protocol whichProtocol() {
        return Protocol.RTU;
    }

    private void notifyRequest(byte[] req) {
        for (ModbusListener listener : listeners) {
            listener.onRequestReceived(req);
        }
    }

    private void notifyResponse(byte[] res) {
        for (ModbusListener listener : listeners) {
            listener.onResponseSent(res);
        }
    }
}
