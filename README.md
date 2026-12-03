# SenAnnonces — Application Android

**Auteur :** Mbaye Diouf
**Licence — Développement mobile Android (Java)**

## Fonctionnalités réalisées

- **Écran 1 — Liste des annonces** : RecyclerView avec photo, titre, prix (FCFA), quartier, date. Barre de recherche connectée à l'API, filtre par catégorie via Spinner.
- **Écran 2 — Détail d'une annonce** : photo en grand, titre, prix, quartier, description complète, vendeur, bouton "Appeler le vendeur" (ouvre le composeur téléphonique).
- **Écran 3 — Connexion / Inscription** : formulaires login et inscription, stockage du token via SharedPreferences (persistant entre les sessions), bouton de déconnexion.
- **Écran 4 — Publication d'une annonce** : accessible uniquement si connecté, formulaire complet (titre, prix, catégorie, quartier, description), retour à la liste avec rafraîchissement automatique après publication.
- Gestion des 3 états (chargement / erreur avec bouton réessayer / succès) sur tous les écrans nécessitant un appel réseau.
- Aucun crash constaté en l'absence de connexion internet (testé en mode avion sur les 4 écrans).

## Fonctionnalités optionnelles
- [x] Tri par prix croissant/décroissant (en plus du tri par défaut "plus récentes"), via un Spinner dédié sur l'écran Liste.

## Ce qui ne fonctionne pas / limitations connues
- Aucune limitation connue à ce jour.

## Stack technique
- Langage : Java
- Réseau : Retrofit2 + Gson
- Images : Glide
- Stockage session : SharedPreferences
- UI : layouts XML classiques (RecyclerView, CardView, Spinner, SearchView)
