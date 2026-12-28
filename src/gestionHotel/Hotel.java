package gestionHotel;

import gestionChambres.Chambre;
import gestionChambres.Suite;
import gestionChambres.SuiteFamiliale;
import exceptions.*;

import java.util.*;
import java.util.Collection;
import java.io.Serializable;
import interfaces.ISauvegardable;

/**
 * Représente l'hôtel et gère l'ensemble de ses chambres.
 *
 * Démarche pédagogique :
 *  - Collections & Map : les chambres sont stockées dans une HashMap indexée par numéro
 *    pour garantir l'unicité et permettre un accès rapide.
 *  - Polymorphisme : la Map stocke des Chambres mais peut contenir des Suites et
 *    SuiteFamiliales ; revenuNet() est appelé de façon polymorphique.
 *  - Implémente ISauvegardable (interface) et Serializable.
 */
public class Hotel implements ISauvegardable, Serializable {
    private static final long serialVersionUID = 1L;

    private int capacite;                 // nombre maximal de chambres
    private Map<String, Chambre> chambres; // ensemble des chambres (clé = numéro)
    private int nbChambres;               // nombre de chambres présentes

    public Hotel(int capacite) throws DonneesInvalidesException {
        if (capacite <= 0) {
            throw new DonneesInvalidesException("La capacité de l'hôtel doit être positive.");
        }
        this.capacite = capacite;
        this.chambres = new HashMap<>();
        this.nbChambres = 0;
    }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public int getNbChambres() { return nbChambres; }

    /**
     * Retourne toutes les chambres de l'hôtel (utile pour la recherche de disponibilités).
     */
    public Collection<Chambre> getToutesChambres() {
        return new ArrayList<>(chambres.values());
    }

    /**
     * Ajoute une chambre en vérifiant l'unicité du numéro et la capacité maximale.
     */
    public void ajouterChambre(Chambre c) throws Exception {
        if (c == null) throw new DonneesInvalidesException("La chambre ne peut pas être nulle.");
        if (chambres.containsKey(c.getNumero())) {
            throw new ChambreExisteException(c.getNumero());
        }
        if (nbChambres >= capacite) {
            throw new CapaciteDepasseeException(capacite);
        }
        chambres.put(c.getNumero(), c);
        nbChambres++;
    }

    /**
     * Affiche les caractéristiques de toutes les chambres.
     */
    public void afficherToutesLesChambres() {
        if (chambres.isEmpty()) {
            System.out.println("Aucune chambre dans l'hôtel.");
            return;
        }
        for (Chambre c : chambres.values()) {
            System.out.println(c);
        }
    }

    /**
     * Retourne le nombre de suites (Suite et SuiteFamiliale) présentes.
     */
    public int nbSuites() {
        int count = 0;
        for (Chambre c : chambres.values()) {
            if (c instanceof Suite) count++;
        }
        return count;
    }

    /**
     * Retourne le nombre de suites familiales.
     */
    public int nbSuitesFamiliales() {
        int count = 0;
        for (Chambre c : chambres.values()) {
            if (c instanceof SuiteFamiliale) count++;
        }
        return count;
    }

    /**
     * Calcule le revenu total net de toutes les chambres (polymorphisme).
     */
    public double revenuTotalNet() {
        double total = 0;
        for (Chambre c : chambres.values()) {
            total += c.revenuNet();
        }
        return total;
    }

    /**
     * Retourne les chambres appartenant à une catégorie donnée.
     */
    public List<Chambre> chambresParCategorie(String categorie) {
        List<Chambre> resultat = new ArrayList<>();
        if (categorie == null) return resultat;
        for (Chambre c : chambres.values()) {
            if (c.getCategorie().equalsIgnoreCase(categorie)) {
                resultat.add(c);
            }
        }
        return resultat;
    }

    /**
     * Recherche une chambre à partir de son numéro.
     */
    public Chambre rechercherChambre(String numero) {
        return chambres.get(numero);
    }

    /**
     * Retourne les suites (hors suites familiales) dont la superficie est supérieure
     * à celle d'une suite donnée.
     */
    public List<Suite> suitesSuperieures(Suite reference) {
        List<Suite> resultat = new ArrayList<>();
        if (reference == null) return resultat;
        for (Chambre c : chambres.values()) {
            if (c instanceof Suite && !(c instanceof SuiteFamiliale)) {
                Suite s = (Suite) c;
                if (s.getSuperficie() > reference.getSuperficie()) {
                    resultat.add(s);
                }
            }
        }
        return resultat;
    }

    /**
     * Modifie les caractéristiques d'une chambre existante (même numéro).
     */
    public void modifierChambre(String numero, Chambre nouvelle) throws Exception {
        if (!chambres.containsKey(numero)) {
            throw new ChambreInexistanteException(numero);
        }
        if (nouvelle == null) throw new DonneesInvalidesException("La chambre ne peut pas être nulle.");
        if (!nouvelle.getNumero().equals(numero) && chambres.containsKey(nouvelle.getNumero())) {
            throw new ChambreExisteException(nouvelle.getNumero());
        }
        chambres.remove(numero);
        chambres.put(nouvelle.getNumero(), nouvelle);
    }

    /**
     * Supprime une chambre de l'hôtel.
     * La contrainte liée aux réservations est vérifiée par l'appelant (menu),
     * qui s'assure qu'aucune réservation active ne concerne cette chambre.
     */
    public void supprimerChambre(String numero) throws Exception {
        if (numero == null || !chambres.containsKey(numero)) {
            throw new ChambreInexistanteException(numero);
        }
        chambres.remove(numero);
        nbChambres--;
    }

    @Override
    public String getId() {
        return "HOTEL";
    }

    @Override
    public String toString() {
        return String.format("Hôtel | capacité=%d | chambres=%d | suites=%d | suites familiales=%d | revenu total net=%.2f €",
                capacite, nbChambres, nbSuites(), nbSuitesFamiliales(), revenuTotalNet());
    }
}
