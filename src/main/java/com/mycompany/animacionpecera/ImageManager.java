/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.animacionpecera;

import java.util.HashMap;
import java.util.Map;
import java.net.URL;
import java.util.Objects;
import javafx.scene.image.Image;

/**
 *
 * @author carol
 */
public class ImageManager {

    private final Map<String, Image> images = new HashMap<>();
    private static ImageManager instance;

    public static ImageManager getInstance() {
        if (instance == null) {
            instance = new ImageManager();
        }
        return instance;
    }

    public void loadImage(String key, String path) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(path, "path");
        if (!images.containsKey(key)) {
            URL resource = ImageManager.class.getResource(path);
            if (resource == null) {
                throw new IllegalArgumentException("Image resource not found: " + path);
            }
            Image image = new Image(resource.toExternalForm());
            if (image.isError()) {
                throw new IllegalStateException("Could not load image resource: " + path, image.getException());
            }
            images.put(key, image);
        }
    }

    public Image getImage(String key) {
        Image image = images.get(key);
        if (image == null) {
            throw new IllegalArgumentException("Image key has not been loaded: " + key);
        }
        return image;
    }

    public boolean hasImage(String key) {
        return images.containsKey(key);
    }
    
    public double getWidth (String key){
       return getImage(key).getWidth(); 
    }
    
    public double getHeight (String key){
       return getImage(key).getHeight();
    }
}
