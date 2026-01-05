# Listener SMS Android - TG-PAY

Application Android minimale pour écouter les SMS de confirmation Mobile Money et les envoyer au serveur.

## Installation

1. **Ouvrir le projet dans Android Studio**
2. **Configurer l'URL du serveur** dans `MainActivity.java` :
   ```java
   private static final String SERVER_URL = "https://mon-serveur.com/sms";
   ```
3. **Installer sur un téléphone dédié** avec une SIM Moov/Yas
4. **Accorder les permissions SMS** lors du premier lancement

## Utilisation

1. L'app s'affiche avec "Listener actif"
2. Les SMS entrants de Moov/Yas sont automatiquement détectés
3. Les SMS sont parsés et envoyés au serveur
4. Le bouton "Tester" permet d'envoyer un SMS de test

## Permissions requises

- `READ_SMS` : Pour lire les SMS entrants
- `INTERNET` : Pour envoyer les données au serveur

## Format SMS attendu

L'app parse les SMS de confirmation Moov/Yas et extrait :
- Le montant
- Le numéro expéditeur
- Le timestamp

## Recommandations

- ⚠️ Utilisez un téléphone dédié avec une SIM dédiée
- ⚠️ L'app doit rester active (ne pas être mise en veille)
- ⚠️ Vérifiez régulièrement que l'app fonctionne correctement

