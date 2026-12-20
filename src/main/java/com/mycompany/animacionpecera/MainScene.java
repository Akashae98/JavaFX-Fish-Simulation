/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.animacionpecera;

import com.mycompany.animacionpecera.System.RenderSystem;
import com.mycompany.animacionpecera.System.MovementSystem;
import com.mycompany.animacionpecera.System.CanvasBounceSystem;
import com.mycompany.animacionpecera.System.DebugCollisionRender;
import com.mycompany.animacionpecera.System.GameSystem;
import com.mycompany.animacionpecera.System.VelocitySystem;
import com.mycompany.animacionpecera.System.FoodInteractionSystem;
import com.mycompany.animacionpecera.System.SteeringSystem;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Wires the aquarium scene, controls and simulation systems. */
public class MainScene extends Application {

    private static final int canvasWidth = 1100;
    private static final int canvasHeight = 650;
    private final Random random = new Random();

    private final List<Entity> entities = new ArrayList<>();
    private final List<GameSystem> systems = new ArrayList<>();

    //GameLoop instance
    private GameLoop gameLoop;

    // Principal method to throw the application
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(canvasWidth, canvasHeight);
        AquariumEntityFactory entityFactory = new AquariumEntityFactory(random, ImageManager.getInstance());

        final int initialFishes = 22;
        entities.addAll(entityFactory.createInitialPopulation(
                initialFishes, canvas.getWidth(), canvas.getHeight()));

        CanvasBounceSystem canvasSystem = new CanvasBounceSystem(canvas);
        MovementSystem movement = new MovementSystem();
        RenderSystem render = new RenderSystem(canvas);
        VelocitySystem vel = new VelocitySystem();
        DebugCollisionRender debug = new DebugCollisionRender(canvas);

        // Update simulation state before drawing the finished frame.
        systems.add(new SteeringSystem());
        systems.add(movement);
        systems.add(canvasSystem);
        systems.add(new FoodInteractionSystem());
        systems.add(vel);
        systems.add(render);
        systems.add(debug);

        //Creates the game loop
        gameLoop = new GameLoop(canvas, entities, systems);

        //buttons
        Button toggleBoxButton = new Button("Show Collisions");
        toggleBoxButton.getStyleClass().addAll("aquarium-button", "aquarium-button-debug");
        toggleBoxButton.setOnAction(e -> {
            boolean newShowBox = !gameLoop.isShowBox();
            gameLoop.setShowBox(newShowBox);
            toggleBoxButton.setText(newShowBox ? "Hide Collisions" : "Show Collisions");
        });

        Button playPauseButton = new Button("Pause");
        playPauseButton.getStyleClass().addAll("aquarium-button", "aquarium-button-play");

        playPauseButton.setOnAction(e -> {
            boolean runningState = !gameLoop.isRunning();
            gameLoop.setRunning(runningState);
            playPauseButton.setText(runningState ? "Pause" : "Resume");
        });

        // Start the game loop after all systems and controls are ready.
        gameLoop.start();

        canvas.setOnMouseClicked(e -> entities.add(entityFactory.createFood(new Position(e.getX(), e.getY()))));

        Button addFishButton = new Button("Add Fish");
        addFishButton.getStyleClass().addAll("aquarium-button", "aquarium-button-fish");
        addFishButton.setOnAction(e -> entities.add(entityFactory.createMulticolorFish(
                new Position(canvas.getWidth() / 2, canvas.getHeight() / 2))));
        Button resetButton = new Button("Reset");
        resetButton.getStyleClass().addAll("aquarium-button", "aquarium-button-reset");
        resetButton.setOnAction(e -> {
            entities.clear();
            entities.addAll(entityFactory.createInitialPopulation(
                    initialFishes, canvas.getWidth(), canvas.getHeight()));
            gameLoop.setRunning(true);
            playPauseButton.setText("Pause");
        });
        Label instructions = new Label("Click the water to drop food");

        FlowPane buttonLayout = new FlowPane();
        buttonLayout.getChildren().addAll(toggleBoxButton, playPauseButton,
                addFishButton, resetButton, instructions);
        buttonLayout.setHgap(10);
        buttonLayout.setVgap(6);
        buttonLayout.setStyle("-fx-padding: 10 14; -fx-alignment: center-left; -fx-background-color: #f3f8fa;");
        instructions.setStyle("-fx-text-fill: #36566a; -fx-font-size: 13px; -fx-padding: 0 4;");

        Pane aquarium = new Pane(canvas);
        canvas.widthProperty().bind(aquarium.widthProperty());
        canvas.heightProperty().bind(aquarium.heightProperty());
        BorderPane layout = new BorderPane();
        layout.setTop(buttonLayout);
        layout.setCenter(aquarium);

        Scene scene = new Scene(layout, canvasWidth, canvasHeight + 50);
        scene.getStylesheets().add(getClass().getResource("/Styles/aquarium.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Acuario JavaFX");
        stage.setMinWidth(520);
        stage.setMinHeight(350);
        stage.show();
    }

}
