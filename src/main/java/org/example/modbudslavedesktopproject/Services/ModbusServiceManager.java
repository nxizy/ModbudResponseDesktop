package org.example.modbudslavedesktopproject.Services;

public class ModbusServiceManager {
    private ModbusService service;

    public void use(ModbusService service){

        if(this.service != null){
            this.service.stop();
        }

        this.service = service;
    }

    public void start(){

        if(service != null){
            service.start();
        }

    }

    public void stop(){

        if(service != null){
            service.stop();
        }

    }

    public ModbusService getService(){

        return service;

    }
}
