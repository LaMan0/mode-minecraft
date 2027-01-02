# Caliber & Forge

**Caliber & Forge** est un mod Fabric complet pour **Minecraft Java 26.3** : une armurerie tactique
et une métallurgie maison qui s'intègrent naturellement au jeu. Minez de nouveaux minerais, fondez
vos lingots, fabriquez poudre et munitions, assemblez quatre armes à feu sur un **établi
d'armurerie** dédié, puis partez au combat avec de vrais projectiles, du recul, des sons, des
particules de fumée et un rechargement complet.

Le mod est prévu pour fonctionner sur **Lunar Client 26.3** avec l'addon Fabric et **Fabric API**.

---

## Contenu du mod

### Minerais et métallurgie

| Matériau | Où le trouver | Utilisation principale |
| --- | --- | --- |
| **Plomb** | Minerai de plomb et variante en ardoise profonde, Overworld, env. Y = -48 à 56 | Carcasses, canons, balles |
| **Titane** | Minerai de titane et variante en ardoise profonde, Overworld profond, env. Y = -64 à 0 (plus rare) | Armes avancées, balles lourdes |
| **Soufre** | Minerai de soufre dans le Nether (remplace la netherrack) | Poudre à canon améliorée |
| **Nitre** | Minerai de nitre et variante en ardoise profonde, Overworld souterrain, env. Y = -32 à 48 | Poudre à canon améliorée |

Chaque matériau possède :

- un **minerai** (avec variante en ardoise profonde pour le plomb, le titane et le nitre) ;
- un **bloc brut** et un **bloc de stockage** ;
- une **matière première brute**, un **lingot** et une **pépite** ;
- ses recettes de craft (bloc de stockage, blocs bruts, pépites, fonte et fusion au haut-fourneau) ;
- ses tables de butin compatibles **Fortune** et **Toucher de soie** ;
- ses tags de minage (`mineable/pickaxe`, `needs_stone_tool`, `needs_iron_tool`, `needs_diamond_tool`).

La génération de monde repose sur des fichiers de données 26.3 (`ConfiguredFeature` /
`PlacedFeature`) déclarés dans `data/caliberforge/worldgen/`, ajoutés aux biomes par
`BiomeModifications`.

### Poudre et munitions

- **Poudre à canon améliorée** : poudre à canon + lingot de soufre + lingot de nitre + charbon.
- **Balles de calibre léger** (pistolet et mitraillette) : pépite de plomb + pépite de fer + poudre à canon.
- **Cartouches de fusil à pompe** : lingot de plomb + papier + poudre à canon.
- **Balles lourdes de précision** (fusil de précision) : lingot de titane + lingot de plomb + poudre à canon.

Chaque munition possède sa recette à l'établi de craft **et** une recette améliorée à l'établi
d'armurerie, qui produit un plus grand lot.

### Établi d'armurerie

Nouveau bloc artisanable (établi + lingots de fer + lingots de plomb + poudre à canon améliorée).
Un clic droit l'ouvre : placez les ingrédients dans la grille 3 × 3, le résultat apparaît à droite.
L'interface, les emplacements et la recette personnalisée `caliberforge:gunsmithing` sont
entièrement synchronisés serveur/client, et le contenu de l'établi est sauvegardé avec le monde.

### Arsenal

| Arme | Munitions | Chargeur | Dégâts | Cadence | Rechargement | Particularités |
| --- | --- | --- | --- | --- | --- | --- |
| **Pistolet tactique** | Balles légères | 12 | 6 | Semi-auto (1 tir par clic, 0,3 s) | 1,4 s | Précis, recul modéré, starter mid-game |
| **Mitraillette (SMG)** | Balles légères | 30 | 4 | Automatique (10 coups/s, maintien du clic gauche) | 2,1 s | Très haute cadence, léger recul |
| **Fusil à pompe** | Cartouches | 6 | 5 × 6 plombs | Semi-auto (1,1 s) | 2,6 s | Cône de 6 plombs, fort recul, portée courte (env. 28 blocs) |
| **Fusil de précision** | Balles lourdes | 4 | 24 | Semi-auto (1,75 s) | 3,2 s | Longue portée, perce-armures et enchantements, lunette de visée (zoom ×0,4) en visant (clic droit) |

Chaque arme possède sa propre entité projectile (`pistol_bullet`, `smg_bullet`, `shotgun_pellet`,
`sniper_bullet`), son type de dégâts, sa vitesse, sa dispersion, son recul et ses sons. En vol, chaque
balle est dessinée comme une **traçante lumineuse avec bloom** : un halo lumineux additif autour de
la tête (large diffusion, lueur principale et cœur blanc) et une traînée lumineuse qui s'estompe
vers l'arrière, chaude (ambre) pour le pistolet, la mitraillette et le fusil à pompe, froide (bleu
blanc) pour le fusil de précision. La taille et la couleur de la traçante dépendent de l'arme.

Chaque arme possède aussi un **modèle 3D** en cuboïdes, visible dans les mains en première et en
troisième personne (main droite comme main gauche). Dans l'inventaire, au sol, dans les cadres et
sur la tête, c'est l'icône 2D qui s'affiche. Les modèles se trouvent dans
`assets/caliberforge/models/item/<arme>_in_hand.json` et leurs planches de matières dans
`assets/caliberforge/textures/item/<arme>_model.png`.

- **Visée** : maintenir le clic droit avec une arme en main épaule l'arme : le modèle 3D remonte
  progressivement au centre de l'écran, d'aplomb, la mire alignée sur le réticule, puis redescend
  quand on relâche. Le champ de vision se resserre légèrement (×0,85 pour le pistolet, la
  mitraillette et le fusil à pompe, ×0,9 pour le fusil de précision) et la dispersion du tir est
  divisée par deux.
- **Lunette de visée** : avec le fusil de précision, maintenir le clic droit fait monter à l'œil
  **la lunette du modèle 3D de l'arme elle-même** : l'oculaire carré en métal sombre et sa lentille
  bleu cyan, posés sur le fusil, grandissent et avancent jusqu'au centre de l'écran en environ
  0,45 s (le fusil reste épaulé tant que la lunette n'est pas revenue). Quand la lentille occupe la
  vue, le fusil est remplacé par l'oculaire à l'œil, reproduit d'après le modèle (même cadre carré
  gris, même lèvre de verre bleu cyan, ouverture carrée au centre) : la vue y est grossie (zoom
  ×0,4 au total) avec une déformation de barillet, de fines franges colorées sur les bords et un
  bord assombri, et le réticule est gravé dans la lunette : croix fine, poteaux épais, graduations
  de tir et de vent, et point central bleu clair lumineux exactement au centre de l'écran, là où
  partent les balles. Un bref éclat de verre masque le passage du modèle 3D à la vue grossie. Le
  décor autour de l'oculaire reste visible, flouté et assombri. En relâchant le clic droit, la
  lunette se retire de l'œil, redevient celle du fusil 3D, puis le fusil redescend. Le réticule du
  jeu est masqué pendant la visée.
- **Tir** : clic gauche. Un clic = un tir pour le pistolet, le fusil à pompe et le fusil de
  précision ; maintenir le clic gauche pour la mitraillette. Avec une arme en main, le clic gauche
  ne frappe pas et ne casse pas les blocs. On peut viser (clic droit) et tirer (clic gauche) en
  même temps.
- **Rechargement** : touche `R` (configurable). Le rechargement consomme les munitions
  correspondantes de l'inventaire. Un chargeur vide se recharge aussi automatiquement au clic
  gauche suivant s'il reste des munitions.
- **Affichage des munitions** : action bar (chargeur + réserve + état de rechargement), barre de
  durabilité de l'objet et tooltip complet (dégâts, munitions, chargeur, cadence, rechargement,
  particularités).
- **Effets immersifs** : petit éclair et fines volutes de fumée à la sortie du canon, balles
  traçantes lumineuses avec halo de bloom, recul de la caméra (la vue monte vite au tir puis
  redescend d'elle-même jusqu'à la visée d'avant le tir), **sons propres à chaque arme** (tir et
  rechargement pour le pistolet, la mitraillette, le fusil à pompe et le fusil de précision, plus
  un clic à vide, un clic d'arme prête et un son d'impact de balle), petites étincelles et poussière
  aux points d'impact.
- **Fusil de précision** : les dégâts ignorent les armures et les enchantements de protection ; en
  visant (clic droit maintenu), la lunette du fusil monte jusqu'à l'œil, devient le viseur et
  grossit la vue à travers sa lentille (×0,4 au total) tout en laissant voir le décor autour.

### Guide de l'armurier

Un **livre écrit** (`caliberforge:guide_book`, « Guide de l'armurier ») est donné automatiquement
dans l'inventaire de chaque joueur lors de sa première arrivée dans un monde (création du monde ou
première connexion). Un clic droit l'ouvre sur un écran de livre illustré de 23 pages : sous le
texte, chaque page montre une image des objets, des blocs et des recettes (grilles 3×3 aux couleurs
des emplacements, sens de la transformation, ingrédients et résultat). Le livre explique les armes,
les munitions, les minerais, les blocs de stockage, l'établi d'armurerie, leurs crafts (et dans quel
bloc les faire), la lunette carrée, les commandes et des conseils. Le texte suit la langue du joueur
(`fr_fr` / `en_us`). Le livre est aussi disponible dans l'onglet créatif et par
`/give @s caliberforge:guide_book`.

---

## Commandes en jeu

| Action | Commande |
| --- | --- |
| Viser | Maintenir le clic droit avec l'arme en main (pose épaulée d'aplomb au centre de l'écran, mire sur le réticule, zoom, dispersion divisée par deux ; lunette de visée pour le fusil de précision) |
| Tirer | Clic gauche (un clic = un tir pour pistolet, fusil à pompe et fusil de précision ; maintenir pour la mitraillette) |
| Recharger | `R` (configurable) |
| Ouvrir l'établi d'armurerie | Clic droit sur le bloc |

---

## Documentation (wiki)

Le wiki du mod se trouve dans le dossier [`wiki/`](wiki/Home.md) :

- [Accueil](wiki/Home.md) — vue d'ensemble, sommaire et démarrage rapide ;
- [Blocs et minerais](wiki/Blocs-et-minerais.md) — gisements, minage, fonte, blocs bruts et blocs de stockage ;
- [Munitions](wiki/Munitions.md) — poudre à canon améliorée, balles, cartouches et balles lourdes ;
- [Établi d'armurerie](wiki/Etabli-d-armurerie.md) — fabrication, utilisation et recettes d'armurerie ;
- [Armes](wiki/Armes.md) — statistiques, craft et conseils pour les 4 armes ;
- [Combat et contrôles](wiki/Combat-et-controles.md) — commandes, visée, tir, rechargement, HUD et dégâts.

---

## Compiler le mod

Prérequis : **Java 25** (JDK) et une connexion Internet pour le premier téléchargement des
dépendances. Le wrapper Gradle est fourni, aucune installation de Gradle n'est nécessaire.

```bash
./gradlew build
```

Sous Windows (invite de commandes ou PowerShell) :

```powershell
.\gradlew.bat build
```

Le fichier compilé se trouve dans :

```
build/libs/caliber-forge-1.0.0.jar
```

> Utilisez le `.jar` sans suffixe `-sources` : `caliber-forge-1.0.0-sources.jar` ne contient que
> les sources.

### GitHub Actions

Le workflow `.github/workflows/build.yml` compile automatiquement le mod à chaque push sur `main`
(et manuellement via l'onglet **Actions**). Le `.jar` est publié en artefact téléchargeable dans
l'onglet **Actions** du dépôt : ouvrez le dernier workflow, puis téléchargez l'artefact
`caliber-forge-1.0.0`.

---

## Installer dans Lunar Client 26.3

1. Téléchargez le `.jar` du mod (`caliber-forge-1.0.0.jar`) depuis `build/libs/` ou depuis
   l'artefact GitHub Actions.
2. Téléchargez **Fabric API** pour Minecraft 26.3 (fichier `fabric-api-0.169.0+26.3.jar` ou version
   compatible 26.3 la plus récente) depuis Modrinth ou CurseForge.
3. Ouvrez **Lunar Client** et créez (ou sélectionnez) un profil **Fabric** pour la version
   **26.3**. Vérifiez que l'addon Fabric est activé pour ce profil.
4. Dans Lunar Client, ouvrez le menu **Mods** du profil (ou l'icône dossier à côté du profil pour
   ouvrir le dossier du profil), puis ouvrez le dossier `mods`.
   - Emplacement habituel sous Windows : `%userprofile%\.lunarclient\profiles\<nom-du-profil>\mods`
     (sinon, dans Lunar Client : profil → dossier → `mods`).
5. Glissez-y **deux fichiers** :
   - `caliber-forge-1.0.0.jar` ;
   - `fabric-api-0.169.0+26.3.jar`.
6. Lancez le jeu avec ce profil. Le mod charge aussi bien en solo qu'en multijoueur : le serveur
   doit avoir le mod (et Fabric API) installé pour que les armes, blocs et minerais fonctionnent.

### Vérifier l'installation

- Le menu **Mods** de Lunar Client doit lister **Caliber & Forge 1.0.0**.
- L'onglet créatif **Caliber & Forge** doit apparaître avec tous les blocs, objets, munitions et
  armes.
- En français, les noms et tooltips s'affichent automatiquement dans votre langue.

---

## Structure du projet

```
├── build.gradle                  # Configuration Fabric Loom (Minecraft 26.3, Java 25)
├── gradle.properties             # Versions Minecraft, Loader, Fabric API et Loom
├── settings.gradle               # Dépôt de plugins Fabric
├── generate_textures.py          # Script Python (stdlib) générant les textures 16x16, la GUI et l'icône
├── wiki/                         # Wiki du mod : blocs, minerais, munitions, armes, recettes, contrôles
├── src/main/java/...             # Code commun : blocs, objets, entités, recettes, réseau, worldgen
├── src/client/java/...           # Code client : écran de l'établi, HUD, recul caméra, zoom, mixin FOV
├── src/main/resources/           # Assets, données, langues, mélange client
└── .github/workflows/build.yml   # Compilation automatique + artefact .jar
```

### Textures

Toutes les textures pixel art (blocs, objets, planches de matières des modèles 3D d'armes,
interface, icône) sont générées par le script `generate_textures.py`, qui n'utilise que la
bibliothèque standard Python :

```bash
python generate_textures.py
```

Le script est déjà exécuté et les PNG sont présents dans
`src/main/resources/assets/caliberforge/textures/`. Vous pouvez le relancer sans risque : il
réécrit proprement les mêmes fichiers.

Les sprites de particules (`textures/particle/`), les textures de la lunette de visée
(`textures/gui/sniper_scope.png` pour l'oculaire à l'œil et `sniper_scope_glint.png` pour l'éclat
de verre), les textures des tracantes (`textures/entity/bullet_glow.png` et `bullet_tracer.png`),
l'icône du guide (`textures/item/guide_book.png`), les illustrations des pages du guide
(`textures/gui/guide/page_NN.png`, 23 bandes de 114 pixels de large) et les sons (`sounds/*.ogg`,
Vorbis mono 44,1 kHz) sont fournis tels quels dans le dépôt : ils ne sont pas produits par
`generate_textures.py`. L'oculaire de `sniper_scope.png` est reproduit d'après la lunette du modèle
3D du fusil (`models/item/sniper_rifle_in_hand.json` et les lignes 4-5 et 14-15 de
`textures/item/sniper_rifle_model.png`) : cadre carré en métal sombre, lèvre de verre bleu cyan qui
entoure l'ouverture carrée centrale, avec le réticule (croix, poteaux, graduations, point bleu clair).

L'effet de la lentille de la lunette est un effet de post-traitement du jeu : sa configuration est
dans `assets/caliberforge/post_effect/sniper_scope.json` et son shader dans
`assets/caliberforge/shaders/post/sniper_scope.fsh` (grossissement, déformation, franges colorées
et flou du décor autour de la lunette). Dans `sniper_scope.png`, l'ouverture carrée transparente a
un demi-côté de 0,324 de la largeur de la texture et la lèvre de verre cyan qui la borde va jusqu'à
0,335 ; le carré grossi par le shader (`LensHalfSize` = 0,335 dans le fichier de l'effet) s'arrête
au bord extérieur de cette lèvre, sous le verre opaque : la vue grossie ne laisse donc aucune
fente, et ces repères (texture, `LensHalfSize`, `LENS_FRACTION` du modèle) doivent rester
accordés. Pendant la montée, c'est le modèle 3D du fusil qui approche de l'œil
(`SniperScopeMotion`), et la lentille du modèle arrive exactement à la taille et à la place de ce
carré.

---

## Dépôt

- Code source : <https://github.com/LaMan0/mode-minecraft>
- Branche principale : `main`
- Licence : MIT (voir `LICENSE`)
