package com.mycompany.animacionpecera.System;

import com.mycompany.animacionpecera.Components.BoxCollider;
import com.mycompany.animacionpecera.Components.CircleCollider;
import com.mycompany.animacionpecera.Components.Transform;

/** Geometry needed for fish eating circular food. Coordinates are centered on Transform. */
public final class CollisionMath {

    private CollisionMath() {
    }

    public static boolean intersects(BoxCollider box, Transform boxTransform,
                                     CircleCollider circle, Transform circleTransform) {
        double closestX = Math.max(box.getLeft(boxTransform),
                Math.min(circleTransform.getX(), box.getRight(boxTransform)));
        double closestY = Math.max(box.getTop(boxTransform),
                Math.min(circleTransform.getY(), box.getBottom(boxTransform)));
        double dx = circleTransform.getX() - closestX;
        double dy = circleTransform.getY() - closestY;
        double radius = circle.getRadius(circleTransform);
        return dx * dx + dy * dy <= radius * radius;
    }
}
