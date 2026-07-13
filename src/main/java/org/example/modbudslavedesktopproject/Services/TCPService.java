package org.example.modbudslavedesktopproject.Services;

import org.example.modbudslavedesktopproject.Modbus.ByteFunctions;
import org.example.modbudslavedesktopproject.Modbus.ModbusTCPFrame;
import org.example.modbudslavedesktopproject.Models.ENUMs.Protocol;
import org.example.modbudslavedesktopproject.Models.ModbusListener;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TCPService implements ModbusService{
    private Thread serverThread;
    private ServerSocket serverSocket;
    private volatile boolean running;
    private final List<Socket> clients = new CopyOnWriteArrayList<>();
    private final List<ModbusListener> listeners = new ArrayList<>();

    public void start(){
        if(running){
            return;
        }
        running = true;
        serverThread =
                new Thread(
                        this::monitorServer,
                        "TCP-Server"
                );
        serverThread.start();
    }

    public void stop() {
        running = false;
        if(serverSocket != null){
            try{
                serverSocket.close();
            }catch (IOException ignored){}
            serverSocket = null;
        }

        if(serverThread != null){
            serverThread.interrupt();
            serverThread = null;
        }
        for(Socket client : clients){
            try{
                client.close();
            }catch(IOException ignored){}
        }

        clients.clear();
    }

    public void addListener(ModbusListener listener){
        listeners.add(listener);
    }

    public void removeListener(ModbusListener listener){
        listeners.remove(listener);
    }

    @Override
    public Protocol whichProtocol() {
        return Protocol.TCP;
    }

    private void notifyRequest(byte[] req) {
        for (ModbusListener listener : listeners) {
            listener.onRequestReceived(req);
        }
    }

    private void notifyResponse(byte[] res){
        for(ModbusListener listener : listeners){
            listener.onResponseSent(res);
        }
    }

    private void monitorServer() {
        try {
            serverSocket = new ServerSocket(502);
            System.out.println("TCP Server started on port 502");
            while (running) {
                Socket client = serverSocket.accept();
                Thread t = new Thread(
                        () -> serveMaster(client),
                        "TCP-Client-" + client.getInetAddress()
                );
                t.start();
            }
        }
        catch(SocketException e){
            if(!running){
                return;
            }

            e.printStackTrace();

        }
        catch(IOException e){

            e.printStackTrace();

        }

    }

    private void serveMaster(Socket client) {
        try{
            System.out.println("Connection established");
            clients.add(client);
            DataInputStream in = new DataInputStream(client.getInputStream());
            OutputStream out = client.getOutputStream();
            while(running && !client.isClosed()){
                byte[] mbap = new byte[7];
                in.readFully(mbap);
                int length = ByteFunctions.uniteByte(mbap[4], mbap[5]);
                byte[] pdu = new byte[length - 1];
                in.readFully(pdu);
                byte[] frame = new byte[mbap.length + pdu.length];
                System.arraycopy(mbap, 0, frame, 0, mbap.length);
                System.arraycopy(pdu, 0, frame, mbap.length, pdu.length);
                notifyRequest(frame);
                byte[] res = ModbusTCPFrame.createResponse(frame);
                if(res != null) {
                    out.write(res);
                    notifyResponse(res);
                    out.flush();
                }
            }
        }
        catch (EOFException e){
            System.out.println("Client disconnected");
        }
        catch (SocketException e) {
            if(!running){
                return;
            }
            throw new RuntimeException(e);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        finally {
            try{
                client.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            clients.remove(client);
        }
    }
}
