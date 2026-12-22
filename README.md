Lancer l'application

L'environnement de développement (JDK 17, Maven, Podman, PostgreSQL) est fourni par le flake Nix. Entrer dans le dossier du projet, puis activer cet environnement avec direnv allow, 
ou avec nix develop.

Une fois dans cet environnement, lancer make setup. Cette commande récupère les dépendances Maven et démarre PostgreSQL dans Podman. 
Attendre le message de fin de setup.

Lancer ensuite make run. L'application Spring Boot démarre en arrière-plan. Ouvrir le navigateur à l'adresse http://localhost:8080/

Pour arrêter l'application et PostgreSQL, lancer make stop.
