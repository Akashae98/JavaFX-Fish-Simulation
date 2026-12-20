package com.mycompany.animacionpecera.System;

import com.mycompany.animacionpecera.Components.FoodComponent;
import com.mycompany.animacionpecera.Components.SteeringComponent;
import com.mycompany.animacionpecera.Components.Transform;
import com.mycompany.animacionpecera.Components.VelocityComponent;
import com.mycompany.animacionpecera.Entity;
import java.util.ArrayList;
import java.util.List;

/** Gently turns fish toward the nearest food within their detection radius. */
public class SteeringSystem extends GameSystem {

    private static final double TURN_RESPONSE_PER_SECOND = 3.0;

    @Override
    public void update(List<Entity> entities, double deltaTime) {
        if (deltaTime <= 0) {
            return;
        }

        List<Entity> food = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity.hasComponent(FoodComponent.class) && entity.hasComponent(Transform.class)) {
                food.add(entity);
            }
        }

        for (Entity fish : entities) {
            if (!fish.hasComponent(SteeringComponent.class)
                    || !fish.hasComponent(Transform.class)
                    || !fish.hasComponent(VelocityComponent.class)) {
                continue;
            }
            SteeringComponent steering = fish.getComponent(SteeringComponent.class);
            Transform position = fish.getComponent(Transform.class);
            Entity target = nearestFood(food, position, steering.getDetectionRadius());
            steering.setTarget(target);
            if (target == null) {
                continue;
            }

            Transform destination = target.getComponent(Transform.class);
            double dx = destination.getX() - position.getX();
            double dy = destination.getY() - position.getY();
            double distance = Math.hypot(dx, dy);
            if (distance == 0) {
                continue;
            }

            VelocityComponent velocity = fish.getComponent(VelocityComponent.class);
            double desiredX = dx / distance * steering.getMaxSpeed();
            double desiredY = dy / distance * steering.getMaxSpeed();
            double blend = Math.min(1.0, deltaTime * TURN_RESPONSE_PER_SECOND);
            velocity.velX += (desiredX - velocity.velX) * blend;
            velocity.velY += (desiredY - velocity.velY) * blend;
        }
    }

    private Entity nearestFood(List<Entity> food, Transform fish, double detectionRadius) {
        Entity nearest = null;
        double nearestDistanceSquared = detectionRadius * detectionRadius;
        for (Entity candidate : food) {
            Transform position = candidate.getComponent(Transform.class);
            double dx = position.getX() - fish.getX();
            double dy = position.getY() - fish.getY();
            double distanceSquared = dx * dx + dy * dy;
            if (distanceSquared <= nearestDistanceSquared) {
                nearest = candidate;
                nearestDistanceSquared = distanceSquared;
            }
        }
        return nearest;
    }
}
