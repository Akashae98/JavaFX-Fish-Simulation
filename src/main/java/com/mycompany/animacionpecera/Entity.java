/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.animacionpecera;

import com.mycompany.animacionpecera.Components.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author carol
 */
public class Entity {

    //hashmap of components:
    //the key is the type of component and the value the instance.
    private final Map<Class<? extends Component>, Component> components;

    public Entity() {
        this.components = new HashMap<>();
    }

    //Add component: with <> the C type has to extend Component
    public <C extends Component> void add(C component) {
        Objects.requireNonNull(component, "component");
        components.put(component.getClass(), component);
    }
    
    //Search component
    public <C extends Component> C getComponent(Class<C> componentClass) {
        Objects.requireNonNull(componentClass, "componentClass");
        return componentClass.cast(components.get(componentClass));
    }

    public <C extends Component> C requireComponent(Class<C> componentClass) {
        C component = getComponent(componentClass);
        if (component == null) {
            throw new IllegalStateException("Entity is missing component " + componentClass.getSimpleName());
        }
        return component;
    }
    
    //has component
    public <C extends Component> boolean hasComponent(Class<C> componentClass) {
        Objects.requireNonNull(componentClass, "componentClass");
        return components.containsKey(componentClass);
    }

    // Remove component
    public <C extends Component> void remove(Class<C> componentClass) {
        Objects.requireNonNull(componentClass, "componentClass");
        components.remove(componentClass);
    }

}
