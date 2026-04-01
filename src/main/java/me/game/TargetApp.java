package me.game;

public class TargetApp {

    public static void main(String[] args) throws InterruptedException {
        TargetApp app = new TargetApp();

        System.out.println("Starting game engine");
        while (true) {
            app.updateHealth();
            Thread.sleep(2000);
        }
    }

    public void updateHealth(){
        System.out.println("[Game Engine] Health was updated");
    }
}