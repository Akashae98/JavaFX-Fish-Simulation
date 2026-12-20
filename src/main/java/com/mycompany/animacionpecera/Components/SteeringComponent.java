package com.mycompany.animacionpecera.Components;

import com.mycompany.animacionpecera.Entity;

/** Parameters and current target used by the fish steering system. */
public final class SteeringComponent extends Component {

    private final double detectionRadius;
    private final double maxSpeed;
    private Entity target;

    public SteeringComponent(double detectionRadius, double maxSpeed) {
        if (!Double.isFinite(detectionRadius) || detectionRadius <= 0) {
            throw new IllegalArgumentException("detectionRadius must be finite and positive");
        }
        if (!Double.isFinite(maxSpeed) || maxSpeed <= 0) {
            throw new IllegalArgumentException("maxSpeed must be finite and positive");
        }
        this.detectionRadius = detectionRadius;
        this.maxSpeed = maxSpeed;
    }

    public double getDetectionRadius() {
        return detectionRadius;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public Entity getTarget() {
        return target;
    }

    public void setTarget(Entity target) {
        this.target = target;
    }
}
