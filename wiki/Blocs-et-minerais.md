# Blocs et minerais

Cette page décrit tous les blocs ajoutés par Caliber & Forge : les minerais, les blocs bruts, les
blocs de stockage et l'établi d'armurerie (traité en détail sur sa
[page dédiée](Etabli-d-armurerie.md)).

## Les minerais

### Où les trouver

Les minerais de l'Overworld se génèrent dans **tous les biomes de l'Overworld** ; le minerai de
soufre se génère dans **tous les biomes du Nether**. Dans l'Overworld, un minerai présent au-dessus
de Y = 0 apparaît sous forme normale (pierre) et sous forme **des ardoises profondes** en dessous
de Y = 0.

| Minerai | Identifiant | Dimension | Altitude | Filons par chunk | Taille d'un filon |
| --- | --- | --- | --- | --- | --- |
| Minerai de plomb | `caliberforge:lead_ore` | Overworld | Y −48 à 56 | 10 | 9 blocs |
| Minerai de plomb des ardoises profondes | `caliberforge:deepslate_lead_ore` | Overworld (sous Y 0) | Y −48 à 0 | compris dans le gisement ci-dessus | 9 blocs |
| Minerai de titane | `caliberforge:titanium_ore` | Overworld | Y −64 à 0 | 4 | 6 blocs |
| Minerai de titane des ardoises profondes | `caliberforge:deepslate_titanium_ore` | Overworld (sous Y 0) | Y −64 à 0 | compris dans le gisement ci-dessus | 6 blocs |
| Minerai de nitre | `caliberforge:nitre_ore` | Overworld | Y −32 à 48 | 8 | 8 blocs |
| Minerai de nitre des ardoises profondes | `caliberforge:deepslate_nitre_ore` | Overworld (sous Y 0) | Y −32 à 0 | compris dans le gisement ci-dessus | 8 blocs |
| Minerai de soufre | `caliberforge:sulfur_ore` | Nether (remplace la netherrack) | du 8ᵉ bloc au-dessus du fond au 8ᵉ bloc sous le toit | 12 | 10 blocs |

Précisions :

- **Plomb** et **nitre** : la hauteur suit une répartition en trapèze (plus fréquents vers le
  milieu de la plage).
- **Titane** : répartition uniforme entre Y −64 et Y 0 ; la moitié des blocs d'un filon est retirée
  quand elle touche l'air (le titane est donc plus rare à ciel ouvert).
- **Soufre** : aucune variante en ardoises profondes, il ne remplace que la netherrack.

### Outil, butin et enchantements

Tous les minerais demandent une **pioche** et ne donnent leur butin qu'avec l'outil minimal
indiqué. Sans l'outil minimal, le bloc ne lâche rien.

| Minerai | Pioche minimale | Butin normal | Toucher de soie | Fortune |
| --- | --- | --- | --- | --- |
| Plomb | Pierre | Plomb brut | Minerai de plomb | Oui (formule des minerais) |
| Titane | Fer | Titane brut | Minerai de titane | Oui (formule des minerais) |
| Nitre | Pierre | Nitre brut | Minerai de nitre | Oui (formule des minerais) |
| Soufre | Pierre | Soufre brut | Minerai de soufre | Oui (formule des minerais) |

Sans Toucher de soie, chaque minerai (pierre ou ardoise profonde) lâche sa **matière première
brute** (plomb brut, titane brut, nitre brut, soufre brut) ; les blocs détruits par une explosion
sont perdus selon la règle vanilla.

## Matières premières, lingots et pépites

Chaque métal existe en trois formes d'objet : **matière première brute**, **lingot** et **pépite**.

| Objet | Identifiant | Obtention | Usage principal |
| --- | --- | --- | --- |
| Plomb brut | `caliberforge:raw_lead` | Minerai de plomb | Fonte en lingot de plomb ; compactage en bloc de plomb brut |
| Titane brut | `caliberforge:raw_titanium` | Minerai de titane | Fonte en lingot de titane ; compactage en bloc de titane brut |
| Soufre brut | `caliberforge:raw_sulfur` | Minerai de soufre | Fonte en lingot de soufre ; compactage en bloc de soufre brut |
| Nitre brut | `caliberforge:raw_nitre` | Minerai de nitre | Fonte en lingot de nitre ; compactage en bloc de nitre brut |
| Lingot de plomb | `caliberforge:lead_ingot` | Fonte du plomb brut ; 9 pépites ; bloc de plomb | Établi d'armurerie, recettes d'armes, cartouches, balles lourdes |
| Lingot de titane | `caliberforge:titanium_ingot` | Fonte du titane brut ; 9 pépites ; bloc de titane | Toutes les armes, balles lourdes |
| Lingot de soufre | `caliberforge:sulfur_ingot` | Fonte du soufre brut ; 9 pépites ; bloc de soufre | Poudre à canon améliorée |
| Lingot de nitre | `caliberforge:nitre_ingot` | Fonte du nitre brut ; 9 pépites ; bloc de nitre | Poudre à canon améliorée |
| Pépite de plomb | `caliberforge:lead_nugget` | 1 lingot de plomb en donne 9 | Balles de calibre léger (table de craft et établi d'armurerie) |
| Pépite de titane | `caliberforge:titanium_nugget` | 1 lingot de titane en donne 9 | Compactage en lingot de titane |
| Pépite de soufre | `caliberforge:sulfur_nugget` | 1 lingot de soufre en donne 9 | Compactage en lingot de soufre |
| Pépite de nitre | `caliberforge:nitre_nugget` | 1 lingot de nitre en donne 9 | Compactage en lingot de nitre |

### Fonte

| Ingrédient | Résultat | Four | Haut-fourneau | Expérience |
| --- | --- | --- | --- | --- |
| Plomb brut | Lingot de plomb | 10 s | 5 s | 0,7 |
| Titane brut | Lingot de titane | 10 s | 5 s | 0,7 |
| Soufre brut | Lingot de soufre | 10 s | 5 s | 0,7 |
| Nitre brut | Lingot de nitre | 10 s | 5 s | 0,7 |

## Blocs bruts et blocs de stockage

Les **blocs bruts** compactent les matières premières ; les **blocs de stockage** compactent les
lingots. Les deux se rangent en grille 3 × 3 et se décompactent en 9 objets (recette sans forme).

| Bloc | Identifiant | Recette | Décompactage | Pioche minimale |
| --- | --- | --- | --- | --- |
| Bloc de plomb brut | `caliberforge:raw_lead_block` | 9 plombs bruts | 9 plombs bruts | Pierre |
| Bloc de titane brut | `caliberforge:raw_titanium_block` | 9 titanes bruts | 9 titanes bruts | Fer |
| Bloc de soufre brut | `caliberforge:raw_sulfur_block` | 9 soufres bruts | 9 soufres bruts | Pierre |
| Bloc de nitre brut | `caliberforge:raw_nitre_block` | 9 nitres bruts | 9 nitres bruts | Pierre |
| Bloc de plomb | `caliberforge:lead_block` | 9 lingots de plomb | 9 lingots de plomb | Pierre |
| Bloc de titane | `caliberforge:titanium_block` | 9 lingots de titane | 9 lingots de titane | Diamant |
| Bloc de soufre | `caliberforge:sulfur_block` | 9 lingots de soufre | 9 lingots de soufre | Pierre |
| Bloc de nitre | `caliberforge:nitre_block` | 9 lingots de nitre | 9 lingots de nitre | Pierre |

Recette générique d'un bloc (brut ou de stockage) :

```
X X X
X X X
X X X
```

`X` = la matière à compacter (matière brute ou lingot). Résultat : 1 bloc.

## Établi d'armurerie

Bloc d'artisanat propre au mod : il sert à fabriquer les **armes** et les **munitions améliorées**.
Il se mine à la pioche (aucun niveau de pioche n'est exigé) et se récupère toujours.

| Bloc | Identifiant | Recette | Usage |
| --- | --- | --- | --- |
| Établi d'armurerie | `caliberforge:armory_bench` | Voir la grille ci-dessous | Ouvrir l'interface de fabrication d'armes et de munitions |

```
I L I
L W L
G L G
```

`I` = lingot de fer · `L` = lingot de plomb · `W` = établi (table de craft vanilla) ·
`G` = poudre à canon améliorée.

Résultat : 1 établi d'armurerie. La page [Établi d'armurerie](Etabli-d-armurerie.md) décrit son
interface et toutes ses recettes.

## À quoi sert chaque matériau ?

| Matériau | Utilité |
| --- | --- |
| **Plomb** | Cœur de l'armurerie : carcasses d'armes, balles légères, cartouches, balles lourdes, établi d'armurerie et blocs de stockage |
| **Titane** | Armes avancées : présent dans les 4 armes et dans les balles lourdes ; le bloc de titane demande une pioche en diamant |
| **Soufre** | Uniquement la poudre à canon améliorée (et ses blocs de stockage) |
| **Nitre** | Uniquement la poudre à canon améliorée (et ses blocs de stockage) |
| **Pépites de plomb** | Balles de calibre léger (les autres pépites servent surtout à recompacter des lingots) |

Voir aussi : [Munitions](Munitions.md) · [Armes](Armes.md) · [Établi d'armurerie](Etabli-d-armurerie.md)
