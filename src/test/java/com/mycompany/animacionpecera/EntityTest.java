package com.mycompany.animacionpecera;

import com.mycompany.animacionpecera.Components.FishComponent;
import com.mycompany.animacionpecera.Components.SteeringComponent;
import com.mycompany.animacionpecera.Components.Transform;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    @Test
    void managesComponentsByExactType() {
        Entity entity = new Entity();
        FishComponent fish = new FishComponent();
        entity.add(fish);

        assertTrue(entity.hasComponent(FishComponent.class));
        assertSame(fish, entity.requireComponent(FishComponent.class));

        entity.remove(FishComponent.class);
        assertFalse(entity.hasComponent(FishComponent.class));
        assertNull(entity.getComponent(FishComponent.class));
        assertThrows(IllegalStateException.class, () -> entity.requireComponent(FishComponent.class));
    }

    @Test
    void transformConvenienceConstructorPreservesScale() {
        Transform transform = new Transform(12, 34, 0.4, 0.6);
        assertEquals(12, transform.getX());
        assertEquals(34, transform.getY());
        assertEquals(0.4, transform.getScaleX());
        assertEquals(0.6, transform.getScaleY());
    }

    @Test
    void steeringRejectsInvalidParameters() {
        assertThrows(IllegalArgumentException.class, () -> new SteeringComponent(-1, 20));
        assertThrows(IllegalArgumentException.class, () -> new SteeringComponent(100, Double.POSITIVE_INFINITY));
    }

    @Test
    void steeringTargetCanBeClearedAfterFoodIsConsumed() {
        SteeringComponent steering = new SteeringComponent(100, 40);
        Entity food = new Entity();
        steering.setTarget(food);
        assertSame(food, steering.getTarget());
        steering.setTarget(null);
        assertNull(steering.getTarget());
    }
}
