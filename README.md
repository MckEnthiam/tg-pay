# TG-PAY

> **Intégrer un paiement Mobile Money se fait en copiant un lien HTML.**

Permet à n'importe quel développeur d'accepter des paiements Mobile Money (Moov / Yas) **via un simple lien**, sans API opérateur, avec vérification semi-automatique par SMS sur un téléphone dédié.

---

## ⚠️ AVERTISSEMENTS IMPORTANTS

* ⚠️ **Pas de confirmation instantanée garantie** : Le système dépend de la réception et du parsing des SMS
* ⚠️ **SIM dédiée recommandée** : Utilisez un téléphone dédié avec une SIM dédiée pour la réception des SMS
* ⚠️ **Listener Android requis** : L'app Android doit être installée et active pour la validation automatique
* ❌ **Pas bancaire-grade** : Ce système n'est pas adapté pour des transactions critiques ou à haut volume
* ✅ **Fonctionne aujourd'hui** : Solution pragmatique pour accepter des paiements Mobile Money sans API

---

## 🏗️ Architecture

Le projet contient **2 composants indépendants** :

1. **Un serveur Node.js** (le cœur du système)
2. **Une app Android listener SMS** (outil interne optionnel)

L'utilisateur final **n'interagit qu'avec le serveur**.

---

## 🚀 Installation

### 1. Configuration

Modifiez **uniquement** le fichier `server/config.js` :

```js
export default {
  baseUrl: "https://mon-serveur.com",  // ← Votre URL
  operators: {
    moov: {
      ussdTemplate: "*155*1*{receiver}*{amount}#"
    },
    yas: {
      ussdTemplate: "*145*{receiver}*{amount}#"
    }
  },
  receiverPhone: "90XXXXXX",  // ← Votre numéro de réception
  matchWindowMinutes: 5
}
```

### 2. Installation des dépendances

```bash
npm install
```

### 3. Démarrage du serveur

```bash
npm start
```

Le serveur démarre sur `http://localhost:3000`

---

## 💻 Utilisation

### Intégration sur votre site

C'est aussi simple que ça :

```html
<a href="https://mon-serveur.com/pay/moov?amount=2000">
  Payer par Moov
</a>
```

Ou pour Yas :

```html
<a href="https://mon-serveur.com/pay/yas?amount=5000">
  Payer par Yas
</a>
```

Voir `demo/buttons.html` pour plus d'exemples.

---

## 📱 App Android Listener (Optionnel mais recommandé)

L'app Android écoute les SMS de confirmation et les envoie automatiquement au serveur.

### Installation

1. Ouvrir le projet dans Android Studio (`listener/android/`)
2. Configurer l'URL du serveur dans `MainActivity.java` et `SmsReceiver.java`
3. Compiler et installer sur un téléphone dédié avec une SIM Moov/Yas
4. Accorder les permissions SMS

Voir `listener/android/README.md` pour plus de détails.

---

## 🔄 Flow de paiement

1. **Le dev met un lien** sur son site
2. **L'utilisateur clique** → route `/pay/:provider`
3. **Le serveur crée une intention** de paiement et génère le code USSD
4. **L'utilisateur paie** via USSD sur son téléphone
5. **SMS de confirmation** arrive sur le téléphone dédié
6. **L'app Android** parse et envoie au serveur (POST `/sms`)
7. **Le serveur match** la transaction et met à jour le statut
8. **Redirection** vers la page de succès

---

## 📡 API Routes

| Route                | Méthode | Description              |
| -------------------- | ------- | ------------------------ |
| `/pay/:provider`     | GET     | Lance un paiement        |
| `/sms`               | POST    | Réception SMS parsé      |
| `/status/:txId`      | GET     | Vérifier le statut       |

---

## 📂 Structure du projet

```
tg-pay/
│
├─ server/
│   ├─ index.js              # point d'entrée
│   ├─ config.js             # CONFIG UNIQUE À MODIFIER
│   │
│   ├─ routes/
│   │   └─ pay.js             # routes /pay/moov et /pay/yas
│   │
│   ├─ core/
│   │   ├─ intent.js          # création d'intention de paiement
│   │   ├─ ussd.js            # génération code USSD
│   │   ├─ matcher.js         # matching SMS ↔ intention
│   │   └─ store.js           # stockage (SQLite)
│   │
│   └─ views/
│       ├─ pay.html           # page instructions paiement
│       ├─ pending.html       # paiement en attente
│       └─ success.html       # paiement confirmé
│
├─ listener/
│   └─ android/
│       ├─ app/               # app Android SMS listener
│       └─ README.md          # comment installer sur tel dédié
│
├─ demo/
│   └─ buttons.html           # exemples <a href="">
│
├─ README.md
└─ package.json
```

---

## 🔧 Principes

* ❌ Pas d'API Moov / Yas
* ❌ Rien à installer chez l'utilisateur final
* ✅ Paiement par USSD visible
* ✅ Vérification via SMS reçus sur une SIM dédiée
* ✅ Intégration par lien HTML (`<a href=...>`)
* ✅ Backend Node.js simple
* ✅ Projet open-source, honnête sur les limites

---

## 📝 Licence

MIT

---

## 🤝 Contribution

Les contributions sont les bienvenues ! N'hésitez pas à ouvrir une issue ou une pull request.

