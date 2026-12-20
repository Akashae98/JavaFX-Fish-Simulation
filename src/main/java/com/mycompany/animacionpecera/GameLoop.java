/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.animacionpecera;

import com.mycompany.animacionpecera.System.DebugCollisionRender;
import com.mycompany.animacionpecera.System.GameSystem;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.List;

/**
 *
 * @author carol
 */
public class GameLoop extends AnimationTimer {

    private final GraphicsContext gc;
    private final List<Entity> entities;
    private final List<GameSystem> systems;
    private boolean showBox;
    private boolean running = true;

    // Timing variables
    private long lastUpdate = 0;
    public static final double MAX_DELTA_TIME = 0.05;
    private double elapsedTime = 0;
    private int frames = 0;
    private double fps;
    private double msPerFrame;

    //Constructor
    public GameLoop(Canvas canvas, List<Entity> entities, List<GameSystem> systems) {
        this.gc = canvas.getGraphicsContext2D();
        this.entities = entities;
        this.systems = systems;
    }

    @Override
    public void handle(long now) {
        if (!running) {
            lastUpdate = now;
            return;
        }

        if (lastUpdate == 0) {
            lastUpdate = now;
            return;
        }

        double frameTime = Math.max(0, (now - lastUpdate) / 1_000_000_000.0);
        lastUpdate = now;
        double deltaTime = Math.min(frameTime, MAX_DELTA_TIME);
        updateFpsStats(frameTime);

        //ECS
        for (GameSystem system : systems) {
            system.update(entities, deltaTime);
        }
        displayFPS();
    }

    private void updateFpsStats(double deltaTime) {
        elapsedTime += deltaTime;
        frames++;

        if (elapsedTime >= 0.5) {
            fps = frames / elapsedTime;
            msPerFrame = (elapsedTime / frames) * 1000;
            elapsedTime = 0;
            frames = 0;
        }
    }

    private void displayFPS() {
        gc.setFill(Color.MAGENTA);
        gc.fillText(String.format("%.2f FPS", fps), 10, 20);
        gc.fillText(String.format("%.3f ms/frame", msPerFrame), 10, 35);
    }

    // Public methods to control animation states
    public void setShowBox(boolean show) {
        this.showBox = show;
        for (GameSystem system : systems) {
            if (system instanceof DebugCollisionRender debugRender) {
                debugRender.setShowBox(show);
            }
        }
    }

    public boolean isShowBox() {
        return showBox;
    }

    public void setRunning(boolean running) {
        this.running = running;
        lastUpdate = 0;
    }

    public boolean isRunning() {
        return running;
    }

}
