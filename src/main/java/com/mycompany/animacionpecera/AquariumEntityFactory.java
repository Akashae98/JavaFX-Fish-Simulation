package com.mycompany.animacionpecera;

import com.mycompany.animacionpecera.Components.BoxCollider;
import com.mycompany.animacionpecera.Components.Bubble;
import com.mycompany.animacionpecera.Components.CircleCollider;
import com.mycompany.animacionpecera.Components.ColorSprite;
import com.mycompany.animacionpecera.Components.FishComponent;
import com.mycompany.animacionpecera.Components.FoodComponent;
import com.mycompany.animacionpecera.Components.SpriteComponent;
import com.mycompany.animacionpecera.Components.SteeringComponent;
import com.mycompany.animacionpecera.Components.Transform;
import com.mycompany.animacionpecera.Components.VelocityComponent;
import java.util.Objects;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.paint.Color;

/** Creates aquarium entities and owns their initial, randomized parameters. */
public final class AquariumEntityFactory {

    private final Random random;
    private final ImageManager images;

    public AquariumEntityFactory(Random random, ImageManager images) {
        this.random = Objects.requireNonNull(random);
        this.images = Objects.requireNonNull(images);
    }

    public List<Entity> createInitialPopulation(int fishPairs, double width, double height) {
        List<Entity> population = new ArrayList<>();
        for (int i = 0; i < fishPairs; i++) {
            Position position = randomPoint(width, height);
            population.add(createCoralFish(position));
            population.add(createMulticolorFish(position));
        }
        for (int i = 0; i < 50; i++) {
            population.add(createBubble(width, height,
                    0.15 + random.nextDouble() * 0.1, 140 + random.nextDouble()));
        }
        for (int i = 0; i < 45; i++) {
            population.add(createBubble(width, height,
                    0.25 + random.nextDouble() * 0.2, 100 + random.nextDouble()));
        }
        for (int i = 0; i < 20; i++) {
            population.add(createBubble(width, height,
                    0.4 + random.nextDouble() * 0.3, 80 + random.nextDouble()));
        }
        return population;
    }

    public Position randomPoint(double width, double height) {
        double margin = 20;
        double x = width <= 2 * margin ? width / 2 : margin + random.nextDouble() * (width - 2 * margin);
        double y = height <= 2 * margin ? height / 2 : margin + random.nextDouble() * (height - 2 * margin);
        return new Position(x, y);
    }

    public Entity createBubble(double canvasWidth, double canvasHeight, double size, double speed) {
        Position position = randomPoint(canvasWidth, canvasHeight);
        images.loadImage("bubble", "/Images/bubbleColor.png");
        Entity bubble = new Entity();
        bubble.add(new Bubble());
        bubble.add(new Transform(position.x(), position.y(), 0, size, size));
        bubble.add(new SpriteComponent("bubble"));
        bubble.add(new CircleCollider(images.getWidth("bubble")));
        bubble.add(new VelocityComponent(0, -speed));
        return bubble;
    }

    public Entity createCoralFish(Position position) {
        images.loadImage("coralfish", "/Images/sketchPezCoral.png");
        return baseFish(position, "coralfish");
    }

    public Entity createMulticolorFish(Position position) {
        images.loadImage("multicolorfish", "/Images/pink_fish.png");
        images.loadImage("redfish", "/Images/red_fish.png");

        ColorSprite color = new ColorSprite(randomFishColor(), random.nextDouble());
        String imageKey = switch (color.getHueType()) {
            case ColorUtils.HUE_TURQUOISE, ColorUtils.HUE_PINK, ColorUtils.HUE_PURPLE -> "multicolorfish";
            default -> "redfish";
        };
        Entity fish = baseFish(position, imageKey);
        fish.add(color);
        return fish;
    }

    public Entity createFood(Position position) {
        Entity food = new Entity();
        food.add(new Transform(position.x(), position.y(), 0, 1, 1));
        food.add(new FoodComponent());
        food.add(new CircleCollider(16)); // Diameter; food is consumed within an 8 px radius.
        return food;
    }

    private Entity baseFish(Position position, String imageKey) {
        double scale = 0.3 + random.nextDouble(0.5);
        Entity fish = new Entity();
        fish.add(new Transform(position.x(), position.y(), 0, scale, scale));
        fish.add(new SpriteComponent(imageKey));
        fish.add(new FishComponent());
        fish.add(new SteeringComponent(250, 90));
        fish.add(new BoxCollider(images.getWidth(imageKey), images.getHeight(imageKey)));
        fish.add(new VelocityComponent(random.nextDouble() * 80 - 40,
                random.nextDouble() * 80 - 40));
        return fish;
    }

    private Color randomFishColor() {
        return switch (random.nextInt(4)) {
            case 0 -> Color.rgb(50 + random.nextInt(100), 150 + random.nextInt(70),
                    180 + random.nextInt(75));
            case 1 -> Color.rgb(200 + random.nextInt(55), 100 + random.nextInt(80),
                    140 + random.nextInt(60));
            case 2 -> Color.rgb(150 + random.nextInt(50), 120 + random.nextInt(60),
                    180 + random.nextInt(40));
            default -> Color.CORAL;
        };
    }
}
