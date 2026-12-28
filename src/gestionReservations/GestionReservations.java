package gestionReservations;

import gestionChambres.Chambre;
import gestionHotel.Hotel;
import gestionClients.Client;
import gestionClients.GestionClients;
import exceptions.*;
import interfaces.IGestionnaire;

import java.time.LocalDate;
import java.util.*;
import java.io.Serializable;

/**
 * Gère l'ensemble des réservations de l'hôtel.
 *
 * Démarche pédagogique :
 *  - Map : réservations indexées par identifiant, plus deux Map d'index inverse
 *    (par client, par chambre) pour répondre efficacement aux recherches.
 *  - Implémente IGestionnaire<Reservation, String> (interface générique).
 *  - Règles de gestion : dates cohérentes, client et chambre existants,
 *    pas de chevauchement de périodes sur une même chambre, calcul du montant.
 *  - Serializable.
 */
public class GestionReservations implements IGestionnaire<Reservation, String>, Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, Reservation> reservations;            // id → réservation
    private Map<String, List<Reservation>> reservationsParClient; // idClient → liste
    private Map<String, List<Reservation>> reservationsParChambre; // numéro → liste

    private GestionClients gestionClients;
    private Hotel hotel;

    public GestionReservations(GestionClients gestionClients, Hotel hotel) {
        this.reservations = new HashMap<>();
        this.reservationsParClient = new HashMap<>();
        this.reservationsParChambre = new HashMap<>();
        this.gestionClients = gestionClients;
        this.hotel = hotel;
    }

    public void setGestionClients(GestionClients gestionClients) {
        this.gestionClients = gestionClients;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    /**
     * Vérifie qu'aucune réservation active de la chambre ne chevauche la période.
     * chevauchement <=> !(fin <= debutAutre || debut >= finAutre)
     */
    private boolean chambreDisponible(Chambre chambre, LocalDate debut, LocalDate fin,
                                      Reservation exclue) {
        List<Reservation> liste = reservationsParChambre.get(chambre.getNumero());
        if (liste == null) return true;
        for (Reservation r : liste) {
            if (r.isAnnulee() || (exclue != null && r.equals(exclue))) continue;
            if (!(fin.isBefore(r.getDateDebut()) || debut.isAfter(r.getDateFin()))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void ajouter(Reservation r) throws Exception {
        if (r == null) throw new DonneesInvalidesException("La réservation ne peut pas être nulle.");
        if (!gestionClients.existe(r.getClient().getIdentifiant())) {
            throw new DonneesInvalidesException("Le client associé n'existe pas.");
        }
        if (hotel.rechercherChambre(r.getChambre().getNumero()) == null) {
            throw new DonneesInvalidesException("La chambre concernée n'existe pas.");
        }
        if (!chambreDisponible(r.getChambre(), r.getDateDebut(), r.getDateFin(), null)) {
            throw new ReservationConflitException(r.getChambre().getNumero());
        }
        if (reservations.containsKey(r.getIdReservation())) {
            throw new DonneesInvalidesException("Une réservation avec cet identifiant existe déjà.");
        }

        r.getChambre().ajouterNuits((int) r.getNbNuits());
        reservations.put(r.getIdReservation(), r);
        reservationsParClient.computeIfAbsent(r.getClient().getIdentifiant(), k -> new ArrayList<>()).add(r);
        reservationsParChambre.computeIfAbsent(r.getChambre().getNumero(), k -> new ArrayList<>()).add(r);
    }

    /**
     * Crée une réservation complète après validation (client et chambre existants,
     * disponibilité de la chambre).
     */
    public Reservation creerReservation(String idReservation, String idClient,
                                        String numeroChambre, LocalDate debut, LocalDate fin)
            throws Exception {
        Client client = gestionClients.rechercher(idClient);
        Chambre chambre = hotel.rechercherChambre(numeroChambre);
        if (chambre == null) throw new ChambreInexistanteException(numeroChambre);
        Reservation r = new Reservation(idReservation, client, chambre, debut, fin);
        ajouter(r);
        return r;
    }

    @Override
    public Reservation rechercher(String idReservation) throws Exception {
        Reservation r = reservations.get(idReservation);
        if (r == null) throw new ReservationInexistanteException(idReservation);
        return r;
    }

    @Override
    public void modifier(Reservation r) throws Exception {
        if (r == null) throw new DonneesInvalidesException("La réservation ne peut pas être nulle.");
        if (!reservations.containsKey(r.getIdReservation())) {
            throw new ReservationInexistanteException(r.getIdReservation());
        }
        Reservation ancienne = reservations.get(r.getIdReservation());
        // Libère l'ancien créneau avant de tester le nouveau
        annulerInterne(ancienne);
        if (!chambreDisponible(r.getChambre(), r.getDateDebut(), r.getDateFin(), r)) {
            // Restaure l'ancien créneau car le nouveau est indisponible
            ajouter(ancienne);
            throw new ReservationConflitException(r.getChambre().getNumero());
        }
        r.recalculerMontant();
        reservations.put(r.getIdReservation(), r);
        reservationsParClient.computeIfAbsent(r.getClient().getIdentifiant(), k -> new ArrayList<>()).add(r);
        reservationsParChambre.computeIfAbsent(r.getChambre().getNumero(), k -> new ArrayList<>()).add(r);
    }

    private void annulerInterne(Reservation r) {
        r.getChambre().ajouterNuits(-(int) r.getNbNuits());
        r.setAnnulee(true);
        List<Reservation> lc = reservationsParClient.get(r.getClient().getIdentifiant());
        if (lc != null) lc.remove(r);
        List<Reservation> lch = reservationsParChambre.get(r.getChambre().getNumero());
        if (lch != null) lch.remove(r);
    }

    @Override
    public void supprimer(String idReservation) throws Exception {
        annuler(idReservation);
    }

    /**
     * Annule une réservation et libère la chambre pour la période concernée.
     */
    public void annuler(String idReservation) throws Exception {
        Reservation r = rechercher(idReservation);
        if (r.isAnnulee()) {
            throw new DonneesInvalidesException("La réservation est déjà annulée.");
        }
        annulerInterne(r);
        reservations.remove(idReservation);
    }

    @Override
    public boolean existe(String idReservation) {
        return reservations.containsKey(idReservation);
    }

    @Override
    public List<Reservation> listerTous() {
        return new ArrayList<>(reservations.values());
    }

    public List<Reservation> reservationsDuClient(String idClient) {
        List<Reservation> liste = reservationsParClient.get(idClient);
        return liste == null ? new ArrayList<>() : new ArrayList<>(liste);
    }

    public List<Reservation> reservationsDeChambre(String numeroChambre) {
        List<Reservation> liste = reservationsParChambre.get(numeroChambre);
        return liste == null ? new ArrayList<>() : new ArrayList<>(liste);
    }

    /**
     * Recherche les chambres disponibles pour une période donnée.
     */
    public List<Chambre> chambresDisponibles(LocalDate debut, LocalDate fin) {
        List<Chambre> disponibles = new ArrayList<>();
        if (hotel == null || debut == null || fin == null) return disponibles;
        for (Chambre c : hotel.getToutesChambres()) {
            if (chambreDisponible(c, debut, fin, null)) {
                disponibles.add(c);
            }
        }
        return disponibles;
    }

    public int getNbReservations() {
        return reservations.size();
    }

    public double montantTotalReservationsActives() {
        double total = 0;
        for (Reservation r : reservations.values()) {
            if (!r.isAnnulee()) total += r.getMontant();
        }
        return total;
    }
}
