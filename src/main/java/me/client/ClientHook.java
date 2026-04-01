package me.client;

public class ClientHook{
    public static void onHealthTick(){
        System.out.println("[RuneLite Hook] Intercepted health update event");
    }
}