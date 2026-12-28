import gestionChambres.*;
import gestionHotel.Hotel;
import gestionClients.*;
import gestionReservations.*;
import gestion.Donnees;
import exceptions.*;
import interfaces.IGestionnaire;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.Collection;

/**
 * Point d'entrée de l'application de gestion d'hôtel en mode console.
 *
 * Démarche pédagogique résumée dans ce programme :
 *  - Héritage      : Chambre → Suite → SuiteFamiliale ; Client (abstrait) → Standard/VIP/Entreprise.
 *  - Polymorphisme : toString() et revenuNet() redéfinis ; appel via les types parents.
 *  - Classe abstraite : Client ne peut pas être instanciée directement.
 *  - Interfaces    : ISauvegardable, IGestionnaire définissent des contrats.
 *  - Exceptions    : hiérarchie GestionException pour les erreurs métier.
 *  - Généricité    : IGestionnaire<T, ID> paramétré.
 *  - Collections   : ArrayList, HashMap pour stocker les objets.
 *  - Map           : indexation par numéro d'hôtel, identifiant client, id réservation.
 *  - Flux E/S      : ObjectOutputStream / ObjectInputStream pour la persistance.
 *  - Sérialisation : toutes les classes métier implémentent Serializable via ISauvegardable.
 */
public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static Hotel hotel;
    private static GestionClients gestionClients;
    private static GestionReservations gestionReservations;

    public static void main(String[] args) {
        try {
            hotel = new Hotel(100);
        } catch (DonneesInvalidesException e) {
            System.out.println("Erreur d'initialisation : " + e.getMessage());
            return;
        }
        gestionClients = new GestionClients();
        gestionReservations = new GestionReservations(gestionClients, hotel);

        boolean continuer = true;
        while (continuer) {
            afficherMenuPrincipal();
            int choix = lireChoix("Votre choix : ");
            switch (choix) {
                case 1 -> menuChambres();
                case 2 -> menuClients();
                case 3 -> menuReservations();
                case 4 -> menuStatistiques();
                case 5 -> menuSauvegarde();
                case 6 -> {
                    continuer = false;
                    System.out.println("Fermeture de l'application. À bientôt !");
                }
                default -> System.out.println("Choix invalide, veuillez réessayer.");
            }
        }
    }

    /* ============================ MENU PRINCIPAL ============================ */

    private static void afficherMenuPrincipal() {
        System.out.println("\n==============================================");
        System.out.println("      GESTION D'UN HÔTEL - MENU PRINCIPAL");
        System.out.println("==============================================");
        System.out.println("1. Gestion des chambres");
        System.out.println("2. Gestion des clients");
        System.out.println("3. Gestion des réservations");
        System.out.println("4. Consultation des statistiques");
        System.out.println("5. Sauvegarde et chargement des données");
        System.out.println("6. Quitter l'application");
        System.out.println("----------------------------------------------");
    }

    /* ========================= GESTION DES CHAMBRES ========================= */

    private static void menuChambres() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES CHAMBRES ---");
            System.out.println("1. Ajouter une chambre");
            System.out.println("2. Afficher toutes les chambres");
            System.out.println("3. Rechercher une chambre par numéro");
            System.out.println("4. Afficher les chambres d'une catégorie");
            System.out.println("5. Modifier une chambre");
            System.out.println("6. Supprimer une chambre");
            System.out.println("7. Nombre de suites");
            System.out.println("8. Revenu total net de l'hôtel");
            System.out.println("9. Suites plus grandes qu'une suite donnée (hors familiales)");
            System.out.println("0. Retour");
            System.out.print("Votre choix : ");
            int c = lireChoix();
            switch (c) {
                case 1 -> ajouterChambre();
                case 2 -> hotel.afficherToutesLesChambres();
                case 3 -> rechercherChambre();
                case 4 -> chambresParCategorie();
                case 5 -> modifierChambre();
                case 6 -> supprimerChambre();
                case 7 -> System.out.println("Nombre de suites : " + hotel.nbSuites());
                case 8 -> System.out.printf("Revenu total net : %.2f €%n", hotel.revenuTotalNet());
                case 9 -> suitesSuperieures();
                case 0 -> retour = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void ajouterChambre() {
        try {
            System.out.println("Type de chambre : 1. Chambre | 2. Suite | 3. Suite Familiale");
            int t = lireChoix("Choix : ");
            String numero = lireChaine("Numéro : ");
            int etage = lireEntier("Étage : ");
            String categorie = lireChaine("Catégorie : ");
            double prixNuit = lireDouble("Prix par nuit (€) : ");
            double fraisMenage = lireDouble("Frais de ménage (€) : ");

            Chambre chambre;
            if (t == 1) {
                chambre = new Chambre(numero, etage, categorie, prixNuit, fraisMenage);
            } else if (t == 2) {
                double superficie = lireDouble("Superficie (m²) : ");
                double supplement = lireDouble("Supplément service / nuit (€) : ");
                chambre = new Suite(numero, etage, categorie, prixNuit, fraisMenage, superficie, supplement);
            } else if (t == 3) {
                double superficie = lireDouble("Superficie (m²) : ");
                double supplement = lireDouble("Supplément service / nuit (€) : ");
                int nbLits = lireEntier("Nombre de lits : ");
                chambre = new SuiteFamiliale(numero, etage, categorie, prixNuit, fraisMenage,
                        superficie, supplement, nbLits);
            } else {
                System.out.println("Type invalide.");
                return;
            }
            hotel.ajouterChambre(chambre);
            System.out.println("Chambre ajoutée avec succès.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void rechercherChambre() {
        String numero = lireChaine("Numéro de la chambre : ");
        Chambre c = hotel.rechercherChambre(numero);
        if (c == null) {
            System.out.println("Chambre introuvable.");
        } else {
            System.out.println(c);
        }
    }

    private static void chambresParCategorie() {
        String categorie = lireChaine("Catégorie : ");
        List<Chambre> liste = hotel.chambresParCategorie(categorie);
        if (liste.isEmpty()) {
            System.out.println("Aucune chambre de cette catégorie.");
        } else {
            for (Chambre c : liste) System.out.println(c);
        }
    }

    private static void modifierChambre() {
        try {
            String numero = lireChaine("Numéro de la chambre à modifier : ");
            Chambre ancienne = hotel.rechercherChambre(numero);
            if (ancienne == null) {
                System.out.println("Chambre introuvable.");
                return;
            }
            System.out.println("Actuelle : " + ancienne);
            String nouveauNumero = lireChaine("Nouveau numéro : ");
            int etage = lireEntier("Nouvel étage : ");
            String categorie = lireChaine("Nouvelle catégorie : ");
            double prixNuit = lireDouble("Nouveau prix/nuit : ");
            double fraisMenage = lireDouble("Nouveaux frais de ménage : ");

            Chambre nouvelle;
            if (ancienne instanceof SuiteFamiliale) {
                double superficie = lireDouble("Nouvelle superficie : ");
                double supplement = lireDouble("Nouveau supplément : ");
                int nbLits = lireEntier("Nouveau nombre de lits : ");
                nouvelle = new SuiteFamiliale(nouveauNumero, etage, categorie, prixNuit, fraisMenage,
                        superficie, supplement, nbLits);
            } else if (ancienne instanceof Suite) {
                double superficie = lireDouble("Nouvelle superficie : ");
                double supplement = lireDouble("Nouveau supplément : ");
                nouvelle = new Suite(nouveauNumero, etage, categorie, prixNuit, fraisMenage, superficie, supplement);
            } else {
                nouvelle = new Chambre(nouveauNumero, etage, categorie, prixNuit, fraisMenage);
            }
            hotel.modifierChambre(numero, nouvelle);
            System.out.println("Chambre modifiée.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void supprimerChambre() {
        try {
            String numero = lireChaine("Numéro de la chambre à supprimer : ");
            if (hotel.rechercherChambre(numero) == null) {
                System.out.println("Chambre introuvable.");
                return;
            }
            // Contrainte liée aux réservations : la chambre ne doit pas avoir de réservation active
            List<Reservation> resActives = new ArrayList<>();
            for (Reservation r : gestionReservations.reservationsDeChambre(numero)) {
                if (!r.isAnnulee()) resActives.add(r);
            }
            if (!resActives.isEmpty()) {
                System.out.println("Suppression impossible : " + resActives.size()
                        + " réservation(s) active(s) sur cette chambre.");
                return;
            }
            hotel.supprimerChambre(numero);
            System.out.println("Chambre supprimée.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void suitesSuperieures() {
        String numero = lireChaine("Numéro de la suite de référence : ");
        Chambre ref = hotel.rechercherChambre(numero);
        if (!(ref instanceof Suite)) {
            System.out.println("La chambre de référence n'est pas une suite.");
            return;
        }
        List<Suite> liste = hotel.suitesSuperieures((Suite) ref);
        if (liste.isEmpty()) {
            System.out.println("Aucune suite (hors familiale) plus grande.");
        } else {
            for (Suite s : liste) System.out.println(s);
        }
    }

    /* ============================ GESTION DES CLIENTS ============================ */

    private static void menuClients() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES CLIENTS ---");
            System.out.println("1. Ajouter un client");
            System.out.println("2. Afficher tous les clients");
            System.out.println("3. Rechercher un client par identifiant");
            System.out.println("4. Afficher les détails d'un client");
            System.out.println("5. Modifier un client");
            System.out.println("6. Supprimer un client");
            System.out.println("7. Historique des réservations d'un client");
            System.out.println("0. Retour");
            System.out.print("Votre choix : ");
            int c = lireChoix();
            switch (c) {
                case 1 -> ajouterClient();
                case 2 -> gestionClients.afficherTous();
                case 3 -> rechercherClient();
                case 4 -> detailsClient();
                case 5 -> modifierClient();
                case 6 -> supprimerClient();
                case 7 -> historiqueClient();
                case 0 -> retour = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void ajouterClient() {
        try {
            System.out.println("Type : 1. Standard | 2. VIP | 3. Entreprise");
            int t = lireChoix("Choix : ");
            String id = lireChaine("Identifiant : ");
            String nom = lireChaine("Nom : ");
            String prenom = lireChaine("Prénom : ");
            String email = lireChaine("Email : ");

            Client c;
            if (t == 1) {
                c = new ClientStandard(id, nom, prenom, email);
            } else if (t == 2) {
                c = new ClientVIP(id, nom, prenom, email);
            } else if (t == 3) {
                String entreprise = lireChaine("Nom de l'entreprise : ");
                c = new ClientEntreprise(id, nom, prenom, email, entreprise);
            } else {
                System.out.println("Type invalide.");
                return;
            }
            gestionClients.ajouter(c);
            System.out.println("Client ajouté avec succès.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void rechercherClient() {
        try {
            String id = lireChaine("Identifiant du client : ");
            Client c = gestionClients.rechercher(id);
            System.out.println(c);
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void detailsClient() {
        try {
            String id = lireChaine("Identifiant du client : ");
            Client c = gestionClients.rechercher(id);
            System.out.println("\n=== Détails du client ===");
            System.out.println("Identifiant : " + c.getIdentifiant());
            System.out.println("Nom complet : " + c.getNomComplet());
            System.out.println("Type : " + c.getType());
            System.out.println("Email : " + c.getEmail());
            System.out.println("Réduction : " + c.getReduction() + "%");
            System.out.println("Nombre de réservations : " + c.getNbReservations());
            c.afficherHistorique();
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void modifierClient() {
        try {
            String id = lireChaine("Identifiant du client à modifier : ");
            Client ancienne = gestionClients.rechercher(id);
            String nom = lireChaine("Nouveau nom : ");
            String prenom = lireChaine("Nouveau prénom : ");
            String email = lireChaine("Nouvel email : ");
            Client nouvelle;
            if (ancienne instanceof ClientEntreprise) {
                String entreprise = lireChaine("Nouvelle entreprise : ");
                nouvelle = new ClientEntreprise(id, nom, prenom, email, entreprise);
            } else if (ancienne instanceof ClientVIP) {
                nouvelle = new ClientVIP(id, nom, prenom, email);
            } else {
                nouvelle = new ClientStandard(id, nom, prenom, email);
            }
            gestionClients.modifier(nouvelle);
            System.out.println("Client modifié.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void supprimerClient() {
        try {
            String id = lireChaine("Identifiant du client à supprimer : ");
            Client c = gestionClients.rechercher(id);
            if (c.getNbReservations() > 0) {
                System.out.println("Suppression impossible : le client possède " + c.getNbReservations()
                        + " réservation(s) dans l'historique.");
                return;
            }
            gestionClients.supprimer(id);
            System.out.println("Client supprimé.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void historiqueClient() {
        try {
            String id = lireChaine("Identifiant du client : ");
            Client c = gestionClients.rechercher(id);
            c.afficherHistorique();
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /* ======================== GESTION DES RÉSERVATIONS ======================== */

    private static void menuReservations() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- GESTION DES RÉSERVATIONS ---");
            System.out.println("1. Créer une réservation");
            System.out.println("2. Rechercher une réservation par identifiant");
            System.out.println("3. Afficher toutes les réservations");
            System.out.println("4. Réservations d'un client");
            System.out.println("5. Réservations d'une chambre");
            System.out.println("6. Modifier une réservation");
            System.out.println("7. Annuler une réservation");
            System.out.println("8. Détails d'une réservation");
            System.out.println("9. Chambres disponibles pour une période");
            System.out.println("10. Montant total d'une réservation");
            System.out.println("0. Retour");
            System.out.print("Votre choix : ");
            int c = lireChoix();
            switch (c) {
                case 1 -> creerReservation();
                case 2 -> rechercherReservation();
                case 3 -> afficherReservations();
                case 4 -> reservationsDunClient();
                case 5 -> reservationsDuneChambre();
                case 6 -> modifierReservation();
                case 7 -> annulerReservation();
                case 8 -> detailsReservation();
                case 9 -> chambresDisponibles();
                case 10 -> montantReservation();
                case 0 -> retour = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void creerReservation() {
        try {
            String id = lireChaine("Identifiant réservation : ");
            String idClient = lireChaine("Identifiant client : ");
            String numeroChambre = lireChaine("Numéro chambre : ");
            LocalDate debut = lireDate("Date début (dd/MM/yyyy) : ");
            LocalDate fin = lireDate("Date fin (dd/MM/yyyy) : ");
            Reservation r = gestionReservations.creerReservation(id, idClient, numeroChambre, debut, fin);
            System.out.println("Réservation créée. Montant : " + r.getMontant() + " €");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void rechercherReservation() {
        try {
            String id = lireChaine("Identifiant réservation : ");
            System.out.println(gestionReservations.rechercher(id));
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void afficherReservations() {
        List<Reservation> liste = gestionReservations.listerTous();
        if (liste.isEmpty()) {
            System.out.println("Aucune réservation.");
        } else {
            for (Reservation r : liste) System.out.println(r);
        }
    }

    private static void reservationsDunClient() {
        String id = lireChaine("Identifiant client : ");
        List<Reservation> liste = gestionReservations.reservationsDuClient(id);
        if (liste.isEmpty()) System.out.println("Aucune réservation pour ce client.");
        else liste.forEach(System.out::println);
    }

    private static void reservationsDuneChambre() {
        String numero = lireChaine("Numéro chambre : ");
        List<Reservation> liste = gestionReservations.reservationsDeChambre(numero);
        if (liste.isEmpty()) System.out.println("Aucune réservation pour cette chambre.");
        else liste.forEach(System.out::println);
    }

    private static void modifierReservation() {
        try {
            String id = lireChaine("Identifiant réservation à modifier : ");
            Reservation ancienne = gestionReservations.rechercher(id);
            String idClient = lireChaine("Nouveau client : ");
            String numeroChambre = lireChaine("Nouvelle chambre : ");
            LocalDate debut = lireDate("Nouvelle date début : ");
            LocalDate fin = lireDate("Nouvelle date fin : ");
            Client client = gestionClients.rechercher(idClient);
            Chambre chambre = hotel.rechercherChambre(numeroChambre);
            if (chambre == null) throw new ChambreInexistanteException(numeroChambre);
            Reservation modifiee = new Reservation(id, client, chambre, debut, fin);
            gestionReservations.modifier(modifiee);
            System.out.println("Réservation modifiée.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void annulerReservation() {
        try {
            String id = lireChaine("Identifiant réservation à annuler : ");
            gestionReservations.annuler(id);
            System.out.println("Réservation annulée.");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void detailsReservation() {
        try {
            String id = lireChaine("Identifiant réservation : ");
            Reservation r = gestionReservations.rechercher(id);
            System.out.println("\n=== Détails de la réservation ===");
            System.out.println(r);
            System.out.println("Date de création : " + r.getDateCreation());
            System.out.println("Nombre de nuits : " + r.getNbNuits());
            System.out.println("Montant : " + r.getMontant() + " €");
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void chambresDisponibles() {
        LocalDate debut = lireDate("Date début (dd/MM/yyyy) : ");
        LocalDate fin = lireDate("Date fin (dd/MM/yyyy) : ");
        List<Chambre> dispo = gestionReservations.chambresDisponibles(debut, fin);
        if (dispo.isEmpty()) {
            System.out.println("Aucune chambre disponible pour cette période.");
        } else {
            for (Chambre c : dispo) System.out.println(c);
        }
    }

    private static void montantReservation() {
        try {
            String id = lireChaine("Identifiant réservation : ");
            Reservation r = gestionReservations.rechercher(id);
            System.out.printf("Montant de la réservation %s : %.2f €%n", id, r.getMontant());
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /* ============================= STATISTIQUES ============================= */

    private static void menuStatistiques() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- STATISTIQUES DE L'HÔTEL ---");
            System.out.println("1. Nombre total de chambres");
            System.out.println("2. Nombre de suites et suites familiales");
            System.out.println("3. Revenu net total de l'hôtel");
            System.out.println("4. Nombre de clients enregistrés");
            System.out.println("5. Nombre total de réservations");
            System.out.println("6. Statistiques des réservations");
            System.out.println("7. Taux d'occupation approximatif");
            System.out.println("0. Retour");
            System.out.print("Votre choix : ");
            int c = lireChoix();
            switch (c) {
                case 1 -> System.out.println("Total chambres : " + hotel.getNbChambres()
                        + " / capacité " + hotel.getCapacite());
                case 2 -> System.out.println("Suites : " + hotel.nbSuites()
                        + " | Suites familiales : " + hotel.nbSuitesFamiliales());
                case 3 -> System.out.printf("Revenu net total : %.2f €%n", hotel.revenuTotalNet());
                case 4 -> System.out.println("Clients enregistrés : " + gestionClients.getNbClients());
                case 5 -> System.out.println("Total réservations : " + gestionReservations.getNbReservations());
                case 6 -> statistiquesReservations();
                case 7 -> tauxOccupation();
                case 0 -> retour = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void statistiquesReservations() {
        List<Reservation> liste = gestionReservations.listerTous();
        long actives = liste.stream().filter(r -> !r.isAnnulee()).count();
        long annulees = liste.stream().filter(Reservation::isAnnulee).count();
        System.out.println("Réservations totales : " + liste.size());
        System.out.println("Actives : " + actives + " | Annulées : " + annulees);
        System.out.printf("Montant total des réservations actives : %.2f €%n",
                gestionReservations.montantTotalReservationsActives());
    }

    private static void tauxOccupation() {
        int total = hotel.getCapacite();
        Set<String> occupeesSet = new HashSet<>();
        for (Reservation r : gestionReservations.listerTous()) {
            if (!r.isAnnulee()) occupeesSet.add(r.getChambre().getNumero());
        }
        System.out.println("Chambres avec au moins une réservation active : " + occupeesSet.size());
        if (total > 0) {
            System.out.printf("Taux d'occupation approximatif : %.1f%%%n",
                    (double) occupeesSet.size() / total * 100);
        }
    }

    /* ====================== SAUVEGARDE / CHARGEMENT ========================= */

    private static void menuSauvegarde() {
        boolean retour = false;
        while (!retour) {
            System.out.println("\n--- SAUVEGARDE ET CHARGEMENT ---");
            System.out.println("1. Sauvegarder les données");
            System.out.println("2. Charger les données");
            System.out.println("0. Retour");
            System.out.print("Votre choix : ");
            int c = lireChoix();
            switch (c) {
                case 1 -> sauvegarder();
                case 2 -> charger();
                case 0 -> retour = true;
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private static void sauvegarder() {
        try {
            Donnees.sauvegarder(hotel, gestionClients, gestionReservations);
            System.out.println("Données sauvegardées avec succès dans " + Donnees.FICHIER);
        } catch (GestionException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void charger() {
        try {
            Object[] donnees = Donnees.charger();
            hotel = (Hotel) donnees[0];
            gestionClients = (GestionClients) donnees[1];
            gestionReservations = (GestionReservations) donnees[2];
            // Rétablir les liens entre gestionnaires et hôtel après désérialisation
            gestionReservations.setHotel(hotel);
            gestionReservations.setGestionClients(gestionClients);
            System.out.println("Données chargées avec succès.");
        } catch (GestionException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /* ============================ UTILITAIRES SAISIE ============================ */

    private static int lireChoix() {
        while (true) {
            try {
                return Integer.parseInt(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Veuillez entrer un nombre valide : ");
            }
        }
    }

    private static int lireChoix(String invite) {
        System.out.print(invite);
        return lireChoix();
    }

    private static String lireChaine(String invite) {
        System.out.print(invite);
        String s = SC.nextLine();
        return s == null ? "" : s.trim();
    }

    private static int lireEntier(String invite) {
        while (true) {
            try {
                return Integer.parseInt(lireChaine(invite));
            } catch (NumberFormatException e) {
                System.out.print("Veuillez entrer un entier valide : ");
            }
        }
    }

    private static double lireDouble(String invite) {
        while (true) {
            try {
                return Double.parseDouble(lireChaine(invite).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.print("Veuillez entrer un nombre valide : ");
            }
        }
    }

    private static LocalDate lireDate(String invite) {
        while (true) {
            try {
                return LocalDate.parse(lireChaine(invite), DF);
            } catch (DateTimeParseException e) {
                System.out.print("Format invalide (dd/MM/yyyy). Réessayez : ");
            }
        }
    }
}
