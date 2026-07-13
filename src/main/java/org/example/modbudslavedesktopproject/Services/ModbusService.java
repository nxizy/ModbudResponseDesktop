package org.example.modbudslavedesktopproject.Services;

import org.example.modbudslavedesktopproject.Models.ENUMs.Protocol;
import org.example.modbudslavedesktopproject.Models.ModbusListener;

public interface ModbusService {
    void start();
    void stop();
    void addListener(ModbusListener listener);
    void removeListener(ModbusListener listener);
    Protocol whichProtocol();
}
