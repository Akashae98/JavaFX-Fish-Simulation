package com.mycompany.animacionpecera.System;

import com.mycompany.animacionpecera.Components.FoodComponent;
import com.mycompany.animacionpecera.Components.SteeringComponent;
import com.mycompany.animacionpecera.Components.Transform;
import com.mycompany.animacionpecera.Components.VelocityComponent;
import com.mycompany.animacionpecera.Entity;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SteeringSystemTest {

    @Test
    void turnsTowardNearestFoodAndReturnsToFreeMotionWhenGone() {
        Entity fish = new Entity();
        fish.add(new Transform(0, 0, 0, 1, 1));
        fish.add(new VelocityComponent(0, 20));
        SteeringComponent steering = new SteeringComponent(100, 80);
        fish.add(steering);

        Entity nearFood = foodAt(40, 0);
        Entity farFood = foodAt(70, 0);
        List<Entity> entities = new java.util.ArrayList<>(List.of(fish, farFood, nearFood));
        SteeringSystem system = new SteeringSystem();

        system.update(entities, 0.1);
        assertSame(nearFood, steering.getTarget());
        double velocityAfterTurning = fish.getComponent(VelocityComponent.class).velX;
        assertTrue(velocityAfterTurning > 0);
        assertTrue(velocityAfterTurning <= steering.getMaxSpeed());

        entities.remove(nearFood);
        entities.remove(farFood);
        system.update(entities, 0.1);
        assertNull(steering.getTarget());
        assertEquals(velocityAfterTurning, fish.getComponent(VelocityComponent.class).velX);
    }

    private Entity foodAt(double x, double y) {
        Entity entity = new Entity();
        entity.add(new FoodComponent());
        entity.add(new Transform(x, y, 0, 1, 1));
        return entity;
    }
}
