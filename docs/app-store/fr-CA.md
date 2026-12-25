# App Store metadata: French (Canada)

App Store Connect localization "French (Canada)". The English source and the field limits are in [APP_STORE.md](../APP_STORE.md). The terms follow [LOCALIZATION_GLOSSARY.md](../LOCALIZATION_GLOSSARY.md): "crise" for attack and episode. The counts were made with Python `len()` and `len(text.encode("utf-8"))` on December 25, 2026.

The text is the French text with the Quebec conventions: no space before ? ! ; (none occurs here). The app names the medication "acétaminophène" in Canada.

## App information

| Field | Value | Count | Limit |
|---|---|---|---|
| Name | MigraTrack: Migraine Diary | 26 characters | 30 characters |
| Subtitle | Journal de migraine, rapports | 29 characters | 30 characters |
| Privacy Policy URL | https://felalag.github.io/MigraTrack/privacy/ (the English page, plan section 4.2) | | |

## Version information

### Promotional text

156 characters of 170.

```text
Notez une migraine en quelques secondes sur iPhone ou Apple Watch. Sans compte. Sans serveur. Sans outil d’analyse. Rapport PDF ou Excel pour votre médecin.
```

### Description

2251 characters of 4000.

```text
Notez une migraine en quelques secondes sur iPhone ou Apple Watch.
Sans compte. Sans serveur. Sans outil d’analyse. Vos données restent chez vous.

MigraTrack est un journal de la migraine et des maux de tête, conçu pour le moment où une crise commence. Quand la douleur est forte, il faut moins d’étapes. Enregistrez la crise tout de suite et ajoutez les détails plus tard.

NOTER RAPIDEMENT
- iPhone : votre intensité habituelle et vos traitements de crise habituels sont déjà remplis pour chaque nouvelle crise : souvent, un seul toucher suffit.
- Apple Watch : touchez la complication « Nouvelle crise » sur votre cadran, tournez la Digital Crown pour régler l’intensité, puis enregistrez.
- Siri : dites « Noter une migraine dans MigraTrack » pour noter une crise avec votre intensité habituelle.
- Écran verrouillé : voyez depuis combien de temps dure la crise et terminez-la directement.

UN JOURNAL COMPLET
- Heure de début, intensité de la douleur de 1 à 10, localisation de la douleur, aura, symptômes, déclencheurs et médicaments.
- Notez une crise d’un jour passé depuis le calendrier ou modifiez-la plus tard.
- Avec votre autorisation, MigraTrack lit votre sommeil dans l’app Santé et affiche le sommeil de la nuit dans le résumé. MigraTrack n’écrit rien dans l’app Santé.

REPÉRER VOS TENDANCES
- Le résumé affiche vos 30 derniers jours et votre dernière crise.
- Les analyses affichent les crises par semaine, mois, six mois et année, avec un calendrier du mois.

RAPPORTS POUR VOTRE MÉDECIN
- Exportez un rapport PDF ou un fichier Excel pour la période de votre choix.
- Choisissez le contenu du rapport : médicaments, aura et symptômes annonciateurs, déclencheurs, graphiques de la douleur.
- Vous décidez quand partager un rapport, et avec qui.

CONFIDENTIALITÉ PAR DÉFAUT
- Ni compte, ni serveur, ni outil d’analyse, ni publicité.
- Vos données restent sur votre iPhone et votre Apple Watch. Si vous sauvegardez votre iPhone, votre journal fait partie de cette sauvegarde.
- Réglages › Supprimer toutes les données efface tout à tout moment.

MigraTrack n’est pas un dispositif médical et ne donne pas d’avis médical. L’app n’identifie pas la cause de vos maux de tête. Parlez-en à votre médecin avant de modifier votre traitement.
```

### Keywords

100 bytes in UTF-8 (94 characters) of 100 bytes. The name and the subtitle are searchable already, so the list does not repeat "migraine", "journal" or "rapports".

```text
céphalée,mal de tête,crise,aura,douleur,déclencheur,médecin,agenda,montre,suivi,tension,règles
```

### What's New

For the version that adds this localization:

```text
MigraTrack est maintenant en français : app, rapports PDF et Excel, Apple Watch et Siri.
```

## Siri

The description quotes the Siri phrase "Noter une migraine dans MigraTrack" from `iosApp/iosApp/AppShortcuts.xcstrings`. Siri speaks this language ([iOS feature availability](https://www.apple.com/ios/feature-availability/), Siri section, read on October 18, 2026). Check the phrase with Product › App Shortcuts Preview before the release.
