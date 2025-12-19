#  système d’information pour gérer une épicerie spécialisée dans la vente de produits en vrac et de produits locaux:

Ce projet a pour but mettre en place la base de données et l’application interagissant avec elle, ainsi que de tester certaines fonctionnalités critiques (Gestion des commandes , Gestion des pertes , Peremptions , Droit à  L'oubli , Disponibilites..)

il permet de pratiquer les principes de La gestion des donnes avec SQL et JDBC ainsi que la programmation orientée objet(JAVA)

## Structure de projet:
Makefile : compilation atimatique 
Readme.md : informations sur le projet
rapport.pdf : details techniques et les choix faites (resulats , defis , Les transactions ,fonctionnalites , Les Tables , population , suppression des donnes .. perspectives )

lib : contient un fichier ojdbc6.jar qui permet d'appeler le driver d'oracle et mettre en evidence le lein entre code JAVA et SQL 
sql : contient les fichiers (*.sql) pour creer la base de donnes(creation.sql) , ajouter des donnes (population.sql)  , et de supprimer ces tables (suppression.sql) , ainsi que des fonctionnalites necessaires et critiques pour le focntionnemnt de l'application

src:--->contients les fichiers java pour les interfaces developpes (interfaceClient et interfaceEpicier , avec les codes java pour creer ,peupler et supprimer les tables)

## Compilation et execution:
dans le dossier du projet , execute:
make creation                      //pour creer les tables
make population                   //pour peupler les tables 
make suppression                 //pour supprimer les tables dans le bon ordre
make client                     //pour lancer l'interface client
make epicier                   //pour lancer l'interface Epicier

## Nettoyer les fichiers compilés :
make clean


# Fonctionnalites principales:

## INTERFACE CLIENT
   * Voir catalogue produits + stocks
   * Commander (vrac ou pré-emballé)
   * Payer en ligne ou en boutique
   * Choisir retrait ou livraison
   * Annuler commande avant préparation


## INTERFACE ÉPICIER
   * Préparer les commandes
   * Gérer les stocks et alertes péremption
   * Appliquer réductions automatiques
   * Enregistrer pertes (vols, casse)
   * Anonymiser clients (droit à l'oubli)


## FONCTIONNALITÉS TECHNIQUES
   * Gestion concurrence (2 clients même produit)
   * Calcul frais livraison (distance, DOM-TOM)
   * Conservation historique 10 ans
   * Purge automatique après 10 ans



   