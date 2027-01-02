# Caliber & Forge — Wiki

**Caliber & Forge** est un mod Fabric pour **Minecraft Java 26.3** (Lunar Client avec l'addon Fabric
et **Fabric API**). Il ajoute une métallurgie maison (plomb, titane, soufre, nitre), de la poudre à
canon améliorée, trois types de munitions, un **établi d'armurerie** et **quatre armes à feu** avec
de vrais projectiles, du recul, des sons propres à chaque arme, des modèles 3D en main et une
lunette de visée pour le fusil de précision.

## Sommaire du wiki

| Page | Contenu |
| --- | --- |
| [Blocs et minerais](Blocs-et-minerais.md) | Les 4 minerais, leur gisement, le minage, la fonte, les blocs bruts et les blocs de stockage |
| [Munitions](Munitions.md) | Poudre à canon améliorée, balles légères, cartouches, balles lourdes : recettes et usages |
| [Établi d'armurerie](Etabli-d-armurerie.md) | Comment fabriquer et utiliser l'établi, et la liste de ses recettes |
| [Armes](Armes.md) | Fiche complète des 4 armes : statistiques, craft à l'établi, rôle et conseils |
| [Combat et contrôles](Combat-et-controles.md) | Commandes, visée (pose épaulée, lunette de visée), tir, rechargement, HUD, projectiles et dégâts |

## Vue d'ensemble du contenu

- **4 minerais** : plomb, titane, nitre (Overworld) et soufre (Nether).
- **4 matières premières**, **4 lingots**, **4 pépites**, **4 blocs bruts**, **4 blocs de stockage**.
- **1 bloc d'artisanat** : l'établi d'armurerie.
- **1 poudre** : la poudre à canon améliorée.
- **3 munitions** : balles de calibre léger, cartouches de fusil à pompe, balles lourdes de précision.
- **4 armes** : pistolet tactique, mitraillette (SMG), fusil à pompe, fusil de précision.
- **1 livre** : le Guide de l'armurier, donné dans l'inventaire à la première arrivée dans un monde ; un clic droit l'ouvre sur un écran de livre illustré (23 pages : armes, minerais, blocs, crafts en images, commandes et conseils).

## Démarrage rapide

1. **Miner** du plomb (pioche en pierre, Y −48 à 56), du nitre (pioche en pierre, Y −32 à 48) et du
   titane (pioche en fer, Y −64 à 0). Le soufre se trouve dans le **Nether**, dans la netherrack.
2. **Fondre** les matières premières brutes (plomb brut, titane brut, soufre brut, nitre brut) au
   four ou au haut-fourneau pour obtenir des **lingots**.
3. **Fabriquer la poudre à canon améliorée** : poudre à canon + lingot de soufre + lingot de nitre +
   charbon (ou charbon de bois).
4. **Fabriquer l'établi d'armurerie** : lingots de fer, lingots de plomb, un établi et de la poudre
   à canon améliorée.
5. **Assembler** armes et munitions à l'établi d'armurerie (les armes ne se fabriquent **que** là).
6. **Se battre** : clic gauche pour tirer, clic droit maintenu pour viser, `R` pour recharger.

## Commandes essentielles

| Action | Commande |
| --- | --- |
| Viser (zoom + pose épaulée + dispersion réduite de moitié) | Maintenir le **clic droit** avec l'arme en main |
| Tirer | **Clic gauche** (un clic = un tir ; maintenir pour la mitraillette) |
| Recharger | `R` (configurable) |
| Ouvrir l'établi d'armurerie | Clic droit sur le bloc |

Détails complets : [Combat et contrôles](Combat-et-controles.md).

## Installation

L'installation dans Lunar Client (Fabric API + `.jar` du mod) est décrite dans le
[README](../README.md) du dépôt. Le mod doit être installé **des deux côtés** en multijoueur :
serveur et client, avec Fabric API.

## Identifiants utiles (commandes `/give`)

Tous les objets et blocs du mod utilisent l'espace de noms `caliberforge`. Exemples :

```
/give @s caliberforge:tactical_pistol
/give @s caliberforge:smg
/give @s caliberforge:pump_shotgun
/give @s caliberforge:sniper_rifle
/give @s caliberforge:light_rounds 64
/give @s caliberforge:shotgun_shells 64
/give @s caliberforge:heavy_rounds 64
/give @s caliberforge:armory_bench
/give @s caliberforge:guide_book
```

Chaque page du wiki donne l'identifiant complet des blocs, objets et armes qu'elle décrit.
