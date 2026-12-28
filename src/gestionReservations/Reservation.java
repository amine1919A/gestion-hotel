package gestionReservations;

import gestionChambres.Chambre;
import gestionChambres.Suite;
import gestionChambres.SuiteFamiliale;
import gestionClients.Client;
import exceptions.DonneesInvalidesException;
import interfaces.ISauvegardable;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.io.Serializable;

/**
 * Représente une réservation liée à un client et une chambre.
 *
 * Démarche pédagogique :
 *  - Polymorphisme : le calcul du montant distingue Chambre, Suite et SuiteFamiliale
 *    via instanceof pour appliquer les suppléments appropriés.
 *  - Implémente ISauvegardable (interface) et Serializable.
 */
public class Reservation implements ISauvegardable, Serializable {
    private static final long serialVersionUID = 1L;

    private String idReservation;   // unique
    private Client client;
    private Chambre chambre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDate dateCreation;
    private boolean annulee;
    private double montant;         // montant total calculé

    public Reservation(String idReservation, Client client, Chambre chambre,
                       LocalDate dateDebut, LocalDate dateFin)
            throws DonneesInvalidesException {
        if (idReservation == null || idReservation.trim().isEmpty()) {
            throw new DonneesInvalidesException("L'identifiant de réservation est obligatoire.");
        }
        if (client == null) {
            throw new DonneesInvalidesException("Une réservation doit être associée à un client existant.");
        }
        if (chambre == null) {
            throw new DonneesInvalidesException("Une réservation doit concerner une chambre existante.");
        }
        if (dateDebut == null || dateFin == null) {
            throw new DonneesInvalidesException("Les dates de réservation doivent être renseignées.");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new DonneesInvalidesException("La date de fin doit être postérieure à la date de début.");
        }

        this.idReservation = idReservation.trim();
        this.client = client;
        this.chambre = chambre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.dateCreation = LocalDate.now();
        this.annulee = false;
        this.montant = calculerMontant();
    }

    public String getIdReservation() { return idReservation; }
    public void setIdReservation(String idReservation) { this.idReservation = idReservation; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Chambre getChambre() { return chambre; }
    public void setChambre(Chambre chambre) { this.chambre = chambre; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public LocalDate getDateCreation() { return dateCreation; }

    public boolean isAnnulee() { return annulee; }
    public void setAnnulee(boolean annulee) { this.annulee = annulee; }

    public double getMontant() { return montant; }

    /**
     * Nombre de nuits du séjour.
     */
    public long getNbNuits() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    /**
     * Calcule le montant total selon la durée et les caractéristiques tarifaires
     * de la chambre, en appliquant la réduction du client.
     */
    public double calculerMontant() {
        long nbNuits = getNbNuits();
        double base = nbNuits * chambre.getPrixNuit();
        double supplements = 0;

        if (chambre instanceof Suite) {
            Suite s = (Suite) chambre;
            supplements += s.getSupplement() * nbNuits;
            if (chambre instanceof SuiteFamiliale) {
                supplements += ((SuiteFamiliale) chambre).getNbLits()
                        * SuiteFamiliale.SupplementParLit * nbNuits;
            }
        }

        double brut = base + supplements;
        double reduction = client.getReduction();
        return brut * (1 - reduction / 100.0);
    }

    public void recalculerMontant() {
        this.montant = calculerMontant();
    }

    @Override
    public String toString() {
        return String.format("[Réservation] id=%s | client=%s (%s) | chambre=%s | %s → %s | %d nuit(s) | montant=%.2f € | %s",
                idReservation, client.getPrenom(), client.getNom(), chambre.getNumero(),
                dateDebut, dateFin, getNbNuits(), montant,
                annulee ? "ANNULÉE" : "active");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation)) return false;
        Reservation r = (Reservation) o;
        return idReservation != null && idReservation.equals(r.idReservation);
    }

    @Override
    public int hashCode() {
        return idReservation == null ? 0 : idReservation.hashCode();
    }

    @Override
    public String getId() {
        return idReservation;
    }
}
