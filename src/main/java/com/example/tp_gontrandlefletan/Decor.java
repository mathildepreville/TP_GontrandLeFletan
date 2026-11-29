package com.example.tp_gontrandlefletan;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

// Représente un élément de décor immobile en arrière-plan (algues)
public class Decor extends ObjetDuJeu{

    // Initialise un décor sans vitesse ni accélération avec ses dimensions fixes (80x119 px)
    public Decor(Point2D position, Image image) {
        super(new Point2D(0,0), position, new Point2D(0,0), new Point2D(80,119), image);
    }
}
