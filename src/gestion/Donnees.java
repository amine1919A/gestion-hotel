package gestion;

import gestionHotel.Hotel;
import gestionClients.GestionClients;
import gestionReservations.GestionReservations;
import exceptions.GestionException;

import java.io.*;

/**
 * Utilitaire de sauvegarde et chargement des données par sérialisation Java.
 *
 * Démarche pédagogique : les flux d'entrée/sortie (ObjectOutputStream /
 * ObjectInputStream) et la sérialisation/désérialisation pour conserver les
 * données entre deux exécutions de l'application.
 */
public class Donnees {
    public static final String REPERTOIRE = "data";
    public static final String FICHIER = REPERTOIRE + "/sauvegarde.ser";

    /**
     * Sauvegarde l'état complet de l'application dans un fichier.
     */
    public static void sauvegarder(Hotel hotel, GestionClients gestionClients,
                                   GestionReservations gestionReservations) throws GestionException {
        try {
            new File(REPERTOIRE).mkdirs();
            Sauvegarde s = new Sauvegarde(hotel, gestionClients, gestionReservations);
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FICHIER))) {
                oos.writeObject(s);
            }
        } catch (IOException e) {
            throw new GestionException("Erreur lors de la sauvegarde : " + e.getMessage());
        }
    }

    /**
     * Charge l'état complet de l'application depuis le fichier.
     * Renvoie un tableau {hotel, gestionClients, gestionReservations}.
     */
    public static Object[] charger() throws GestionException {
        File f = new File(FICHIER);
        if (!f.exists()) {
            throw new GestionException("Aucun fichier de sauvegarde trouvé.");
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FICHIER))) {
            Sauvegarde s = (Sauvegarde) ois.readObject();
            // Rétablit les références croisées entre gestionnaires et hôtel
            s.getGestionReservations().setHotel(s.getHotel());
            s.getGestionReservations().setGestionClients(s.getGestionClients());
            return new Object[]{s.getHotel(), s.getGestionClients(), s.getGestionReservations()};
        } catch (IOException | ClassNotFoundException e) {
            throw new GestionException("Erreur lors du chargement : " + e.getMessage());
        }
    }

    public static boolean existeSauvegarde() {
        return new File(FICHIER).exists();
    }
}
