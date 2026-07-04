# Guide de configuration OBS pour DeathClip

## Prérequis

- OBS Studio **28 ou plus récent** (le WebSocket est intégré depuis la v28)
- Le mod DeathClip installé dans `.minecraft/mods/`

---

## Étape 1 — Activer le Replay Buffer

Le Replay Buffer enregistre en continu les X dernières secondes. Quand DeathClip le déclenche, OBS sauvegarde ce qu'il y a en mémoire tampon.

1. Ouvre OBS
2. Va dans **Fichier → Paramètres** (ou `Ctrl+,`)
3. Clique sur l'onglet **Sortie**
4. En haut, change le **Mode de sortie** sur `Avancé`
5. Clique sur l'onglet **Replay Buffer**
6. Coche **Activer le Replay Buffer**
7. Configure la **Durée maximale du replay** (recommandé : **30 secondes**)
8. Clique **OK**

> **Conseil :** 30 secondes capture bien le contexte avant ta mort. Tu peux mettre plus si tu as de la RAM.

---

## Étape 2 — Activer le serveur WebSocket

C'est par là que le mod communique avec OBS.

1. Dans OBS, va dans **Outils → Paramètres du serveur WebSocket**
2. Coche **Activer le serveur WebSocket**
3. Vérifie que le **Port du serveur** est `4455` (valeur par défaut)
4. **(Optionnel)** Si tu veux un mot de passe :
   - Coche **Activer l'authentification**
   - Définis un mot de passe
   - Note-le, tu devras le mettre dans la config du mod
5. Clique **OK**

---

## Étape 3 — Configurer le mod (si besoin)

Ouvre `.minecraft/config/deathclip.json` avec un éditeur de texte.

**Configuration minimale (pas de mot de passe OBS) :**
```json
{
  "host": "localhost",
  "port": 4455,
  "password": "",
  "delaySeconds": 0,
  "triggers": {
    "death": true,
    "kill": true,
    "advancement": false,
    "lowHealth": false,
    "lowHealthThreshold": 3.0,
    "manualKey": true
  }
}
```

**Si tu as mis un mot de passe à l'étape 2 :**
```json
{
  "password": "ton_mot_de_passe_ici",
  ...
}
```

Sauvegarde le fichier, puis **relance Minecraft** pour appliquer.

---

## Étape 4 — Lancer le Replay Buffer

Le Replay Buffer ne démarre pas automatiquement avec OBS. Tu dois le démarrer avant de jouer.

1. Dans OBS, dans la zone **Contrôles** (en bas à droite)
2. Clique sur **Démarrer le Replay Buffer**
3. Le bouton devient **Arrêter le Replay Buffer** — c'est bon

> Tu peux aussi lier un raccourci clavier pour démarrer/arrêter le Replay Buffer dans **Fichier → Paramètres → Raccourcis**.

---

## Étape 5 — Vérifier que tout fonctionne

1. Lance Minecraft 1.20.1 avec Fabric
2. Rejoins une partie
3. Meurs (ou appuie sur **F8** pour tester la touche manuelle)
4. Vérifie dans le dossier de tes clips OBS qu'un fichier vient d'apparaître

**Où sont les clips ?**
Va dans **Fichier → Paramètres → Sortie → Replay Buffer → Chemin d'enregistrement** pour voir le dossier. Par défaut c'est généralement `Vidéos/` ou le bureau.

**Vérifier les logs Minecraft :**
Dans le launcher, active les logs et cherche :
```
[DeathClip] Trigger: death — saving OBS replay buffer
[DeathClip] Replay buffer saved successfully!
```

---

## Problèmes fréquents

| Symptôme | Cause | Solution |
|---|---|---|
| Aucun clip créé, pas d'erreur | Replay Buffer pas démarré | Clique sur **Démarrer le Replay Buffer** dans OBS |
| `Failed to connect to OBS WebSocket` | OBS fermé ou WebSocket désactivé | Vérifie l'étape 2 |
| Erreur code **703** dans les logs | Replay Buffer pas actif | Démarre le Replay Buffer dans OBS |
| `Authentication failed` | Mauvais mot de passe | Vérifie le champ `password` dans `deathclip.json` |
| Clip trop court | Durée du replay trop faible | Augmente la durée dans les paramètres OBS (étape 1) |
