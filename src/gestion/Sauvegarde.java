package gestion;

import gestionHotel.Hotel;
import gestionClients.GestionClients;
import gestionReservations.GestionReservations;
import java.io.Serializable;

/**
 * Conteneur unique de toutes les données de l'application, sérialisé en un seul
 * objet afin de préserver le graphe d'objets (références entre hôtel, clients
 * et réservations) lors de la sauvegarde et du chargement.
 *
 * Démarche pédagogique : sérialisation/désérialisation (flux ObjectOutputStream/
 * ObjectInputStream) pour la persistance des données entre deux exécutions.
 */
public class Sauvegarde implements Serializable {
    private static final long serialVersionUID = 1L;

    private Hotel hotel;
    private GestionClients gestionClients;
    private GestionReservations gestionReservations;

    public Sauvegarde(Hotel hotel, GestionClients gestionClients, GestionReservations gestionReservations) {
        this.hotel = hotel;
        this.gestionClients = gestionClients;
        this.gestionReservations = gestionReservations;
    }

    public Hotel getHotel() { return hotel; }
    public GestionClients getGestionClients() { return gestionClients; }
    public GestionReservations getGestionReservations() { return gestionReservations; }

    public void setHotel(Hotel hotel) { this.hotel = hotel; }
    public void setGestionClients(GestionClients gestionClients) { this.gestionClients = gestionClients; }
    public void setGestionReservations(GestionReservations gestionReservations) { this.gestionReservations = gestionReservations; }
}
