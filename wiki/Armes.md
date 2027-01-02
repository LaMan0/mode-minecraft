# Armes

Caliber & Forge ajoute **4 armes à feu**, toutes fabriquées à l'[établi d'armurerie](Etabli-d-armurerie.md).
Elles tirent de vrais projectiles sans gravité, avec du recul et leurs propres effets de bouche, de fumée et sons (tir et rechargement distincts pour chaque arme). En vol, chaque balle laisse une **tracante lumineuse avec bloom** : un halo de lumière autour de la balle et une traînée qui s'estompe derrière elle (ambre pour le pistolet, la mitraillette et le fusil à pompe ; bleu blanc pour le fusil de précision).

## Vue d'ensemble

| Arme | Identifiant | Munitions | Chargeur | Dégâts | Cadence | Rechargement | Zoom en visée | Rôle |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Pistolet tactique | `caliberforge:tactical_pistol` | Balles légères | 12 | 6 | 0,3 s par tir (3,3 tirs/s) | 1,4 s | ×0,85 | Polyvalent, précis, recul modéré |
| Mitraillette (SMG) | `caliberforge:smg` | Balles légères | 30 | 4 | 10 tirs/s (tir continu) | 2,1 s | ×0,85 | Très haute cadence, courte et moyenne portée |
| Fusil à pompe | `caliberforge:pump_shotgun` | Cartouches | 6 | 5 × 6 plombs (30 max) | 1,1 s par tir | 2,6 s | ×0,85 | Dégâts massifs à bout portant, cône de 6 plombs |
| Fusil de précision | `caliberforge:sniper_rifle` | Balles lourdes | 4 | 24 | 1,75 s par tir | 3,2 s | ×0,4 (lentille) | Longue portée, perce-armures et enchantements, lunette de visée |

Toutes les armes partagent les mêmes règles : **clic gauche** pour tirer, **clic droit maintenu**
pour viser (pose épaulée, zoom et dispersion divisée par deux), **`R`** pour recharger. Voir
[Combat et contrôles](Combat-et-controles.md).

Chaque arme possède un **modèle 3D** visible dans les mains (première et troisième personne, main
droite comme gauche) et une icône 2D dans l'inventaire.

## Pistolet tactique

Arme de départ idéale dès le milieu de partie : précise, rapide à recharger, avec un recul contenu.

| Caractéristique | Valeur |
| --- | --- |
| Munitions | Balles de calibre léger (`caliberforge:light_rounds`) |
| Chargeur | 12 coups |
| Dégâts par balle | 6 |
| Cadence | 1 tir par clic, 0,3 s entre deux tirs (3,3 tirs/s) |
| Rechargement | 1,4 s |
| Vitesse du projectile | 4,0 blocs/tick (portée pratique ≈ 160 blocs) |
| Dispersion | 0,8° (0,4° en visée) |
| Recul | 1,8° |
| Zoom en visée | ×0,85 |

**Craft — établi d'armurerie :**

```
. T .
T T T
L G L
```

`T` = lingot de titane · `L` = lingot de plomb · `G` = poudre à canon améliorée.

Coût : 4 lingots de titane + 2 lingots de plomb + 1 poudre à canon améliorée → 1 pistolet tactique.

**Utilité et conseils :** arme fiable pour toutes les situations ; en visant (clic droit), la
dispersion est divisée par deux, ce qui permet de toucher des cibles éloignées avec un clic par
balle.

## Mitraillette (SMG)

La plus grande cadence du mod : **10 coups par seconde** tant que le clic gauche est maintenu.

| Caractéristique | Valeur |
| --- | --- |
| Munitions | Balles de calibre léger (`caliberforge:light_rounds`) |
| Chargeur | 30 coups |
| Dégâts par balle | 4 |
| Cadence | Automatique : 1 balle toutes les 2 ticks (10 tirs/s) |
| Rechargement | 2,1 s |
| Vitesse du projectile | 4,4 blocs/tick (portée pratique ≈ 154 blocs) |
| Dispersion | 2,5° (1,25° en visée) |
| Recul | 0,7° par balle |
| Zoom en visée | ×0,85 |

**Craft — établi d'armurerie :**

```
T T T
T T T
L G L
```

`T` = lingot de titane · `L` = lingot de plomb · `G` = poudre à canon améliorée.

Coût : 6 lingots de titane + 2 lingots de plomb + 1 poudre à canon améliorée → 1 mitraillette.

**Utilité et conseils :** vide 30 balles en 3 secondes : idéale à courte et moyenne portée, contre
les groupes ou pour arroser un passage. Le chargeur se vide très vite : prévoyez beaucoup de
balles légères et visez (clic droit) pour resserrer la dispersion.

## Fusil à pompe

Arme de corps à corps : chaque tir envoie **6 plombs** de 5 dégâts chacun (30 dégâts si tout
touche), répartis dans un cône de 8°.

| Caractéristique | Valeur |
| --- | --- |
| Munitions | Cartouches de fusil à pompe (`caliberforge:shotgun_shells`) |
| Chargeur | 6 coups |
| Dégâts | 5 par plomb × 6 plombs (30 au maximum) |
| Cadence | 1 tir par clic, 1,1 s entre deux tirs |
| Rechargement | 2,6 s |
| Vitesse des plombs | 2,8 blocs/tick (portée pratique ≈ 28 blocs) |
| Dispersion | Cône de 8° par plomb (4° en visée) |
| Recul | 5,5° (fort) |
| Zoom en visée | ×0,85 |

**Craft — établi d'armurerie :**

```
L L L
T T T
L G L
```

`L` = lingot de plomb · `T` = lingot de titane · `G` = poudre à canon améliorée.

Coût : 5 lingots de plomb + 3 lingots de titane + 1 poudre à canon améliorée → 1 fusil à pompe.

**Utilité et conseils :** décisif à bout portant (couloirs, grottes, intérieurs) ; les plombs
disparaissent après une courte distance, inutile de viser loin. Le recul est important : attendez
que le canon se stabilise entre deux tirs. Viser réduit le cône de moitié pour concentrer les
plombs sur une cible proche.

## Fusil de précision

L'arme la plus puissante : **24 dégâts** par balle, des projectiles très rapides (tracante bleu
blanc) et une **lunette de visée** : en visant, la lunette du modèle 3D du fusil (oculaire carré en
métal sombre, lentille bleu cyan) quitte la pose épaulée, grandit et avance jusqu'à l'œil en
environ 0,45 s. Elle devient alors le viseur : même cadre carré gris, même lèvre de verre bleu cyan
et ouverture carrée au centre où la vue est grossie (×0,4 au total) avec une déformation de
barillet et de fines franges colorées ; le réticule est gravé dans la lunette (croix fine, poteaux
épais, graduations de tir et de vent, point central bleu clair) et le décor autour de l'oculaire
reste visible, flouté et assombri.

| Caractéristique | Valeur |
| --- | --- |
| Munitions | Balles lourdes de précision (`caliberforge:heavy_rounds`) |
| Chargeur | 4 coups |
| Dégâts par balle | 24 |
| Cadence | 1 tir par clic, 1,75 s entre deux tirs |
| Rechargement | 3,2 s |
| Vitesse du projectile | 8,0 blocs/tick (portée pratique ≈ 800 blocs) |
| Dispersion | 0,05° (quasi nulle) |
| Recul | 4,0° (la vue monte au tir puis redescend d'elle-même) |
| Zoom en visée | ×0,4 à travers la lentille (le plus fort du mod), ou ×0,9 pour le décor autour |
| Particularités | Les dégâts **ignorent les armures** et les **enchantements de protection** ; en visée, la lunette du modèle 3D du fusil monte jusqu'à l'œil puis devient le viseur (cadre carré gris, lèvre de verre bleu cyan, vue carrée grossie, réticule et point bleu clair au centre, décor visible autour) |

**Craft — établi d'armurerie :**

```
T T T
L T T
L G L
```

`T` = lingot de titane · `L` = lingot de plomb · `G` = poudre à canon améliorée.

Coût : 5 lingots de titane + 3 lingots de plomb + 1 poudre à canon améliorée → 1 fusil de précision.

**Utilité et conseils :** élimine les cibles lourdement protégées (armure en diamant, Protection,
Résistance) et couvre de très longues distances. Le temps de rechargement (3,2 s) et la cadence
lente (1,75 s) punissent les tirs manqués : visez avec le clic droit (lunette de visée, zoom ×0,4 à
travers la lentille) et tirez balle par balle. On peut viser et tirer accroupi comme debout ; être accroupi réduit
seulement votre silhouette.

## Projectiles et dégâts

| Projectile | Identifiant de l'entité | Arme | Vitesse | Durée de vie | Portée maximale théorique |
| --- | --- | --- | --- | --- | --- |
| Balle de pistolet | `caliberforge:pistol_bullet` | Pistolet tactique | 4,0 blocs/tick | 40 ticks (2 s) | ≈ 160 blocs |
| Balle de mitraillette | `caliberforge:smg_bullet` | Mitraillette | 4,4 blocs/tick | 35 ticks (1,75 s) | ≈ 154 blocs |
| Plomb de fusil à pompe | `caliberforge:shotgun_pellet` | Fusil à pompe | 2,8 blocs/tick | 10 ticks (0,5 s) | ≈ 28 blocs |
| Balle de précision | `caliberforge:sniper_bullet` | Fusil de précision | 8,0 blocs/tick | 100 ticks (5 s) | ≈ 800 blocs |

- Les projectiles volent **en ligne droite, sans gravité ni ralentissement**.
- Ils disparaissent au premier impact (entité ou bloc) ou à la fin de leur durée de vie.
- Tous les dégâts des armes à feu **ignorent la période d'invulnérabilité** après un coup : chaque
  balle d'une rafale compte.
- Les dégâts du fusil de précision ignorent les armures et les enchantements de protection.
- Les impacts produisent de petites étincelles (et un peu de poussière sur les blocs) ainsi qu'un claquement discret.

Voir aussi : [Munitions](Munitions.md) · [Établi d'armurerie](Etabli-d-armurerie.md) ·
[Combat et contrôles](Combat-et-controles.md)
