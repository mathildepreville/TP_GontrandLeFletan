package com.example.tp_gontrandlefletan;

import javafx.scene.input.KeyCode;

import java.util.HashSet;

// Garde en mémoire l'ensemble des touches du clavier
public class Input {
    private static HashSet<KeyCode> touches = new HashSet<>();

    // Retourne vrai si la touche demandée est présentement maintenue
    public static boolean isKeyPressed(KeyCode code) {
        return touches.contains(code);
    }

    // Ajoute la touche lorsqu'elle est pesée, ou la retire lorsqu'elle est relâchée
    public static void setKeyPressed(KeyCode code, boolean appuie) {
        if(appuie)
            touches.add(code);
        else
            touches.remove(code);
    }
}