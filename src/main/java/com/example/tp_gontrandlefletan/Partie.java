package com.example.tp_gontrandlefletan;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class Partie {

    private Image imageProjectileActuel;
    private ArrayList<Decor> decors;
    private Color couleurFond;
    private boolean retourAccueil = false; //vérifie si on retourne à scene menu
    private boolean finDePartie = false; //vérifie si fin de partie
    private double tempsFinDePartie = 3; //temps d'affichage de fin de partie
    private int numeroNiveau = 1; //numéro du niveau
    private double tempsAffichageNiveau = 4; //temps d'affichage du niveau au début
    private boolean pause = false; //vérifie si pause active
    private boolean pAvant = false; //vérifie si déjà mode pause
    private static final double LARGEUR_NIVEAU = MainJavaFX.WIDTH*8;
    private boolean modeDebug = false; //vérifie si debug active
    private boolean dAvant = false; //vérifie si déjà mode debug
    private boolean rAvant = false; //vérifie si on avait déjà cliqué R
    private boolean tAvant = false; //vérifie si on avait déjà cliqué T
    private boolean qAvant = false; //vérifie si on avait déjà cliqué Q
    private boolean wAvant = false; //vérifie si on avait déjà cliqué W
    private boolean eAvant = false; //vérifie si on avait déjà cliqué E
    private boolean debugChamp = false; // Active/désactive l'affichage du champ électrique (touche F)
    private boolean fAvant = false;     // Vérifie si on avait déjà cliqué F
    private Camera camera;
    private Gontrand gontrand;
    private ArrayList<PoissonEnnemi> poissonEnnemis;
    private ArrayList<Projectile> projectiles;
    private TypeProjectile typeProjectile = TypeProjectile.ETOILE;//commence à lancer des étoiles
    private Baril baril;
    private double tempDepuisDernierGroupe = 0; // Temps écoulé depuis l'apparition du dernier groupe d'ennemis.
    private double tempsDepuisDernierTir = 0; //Temps écoulé depuis le dernier tir projectile

    Random rnd = new Random();

    Partie(){
        genererCouleurFond();

        decors = new ArrayList<>();
        genererDecor();

        gontrand = new Gontrand(new Point2D(0,0), //vitesse
                new Point2D(0,100), //position
                new Point2D(100,100), // accélération
                new Point2D(120,90), //taille
                new Image("gontrand.png"));

        poissonEnnemis = new ArrayList<>();

        camera = new Camera();

        projectiles = new ArrayList<>();

        imageProjectileActuel = new Image("etoile.png");

        double x = LARGEUR_NIVEAU * (0.2 + rnd.nextDouble() * 0.6);//pos entre 1/5 et 4/5 au hasard
        double y = (MainJavaFX.HEIGHT - 83.0) / 2.0;

        baril = new Baril(new Point2D(x, y));
    }

    public void update(double deltaTemps){
        updateDebug();

        // Activation/désactivation mode Pause
        boolean pMaintenant = Input.isKeyPressed(KeyCode.P);

        if(pMaintenant && !pAvant){
            pause = !pause;
        }
        pAvant = pMaintenant;

        //Afficher fin de partie 3 sec
        if(finDePartie){
            tempsFinDePartie -= deltaTemps;

            //Retour à la scène ménu
            if(tempsFinDePartie <= 0){
                retourAccueil = true;
            }

            return;
        }


        if(!pause){

            //Affichage du début du niveau 4 sec
            if(tempsAffichageNiveau > 0){
                tempsAffichageNiveau -= deltaTemps;
            }

            // Met à jour les déplacements de Gontrand
            gontrand.update(deltaTemps);

            //Faire la caméra suivre gontrand
            camera.suivre(gontrand);

            // Empêche gontrand de sortir de l'écran
            if(gontrand.getGauche()<camera.getPositionCamera().getX()){
                gontrand.setPosition(new Point2D(camera.getPositionCamera().getX(),gontrand.getPosition().getY()));
            }
            if(gontrand.getDroite()>LARGEUR_NIVEAU){
                gontrand.setPosition(new Point2D(LARGEUR_NIVEAU-gontrand.getTaille().getX(),gontrand.getPosition().getY()));
            }
            if(gontrand.getHaut()<0){
                gontrand.setPosition(new Point2D(gontrand.getPosition().getX(),0));
            }
            if(gontrand.getBas()>MainJavaFX.HEIGHT){
                gontrand.setPosition(new Point2D(gontrand.getPosition().getX(),MainJavaFX.HEIGHT-gontrand.getTaille().getY()));
            }

            // Fait apparaître un nouveau groupe
            double tempsEntreGroupes = 0.75 + 1/ Math.sqrt(numeroNiveau);
            tempDepuisDernierGroupe += deltaTemps;
            if(tempDepuisDernierGroupe >= tempsEntreGroupes ){
                creerGroupEnnemi();
                tempDepuisDernierGroupe = 0;
            }

            //Gestion des vies
            for (PoissonEnnemi poisson : poissonEnnemis) {
                poisson.update(deltaTemps);
                if(gontrand.collisionneAvec(poisson)){
                    gontrand.perdreVie();
                    if(gontrand.getVies() <= 0){
                        finDePartie = true;
                    }
                }
            }

            //Clear poisson ennemi une fois collision ou une fois sortit de l'écran
            poissonEnnemis.removeIf(poisson-> gontrand.collisionneAvec(poisson)
                    || poisson.getGauche()<camera.getPositionCamera().getX());

            //Gontrand peut lancer au maximum un projectile à chaque 0.5s
            tempsDepuisDernierTir += deltaTemps;

            if(Input.isKeyPressed(KeyCode.SPACE)
                    && tempsDepuisDernierTir >= 0.5){

                lancerProjectile();
                tempsDepuisDernierTir = 0;
            }

            for (Projectile projectile : projectiles) {

                if (projectile instanceof BoiteSardines sardine) {

                    Point2D champ = champElectrique(poissonEnnemis, sardine.getCentre());
                    //update les boitesSardines en fonction des poissonEnnemis et du centre de la boite

                    sardine.update(deltaTemps, champ, MainJavaFX.HEIGHT);

                } else {

                    projectile.update(deltaTemps);//update le reste des projectiles en appelant leur methode update respective
                }
            }
            verifierCollisionsProjectiles();

            //Met à jour les déplacements du baril en s'assurant qu'il disparait lorsque la caméra le dépasse
            if (baril != null) {
                baril.update(deltaTemps);

                // Vérifier si Gontrand touche le baril
                if (baril.toucherGontrand(gontrand)) {
                    changerTypeProjectile();
                }

                // Vérifier si le baril est sorti de l'écran
                double droiteBarilEcran = camera.coordoEcran(
                        new Point2D(baril.getDroite(), baril.getPosition().getY())
                ).getX();

                if (droiteBarilEcran < 0) {
                    baril = null;
                }
            }

            //Démarre prochain niveau une fois victoire
            if(gontrand.getDroite()>=LARGEUR_NIVEAU){
                prochainNiveau();
            }

        }

    }

    public void draw(GraphicsContext context){
        drawDebug(context);

        //Décor
        for(Decor decor : decors){
            decor.draw(context,camera);
        }

        //Debut affichage niveau
        if(tempsAffichageNiveau > 0){
            context.setFill(Color.WHITE);

            context.setFont(Font.font(80));

            context.fillText("NIVEAU "+ numeroNiveau,
                    MainJavaFX.WIDTH/2.0-150.0,
                    MainJavaFX.HEIGHT/2.0);
        }

        //Barre de vie
        double largeurVie = 150.0 * gontrand.getVies()/4.0;
        context.setFill(Color.WHITE);
        context.fillRect(20,20,largeurVie,20);
        context.setStroke(Color.WHITE);
        context.strokeRect(20,20,150,20);

        //Image projectile actuelle à côté de la barre de vie
        context.drawImage(
                imageProjectileActuel,
                190,
                10,
                40,
                40
        );

        //Gontrand
        gontrand.draw(context,camera);

        //Poissons ennemis
        for (PoissonEnnemi poisson : poissonEnnemis) {
            poisson.draw(context, camera);
        }

        //Projectiles
        for (Projectile projectile : projectiles) {
            projectile.draw(context, camera);
        }//dessiner les projectiles

        //Baril
        if (baril != null) {
            baril.draw(context, camera);//dessiner un baril
        }

        //Pause
        if(pause){
            context.setFill(
                    Color.rgb(0,0,0,0.4)
            );

            context.fillRect(
                    0,
                    0,
                    MainJavaFX.WIDTH,
                    MainJavaFX.HEIGHT
            );

            context.setFill(Color.WHITE);

            context.setFont(Font.font(100));

            context.fillText(
                    "PAUSE",
                    MainJavaFX.WIDTH / 2.0 -150,
                    MainJavaFX.HEIGHT / 2.0
            );
        }

        //Fin de partie
        if (finDePartie) {
            context.setFill(Color.DARKRED);
            context.setFont(Font.font(80));
            context.fillText("FIN DE PARTIE", MainJavaFX.WIDTH/2.0-250.0,MainJavaFX.HEIGHT/2.0);

        }
    }

    public Color getCouleurFond() {
        return couleurFond;
    }

    public void genererCouleurFond(){
        double hue = rnd.nextDouble(190,271);
        couleurFond = Color.hsb(hue, 0.84,1.0);
    }

    public void genererDecor(){
        double x = 0;
        while(x < LARGEUR_NIVEAU){
            String imageChoisie = "decor"+rnd.nextInt(1,7)+".png";
            decors.add(new Decor(new Point2D(x,MainJavaFX.HEIGHT-119+10),new Image(imageChoisie)));
            x += 80+rnd.nextDouble();
        }
    }

    public void prochainNiveau(){
        //génère couleur fond différent
        genererCouleurFond();

        //génère décor
        genererDecor();

        //update numéro niveau
        numeroNiveau++;

        //clear list ancienne des ennemis
        poissonEnnemis.clear();

        //clear projectiles anciens
        projectiles.clear();

        //update gontrand position
        gontrand.setPosition(new Point2D(0,100));

        //reset vies
        gontrand.setVies(4);

        //reset position de la caméra
        camera.setPositionCamera(new Point2D(0,0));

        //reset temps affichage
        tempsAffichageNiveau = 4;

        //cree un baril a chaque niveau
        double x = LARGEUR_NIVEAU * (0.2 + rnd.nextDouble() * 0.6);//pos entre 1/5 et 4/5 au hasard
        double y = (MainJavaFX.HEIGHT - 83.0) / 2.0;

        baril = new Baril(new Point2D(x, y));

    }

    public boolean isRetourAccueil(){
        return retourAccueil;
    }

    public void resetFinDePartie(){
        retourAccueil = false;
        finDePartie = false;
        tempsFinDePartie = 3;
    }

    public void updateDebug(){
        // Activation/désactivation mode debug_D
        boolean dMaintenant = Input.isKeyPressed(KeyCode.D);

        if(dMaintenant && !dAvant){
            modeDebug = !modeDebug;
        }

        dAvant = dMaintenant;

        // Restaurer vies _ R
        boolean rMaintenant =
                Input.isKeyPressed(KeyCode.R);

        if(rMaintenant && !rAvant){
            gontrand.setVies(4);
        }

        rAvant = rMaintenant;

        // Faire passer au prochain niveau _ T
        boolean tMaintenant =
                Input.isKeyPressed(KeyCode.T);

        if(tMaintenant && !tAvant){
            prochainNiveau();
        }

        tAvant = tMaintenant;

        //Changer type Projectile
        if(Input.isKeyPressed(KeyCode.Q) && !qAvant){
            typeProjectile = TypeProjectile.ETOILE;
            imageProjectileActuel = new Image("etoile.png");
        }

        if(Input.isKeyPressed(KeyCode.W) && !wAvant){
            typeProjectile = TypeProjectile.HIPPOCAMPES;
            imageProjectileActuel = new Image("hippocampe.png");
        }

        if(Input.isKeyPressed(KeyCode.E) && !eAvant){
            typeProjectile = TypeProjectile.SARDINES;
            imageProjectileActuel = new Image("sardines.png");
        }

        // Activation/désactivation affichage du champ électrique (touche F)
        boolean fMaintenant = Input.isKeyPressed(KeyCode.F);
        if (fMaintenant && !fAvant) {
            debugChamp = !debugChamp;
        }
        fAvant = fMaintenant;
    }

    public void drawDebug(GraphicsContext context){
        if(modeDebug){
            //Ligne à 20% de l'écran
            context.setStroke(Color.YELLOW);
            context.strokeLine(MainJavaFX.WIDTH*0.2,0,MainJavaFX.WIDTH*0.2,MainJavaFX.HEIGHT);
            context.setLineWidth(3);

            //Rectangles autours des poissons et projectiles
            List<ObjetDuJeu> tousLesObjets = new ArrayList<>();
            tousLesObjets.add(gontrand);
            tousLesObjets.addAll(poissonEnnemis);
            tousLesObjets.addAll(projectiles);

            for (ObjetDuJeu objet : tousLesObjets) {
                var coordonEcran = camera.coordoEcran(objet.position);
                context.strokeRect(
                        coordonEcran.getX(),
                        coordonEcran.getY(),
                        objet.getTaille().getX(),
                        objet.getTaille().getY()
                );
            }

            //Info debug
            context.setFill(Color.WHITE);
            context.setFont(Font.font(15));
            context.fillText(
                    "Poissons ennemis : " +
                            poissonEnnemis.size(),
                    20,
                    60
            );
            context.fillText(
                    "Projectiles : " +
                            projectiles.size(),
                    20,
                    80
            );
            double progression =
                    gontrand.getPosition().getX()
                            / LARGEUR_NIVEAU
                            * 100;
            context.fillText(
                    "Progression : "
                            + (int) progression
                            + "%",
                    20,
                    100
            );

        }

        // Affichage du champ électrique et de l'accélération des boîtes de sardines (touche F)
        if(debugChamp){
            //grille de vecteurs du champ à tous les 50px
            for(double x = 0; x<LARGEUR_NIVEAU; x+=50){
                for(double y = 0; y<MainJavaFX.HEIGHT; y+=50){
                    var positonMonde = new Point2D(x,y);
                    var positionEcran = camera.coordoEcran(positonMonde);

                    //Dessine seulement si le point est visible dans la fenêtre
                    if(positionEcran.getX()>=0 && positionEcran.getX() <= MainJavaFX.WIDTH){
                        Point2D force = champElectrique(poissonEnnemis, positonMonde);
                        UtilitairesDessins.dessinerVecteurForce(positionEcran,force,context);
                    }
                }
            }

            //Acceleration résultante pour chaque boite de sardines
            for(Projectile projectile: projectiles){
                if(projectile instanceof BoiteSardines boiteSardines){
                    var positionEcran = camera.coordoEcran(boiteSardines.getCentre());
                    UtilitairesDessins.dessinerVecteurForce(positionEcran,boiteSardines.acceleration,context);
                }
            }

        }

    }

    private void creerGroupEnnemi(){
        String [] choixImages = {
                "poisson1.png",
                "poisson2.png",
                "poisson3.png",
                "poisson4.png",
                "poisson5.png"
        };

        // Position aléatoire à droite de l'écran.
        double x = camera.getPositionCamera().getX()+MainJavaFX.WIDTH+rnd.nextDouble(100,300);
        double y = rnd.nextDouble(MainJavaFX.HEIGHT*0.2, MainJavaFX.HEIGHT*0.8);

        //Création d'un groupe de poisson ennemi
        int tailleGroupe = rnd.nextInt(1,6);

        for(int i = 0; i < tailleGroupe; i++){
            // Taille de l'image
            double hauteur = rnd.nextDouble(50,121);
            double largeur = hauteur*120/104;

            //Vitesse du poisson
            double vitesseX = -(100*Math.pow(numeroNiveau,0.33)+200);
            double vitesseY = rnd.nextDouble(0,100);
            if(rnd.nextBoolean()){
                vitesseY = -vitesseY;
            }

            //Création du poisson ennemi
            PoissonEnnemi poisson = new PoissonEnnemi(
                            new Point2D(vitesseX, vitesseY),
                            new Point2D(x+i*200, y+i*150),
                            new Point2D(-500, 0),
                            new Point2D(largeur, hauteur),
                            new Image(choixImages[rnd.nextInt(choixImages.length)])
            );

            poissonEnnemis.add(poisson);

        }
    }

    public void lancerProjectile() {

        switch (typeProjectile) {

            case ETOILE:
                Point2D position = gontrand.getCentre()
                        .subtract(new Point2D(36 / 2.0, 35 / 2.0));

                EtoileDeMer etoile = new EtoileDeMer(position);//car je ne l'ai pas fait dans sa classe

                projectiles.add(etoile);//créer une étoile
                break;

            case HIPPOCAMPES:
                // Créer les trois hippocampes
                ArrayList<Hippocampe> trio = Hippocampe.creerTrio(gontrand.getCentre());

                projectiles.addAll(trio);
                break;

            case SARDINES:
                // Créer une boîte de sardines
                Point2D positionSardines = gontrand.getCentre()
                        .subtract(new Point2D(35 / 2.0, 29 / 2.0));

                BoiteSardines sardines = new BoiteSardines(positionSardines);
                projectiles.add(sardines);
                break;
        }
    }

    private void changerTypeProjectile() {

        switch (typeProjectile) {

            case ETOILE:
                typeProjectile = TypeProjectile.HIPPOCAMPES;
                imageProjectileActuel = new Image("hippocampe.png");
                break;

            case HIPPOCAMPES:
                typeProjectile = TypeProjectile.SARDINES;
                imageProjectileActuel = new Image("sardines.png");
                break;

            case SARDINES:
                typeProjectile = TypeProjectile.ETOILE;
                imageProjectileActuel = new Image("etoile.png");
                break;
        }
    }

    private void verifierCollisionsProjectiles() {

        for (Projectile projectile : projectiles) {

            for (int i = 0; i < poissonEnnemis.size(); i++) {

                PoissonEnnemi poisson = poissonEnnemis.get(i);

                if (projectile.collisionneAvec(poisson)) {

                    poissonEnnemis.remove(i);
                    i--;
                }
            }
        }
    }

    public Point2D champElectrique(ArrayList<PoissonEnnemi> poissons, Point2D position) {
        Point2D champTotal = Point2D.ZERO;//commencer avec un champ nul

        // Constante de Coulomb adaptée à l'échelle en pixels du jeu (au lieu de 9e9 en mètres)
        double k = 900;
        double chargePoisson = -900;

        for (PoissonEnnemi poisson : poissons) {

            Point2D direction = position.subtract(poisson.getCentre());

            double distance = Math.max(1, direction.magnitude()); //calculer la distance entre le centre du poisson et la boîte de sardines (jamais sous 1)
            //direction.magnitude() Calcule la longueur du vecteur direction
            double module = k * Math.abs(chargePoisson) / (distance * distance);// Ei= (k|qi|)/r^2

            Point2D directionUnitaire = direction.normalize();
            Point2D champ = directionUnitaire.multiply(module);

            // Le champ est inversé parce que le poisson est négatif.
            champ = champ.multiply(-1);

            champTotal = champTotal.add(champ);
        }


        return champTotal;
    }

}

