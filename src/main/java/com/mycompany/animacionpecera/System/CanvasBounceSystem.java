/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.animacionpecera.System;

import com.mycompany.animacionpecera.Components.BoxCollider;
import com.mycompany.animacionpecera.Components.VelocityComponent;
import com.mycompany.animacionpecera.Components.ColliderComponent;
import com.mycompany.animacionpecera.Components.Bubble;
import com.mycompany.animacionpecera.Components.CircleCollider;
import com.mycompany.animacionpecera.Entity;
import com.mycompany.animacionpecera.Components.Transform;
import javafx.scene.canvas.Canvas;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 *
 * @author carol
 */
public class CanvasBounceSystem extends GameSystem {

    private final Canvas canvas;

    public CanvasBounceSystem(Canvas canvas) {
        this.canvas = canvas;
    }

    @Override
    public void update(List<Entity> entities, double deltaTime) {
        for (Entity entity : entities) {
            if (!entity.hasComponent(Transform.class)) {
                continue;
            }
            Transform transform = entity.getComponent(Transform.class);
            double canvasWidth = canvas.getWidth();
            double canvasHeight = canvas.getHeight();
            if (canvasWidth <= 0 || canvasHeight <= 0) {
                continue;
            }

            if (entity.hasComponent(BoxCollider.class) || entity.hasComponent(CircleCollider.class)) {
                BoxCollider boxCollider = entity.getComponent(BoxCollider.class);
                CircleCollider circleCollider = entity.getComponent(CircleCollider.class);

                // Bubbles reappear at the bottom of the canvas
                if (entity.hasComponent(Bubble.class) && circleCollider != null) {
                    double radius = circleCollider.getRadius(transform);
                    if (transform.getY() - radius < 0) {
                        transform.setY(canvasHeight + radius);
                        transform.setX(ThreadLocalRandom.current().nextDouble(canvasWidth));
                    }
                } else if (boxCollider != null && entity.hasComponent(VelocityComponent.class)) {
                    handleBounce(transform, entity.getComponent(VelocityComponent.class), boxCollider,
                            canvasWidth, canvasHeight);
                }
            }
        }
    }

    private void handleBounce(Transform transform, VelocityComponent velocity, ColliderComponent collider,
                              double canvasWidth, double canvasHeight) {

        double leftEdge = collider.getLeft(transform);
        double rightEdge = collider.getRight(transform);
        double topEdge = collider.getTop(transform);
        double bottomEdge = collider.getBottom(transform);

        // Verify collisions on left and right
        if ((leftEdge <= 0 && velocity.velX < 0) || (rightEdge >= canvasWidth && velocity.velX > 0)) {
            velocity.velX = -velocity.velX; // Invert velocity in x
        }
        if (leftEdge < 0 || rightEdge > canvasWidth) {
            double halfWidth = (rightEdge - leftEdge) / 2.0;
            transform.setX(Math.max(halfWidth, Math.min(canvasWidth - halfWidth, transform.getX())));
        }

        // Verify collision on top and bottom
        if ((topEdge <= 0 && velocity.velY < 0) || (bottomEdge >= canvasHeight && velocity.velY > 0)) {
            velocity.velY = -velocity.velY; // Invert velocity in y
        }
        if (topEdge < 0 || bottomEdge > canvasHeight) {
            double halfHeight = (bottomEdge - topEdge) / 2.0;
            transform.setY(Math.max(halfHeight, Math.min(canvasHeight - halfHeight, transform.getY())));
        }

    }

}
