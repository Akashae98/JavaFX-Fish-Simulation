package com.mycompany.animacionpecera.System;

import com.mycompany.animacionpecera.Components.BoxCollider;
import com.mycompany.animacionpecera.Components.CircleCollider;
import com.mycompany.animacionpecera.Components.FishComponent;
import com.mycompany.animacionpecera.Components.FoodComponent;
import com.mycompany.animacionpecera.Components.Transform;
import com.mycompany.animacionpecera.Entity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Removes a food entity once a fish reaches it. No list is changed during iteration. */
public class FoodInteractionSystem extends GameSystem {

    @Override
    public void update(List<Entity> entities, double deltaTime) {
        List<Entity> fish = new ArrayList<>();
        List<Entity> food = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity.hasComponent(FishComponent.class)
                    && entity.hasComponent(Transform.class)
                    && entity.hasComponent(BoxCollider.class)) {
                fish.add(entity);
            } else if (entity.hasComponent(FoodComponent.class)
                    && entity.hasComponent(Transform.class)
                    && entity.hasComponent(CircleCollider.class)) {
                food.add(entity);
            }
        }

        Set<Entity> consumed = new HashSet<>();
        for (Entity swimmer : fish) {
            BoxCollider fishBox = swimmer.getComponent(BoxCollider.class);
            Transform fishTransform = swimmer.getComponent(Transform.class);
            for (Entity morsel : food) {
                if (consumed.contains(morsel)) {
                    continue;
                }
                if (CollisionMath.intersects(fishBox, fishTransform,
                        morsel.getComponent(CircleCollider.class),
                        morsel.getComponent(Transform.class))) {
                    consumed.add(morsel);
                    break;
                }
            }
        }
        entities.removeAll(consumed);
    }
}
