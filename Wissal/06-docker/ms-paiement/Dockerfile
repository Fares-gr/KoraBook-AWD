# Image de base : Java 17 (JRE suffit pour exécuter le .jar)
FROM eclipse-temurin:17-jre
# Port d'écoute de l'application dans le conteneur
EXPOSE 8083
# Copier le .jar produit par "mvn clean install" (dossier target)
ADD target/ms-paiement-0.0.1-SNAPSHOT.jar app.jar
# Commande exécutée au démarrage du conteneur
ENTRYPOINT ["java", "-jar", "/app.jar"]
