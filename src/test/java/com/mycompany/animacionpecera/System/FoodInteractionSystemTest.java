package com.mycompany.animacionpecera.System;

import com.mycompany.animacionpecera.Components.BoxCollider;
import com.mycompany.animacionpecera.Components.CircleCollider;
import com.mycompany.animacionpecera.Components.FishComponent;
import com.mycompany.animacionpecera.Components.FoodComponent;
import com.mycompany.animacionpecera.Components.Transform;
import com.mycompany.animacionpecera.Entity;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoodInteractionSystemTest {

    @Test
    void circleTouchesBoxAtEdge() {
        BoxCollider box = new BoxCollider(20, 10);
        Transform fish = new Transform(0, 0, 0, 1, 1);
        CircleCollider circle = new CircleCollider(4);

        assertTrue(CollisionMath.intersects(box, fish, circle,
                new Transform(12, 0, 0, 1, 1)));
        assertFalse(CollisionMath.intersects(box, fish, circle,
                new Transform(12.1, 0, 0, 1, 1)));
        assertFalse(CollisionMath.intersects(box, fish, circle,
                new Transform(12, 7, 0, 1, 1)));
    }

    @Test
    void foodIsRemovedOnceAfterContact() {
        Entity firstFish = fishAt(0, 0);
        Entity secondFish = fishAt(0, 0);
        Entity touchingFood = foodAt(10, 0);
        Entity distantFood = foodAt(100, 100);
        List<Entity> entities = new ArrayList<>(
                List.of(firstFish, secondFish, touchingFood, distantFood));

        new FoodInteractionSystem().update(entities, 0.016);

        assertEquals(3, entities.size());
        assertFalse(entities.contains(touchingFood));
        assertTrue(entities.contains(distantFood));
    }

    private Entity fishAt(double x, double y) {
        Entity entity = new Entity();
        entity.add(new FishComponent());
        entity.add(new Transform(x, y, 0, 1, 1));
        entity.add(new BoxCollider(20, 10));
        return entity;
    }

    private Entity foodAt(double x, double y) {
        Entity entity = new Entity();
        entity.add(new FoodComponent());
        entity.add(new Transform(x, y, 0, 1, 1));
        entity.add(new CircleCollider(4));
        return entity;
    }
}
