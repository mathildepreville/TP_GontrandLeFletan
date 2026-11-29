package com.example.tp_gontrandlefletan;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import javafx.geometry.Point2D;

// Représente le baril flottant qui change le projectile de Gontrand au contact
public class Baril extends ObjetDuJeu{

    private static final double PERIODE = 3.0;//nb de seconde pour une oscillation complete
    private double tempsEcoule = 0;
    private boolean utilise = false;
    private Image imageOuvert = new Image("baril-ouvert.png");

    public Baril(Point2D position) {
        super(
                Point2D.ZERO,
                position,
                Point2D.ZERO,
                new Point2D(70, 83),
                new Image("baril.png")
        );

    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {

        super.draw(context, camera);
    }

    @Override
    public void update(double deltaTemps) {

        tempsEcoule += deltaTemps;//additiopnne le temps ecoule
        super.update(deltaTemps);

        double y = (MainJavaFX.HEIGHT - taille.getY()) / 2 * Math.sin(2 * Math.PI * tempsEcoule / PERIODE)
                + (MainJavaFX.HEIGHT - taille.getY()) / 2;

        position = new Point2D(position.getX(), y);
        // Calcule la position verticale avec le sinus
    }

    public void utiliser() {
        utilise = true;
        image = imageOuvert;
    }//change letat et limage du baril

    public boolean estUtilise() {
        return utilise;
    }//permet de verifier si le baril a ete utiliser

    public boolean toucherGontrand(Gontrand gontrand) {

        if (!estUtilise() && gontrand.collisionneAvec(this)) {//si na pas ete utiliser et que gontrand en collision avec this (baril)
            utiliser();//change letat et limage
            return true;
        }

        return false;//sinon, toucherGontrand est false
    }

    // Réinitialise et replace le baril à une position aléatoire pour un nouveau niveau
    public void nouveauBaril(double largeurNiveau) {

        double x = largeurNiveau * (0.2 + Math.random() * 0.6);//pos entre 1/5 et 4/5 au hasard
        double y = (MainJavaFX.HEIGHT - taille.getY()) / 2;

        position = new Point2D(x, y);

        tempsEcoule = 0;
        utilise = false;
        image = new Image("baril.png");
    }
}



