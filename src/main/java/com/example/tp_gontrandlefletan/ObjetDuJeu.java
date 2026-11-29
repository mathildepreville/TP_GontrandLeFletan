package com.example.tp_gontrandlefletan;


import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

// Classe mère abstraite regroupant la physique, l'affichage et les collisions des éléments du jeu
public abstract class ObjetDuJeu {
    protected Point2D position;
    protected Point2D velocite;
    protected Point2D acceleration;
    protected Point2D taille;
    protected Image image;

    // Initialise un objet du jeu avec ses vecteurs de mouvement, sa taille et son image
    public ObjetDuJeu(Point2D velocite, Point2D position, Point2D acceleration, Point2D taille, Image image) {
        this.velocite = velocite;
        this.position = position;
        this.acceleration = acceleration;
        this.taille = taille;
        this.image = image;
    }

    // Dessine l'objet à l'écran en convertissant sa position selon la caméra
    public void draw(GraphicsContext context,Camera camera){
        var coordonEcran = camera.coordoEcran(position);
        context.drawImage(image,coordonEcran.getX(),coordonEcran.getY(), taille.getX(), taille.getY());

    }

    // Met à jour la vitesse et la position selon le temps écoulé
    public void update(double deltaTemps){
        velocite = velocite.add(acceleration.multiply(deltaTemps));
        position = position.add(velocite.multiply(deltaTemps));

    }

    // Vérifie si le rectangle englobant de cet objet chevauche celui d'un autre objet
    public boolean collisionneAvec(ObjetDuJeu autre) {

        return getDroite() > autre.getGauche() &&
                getGauche() < autre.getDroite() &&
                getBas() > autre.getHaut() &&
                getHaut() < autre.getBas();
    }

    public double getHaut() {
        return position.getY();
    }

    public double getBas() {
        return position.getY() + taille.getY();
    }

    public double getGauche() {
        return position.getX();
    }

    public double getDroite() {
        return position.getX() + taille.getX();
    }

    public Point2D getCentre() {
        return position.add(taille.multiply(1/2.0));
    }

    public Point2D getPosition() {
        return position;
    }

    public Point2D getTaille() {
        return taille;
    }

    public void setPosition(Point2D position) {
        this.position = position;
    }

    public Image getImage() {
        return image;
    }
}
