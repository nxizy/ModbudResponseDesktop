package org.example.modbudslavedesktopproject.Models;

public interface ModbusListener {
    void onRequestReceived(byte[] req);
    void onResponseSent(byte[] res);
}