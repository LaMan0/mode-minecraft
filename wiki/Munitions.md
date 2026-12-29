# Munitions

Caliber & Forge ajoute une poudre à canon améliorée et **trois types de munitions**. Chaque type
correspond à des armes précises et se fabrique soit à la **table de craft** (petit lot), soit à
l'[établi d'armurerie](Etabli-d-armurerie.md) (lot plus grand).

## Poudre à canon améliorée

Ingrédient de base de l'armurerie (établi, armes, balles lourdes améliorées).

| Objet | Identifiant | Recette (table de craft, sans forme) | Résultat |
| --- | --- | --- | --- |
| Poudre à canon améliorée | `caliberforge:enhanced_gunpowder` | Poudre à canon + lingot de soufre + lingot de nitre + charbon (ou charbon de bois) | 2 |

**Où l'utiliser :**

- craft de l'[établi d'armurerie](Etabli-d-armurerie.md) ;
- craft des **4 armes** à l'établi d'armurerie ;
- recette d'armurerie des **balles lourdes de précision**.

## Balles de calibre léger

Munitions du **pistolet tactique** et de la **mitraillette**.

| Atelier | Recette | Résultat |
| --- | --- | --- |
| Table de craft (sans forme) | Pépite de plomb + pépite de fer + poudre à canon | 8 balles |
| Établi d'armurerie | Grille ci-dessous | 16 balles |

```
L G L
```

`L` = pépite de plomb · `G` = poudre à canon.

## Cartouches de fusil à pompe

Munitions du **fusil à pompe**.

| Atelier | Recette | Résultat |
| --- | --- | --- |
| Table de craft (sans forme) | Lingot de plomb + papier + poudre à canon | 4 cartouches |
| Établi d'armurerie | Grille ci-dessous | 6 cartouches |

```
L P L
G P G
```

`L` = lingot de plomb · `P` = papier · `G` = poudre à canon.

## Balles lourdes de précision

Munitions du **fusil de précision**.

| Atelier | Recette | Résultat |
| --- | --- | --- |
| Table de craft (sans forme) | Lingot de titane + lingot de plomb + poudre à canon | 4 balles |
| Établi d'armurerie | Grille ci-dessous | 6 balles |

```
. T .
L P L
. G .
```

`T` = lingot de titane · `L` = lingot de plomb · `P` = papier · `G` = poudre à canon améliorée ·
`.` = case vide.

## Récapitulatif

| Munition | Identifiant | Armes | Table de craft | Établi d'armurerie |
| --- | --- | --- | --- | --- |
| Balles de calibre léger | `caliberforge:light_rounds` | Pistolet tactique, mitraillette | 8 pour 1 pépite de plomb + 1 pépite de fer + 1 poudre | 16 pour 2 pépites de plomb + 1 poudre |
| Cartouches de fusil à pompe | `caliberforge:shotgun_shells` | Fusil à pompe | 4 pour 1 lingot de plomb + 1 papier + 1 poudre | 6 pour 2 lingots de plomb + 2 papiers + 2 poudres |
| Balles lourdes de précision | `caliberforge:heavy_rounds` | Fusil de précision | 4 pour 1 lingot de titane + 1 lingot de plomb + 1 poudre | 6 pour 1 lingot de titane + 2 lingots de plomb + 1 papier + 1 poudre améliorée |

## Rechargement et réserve

- Les munitions sont **consommées dans l'inventaire** au moment où le rechargement se termine : le
  chargeur est rempli avec les munitions correspondantes disponibles (toutes les piles de
  l'inventaire sont additionnées).
- Un chargeur vide se **recharge automatiquement** au clic gauche suivant s'il reste des munitions.
- La touche `R` (configurable) lance le rechargement à tout moment tant que le chargeur n'est pas
  plein.
- La **réserve** affichée dans la barre d'action est le nombre total de munitions du bon type
  présentes dans l'inventaire.

Voir aussi : [Armes](Armes.md) · [Établi d'armurerie](Etabli-d-armurerie.md) ·
[Combat et contrôles](Combat-et-controles.md)
