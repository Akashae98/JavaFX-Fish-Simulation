package com.mycompany.animacionpecera.Components;
import com.mycompany.animacionpecera.ColorUtils;
import javafx.scene.paint.Color;


public class ColorSprite extends Component{

    private final String hueType;
    private final double hue;
    private final double variation;

    public ColorSprite(Color color, double random) {
        this.hue = color.getHue();
        this.variation = random;
        this.hueType = ColorUtils.getHueType(hue);
    }

    public double getHue() {
        return hue;
    }

    public double getVariation() {
        return variation;
    }

    public String getHueType() {
        return hueType;
    }

}
