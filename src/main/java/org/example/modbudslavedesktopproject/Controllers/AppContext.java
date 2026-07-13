package org.example.modbudslavedesktopproject.Controllers;

import lombok.Getter;
import org.example.modbudslavedesktopproject.Services.ModbusServiceManager;

public class AppContext {

    private static final AppContext INSTANCE = new AppContext();

    private final ModbusServiceManager manager =
            new ModbusServiceManager();

    private AppContext(){}

    public static AppContext getInstance(){
        return INSTANCE;
    }

    public ModbusServiceManager getManager(){
        return manager;
    }

}