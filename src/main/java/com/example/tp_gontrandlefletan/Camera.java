package com.example.tp_gontrandlefletan;

import javafx.geometry.Point2D;

// Gère la position de la caméra et convertit les coordonnées du monde vers l'écran
public class Camera {
    private static final double LARGEUR_NIVEAU = MainJavaFX.WIDTH*8; // Un niveau est 8 fois plus large que la fenêtre
    private Point2D positionCamera;

    public Camera() {
        this.positionCamera = new Point2D(0,0);
    }

    // Convertit une position absolue dans le niveau en position visible à l'écran
    public Point2D coordoEcran(Point2D positionMonde){
        return positionMonde.subtract(positionCamera);
    }

    public Point2D getPositionCamera() {
        return positionCamera;
    }

    public void setPositionCamera(Point2D positionCamera) {
        this.positionCamera = positionCamera;
    }

    // Fait avancer la caméra pour suivre Gontrand sans jamais reculer
    public void suivre(Gontrand gontrand ){
        // Place la caméra de façon à garder Gontrand à 20% du bord gauche
        double nouvellePosition = gontrand.getPosition().getX()-MainJavaFX.WIDTH*0.2;

        // Empêche la caméra de dépasser les limites gauche (0) et droite du niveau
        nouvellePosition = Math.min(nouvellePosition,LARGEUR_NIVEAU -MainJavaFX.WIDTH);
        nouvellePosition = Math.max(0, nouvellePosition);

        // La caméra avance uniquement vers la droite (pas de retour en arrière).
        if(nouvellePosition > positionCamera.getX()){
            positionCamera = new Point2D(nouvellePosition,0);
        }
    }
}
