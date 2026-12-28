# Gestion d'un Hôtel — Mini-projet POO avancée Java

Application Java en mode console permettant de gérer un hôtel : chambres, suites, clients et réservations.

## Auteur
Groupe de 4 étudiants — Projet POO avancée Java

## Structure du projet
```
src/
├── Main.java                     # Point d'entrée + menu console
├── gestionChambres/              # Chambre, Suite, SuiteFamiliale
├── gestionHotel/                 # Hotel
├── gestionClients/               # Client (abstrait), Standard, VIP, Entreprise, GestionClients
├── gestionReservations/          # Reservation, GestionReservations
├── gestion/                      # Sauvegarde, Donnees (sérialisation)
├── interfaces/                   # ISauvegardable, IGestionnaire<T,ID>
└── exceptions/                   # Hiérarchie GestionException
```

## Notions POO avancée intégrées
- Héritage (`Chambre → Suite → SuiteFamiliale`, `Client → Standard / VIP / Entreprise`)
- Polymorphisme (`toString()`, `revenuNet()`)
- Classe abstraite (`Client`)
- Interfaces (`ISauvegardable`, `IGestionnaire`)
- Exceptions (hiérarchie métier)
- Généricité (`IGestionnaire<T, ID>`)
- Collections et `Map`
- Flux E/S et sérialisation/désérialisation

## Lancement
```bash
find src -name "*.java" > sources.txt
javac -d bin @sources.txt
java -cp bin Main
```

## Fonctionnalités
- Gestion des chambres (ajout, affichage, recherche, modification, suppression)
- Gestion des clients (3 types, historique des réservations)
- Gestion des réservations (création, annulation, disponibilités, montant)
- Statistiques de l'hôtel
- Sauvegarde et chargement des données (fichier `data/sauvegarde.ser`)
