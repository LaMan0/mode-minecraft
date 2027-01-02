# Combat et contrôles

## Commandes

| Action | Commande |
| --- | --- |
| Viser | Maintenir le **clic droit** avec une arme en main |
| Tirer | **Clic gauche** (un clic = un tir pour le pistolet, le fusil à pompe et le fusil de précision ; maintenir pour la mitraillette) |
| Recharger | `R` (configurable dans Options → Commandes → catégorie **Caliber & Forge**) |
| Ouvrir l'établi d'armurerie | Clic droit sur le bloc |
| Changer d'objet / utiliser un autre objet | Commandes vanilla habituelles |

Avec une arme dans la **main principale**, le clic gauche ne frappe pas au corps à corps et ne
casse pas les blocs : il sert uniquement à tirer. Le clic droit sur un coffre, une porte ou
l'établi d'armurerie ouvre toujours le bloc comme d'habitude. L'arme doit être tenue dans la main
principale pour viser et tirer.

## Viser (clic droit maintenu)

Maintenir le clic droit épaule l'arme :

- **Pose épaulée** : le modèle 3D de l'arme remonte progressivement du coin bas-droit (ou bas-gauche
  pour un joueur gaucher) vers le **centre de l'écran**. L'arme reste d'aplomb (canon dans l'axe du
  regard) et sa mire arrive exactement sur le réticule. Elle redescend quand vous relâchez le
  bouton.
- **Zoom du champ de vision** : ×0,85 pour le pistolet, la mitraillette et le fusil à pompe ;
  ×0,9 pour le fusil de précision (la lunette grossit ensuite le centre de la vue, soit ×0,4 au
  total à travers la lentille).
- **Lunette de visée (fusil de précision)** : en visant, c'est la lunette du modèle 3D du fusil
  lui-même qui monte jusqu'à l'œil, sans fondu au noir : l'oculaire carré en métal sombre et sa
  lentille bleu cyan, posés sur le fusil, grandissent et avancent jusqu'au centre de l'écran en
  environ 0,45 s. Quand la lentille occupe la vue, le fusil laisse place à cet oculaire à l'œil,
  reproduit d'après le modèle (cadre carré gris, lèvre de verre bleu cyan, ouverture carrée au
  centre) : la vue y est grossie avec une déformation de barillet, de fines franges colorées sur
  les bords et un bord assombri. Le réticule est gravé dans la lunette : croix fine, poteaux épais,
  graduations de tir et de vent, et point central bleu clair exactement au centre de l'écran, là où
  partent les balles. Un bref éclat de verre masque le passage du modèle 3D à la vue grossie. Le
  décor autour de l'oculaire reste visible, flouté et assombri. En relâchant le clic droit, la
  lunette se retire de l'œil, redevient celle du fusil 3D et le fusil redescend (il reste épaulé
  tant que la lunette n'est pas revenue).
- **Dispersion divisée par deux** : 0,8° → 0,4° (pistolet), 2,5° → 1,25° (mitraillette),
  cône de 8° → 4° (fusil à pompe), 0,05° → 0,025° (fusil de précision).
- La visée s'interrompt toute seule si vous ouvrez un écran (inventaire, coffre…) ou pendant un
  rechargement ; l'arme redescend alors à sa position normale.
- On peut **viser et tirer en même temps** : maintenir le clic droit et cliquer (ou maintenir) le
  clic gauche.

## Tirer (clic gauche)

- **Pistolet tactique, fusil à pompe, fusil de précision** : un clic = un tir. La cadence propre à
  l'arme (0,3 s, 1,1 s, 1,75 s) s'applique : un clic pendant la cadence ne déclenche rien.
- **Mitraillette** : maintenir le clic gauche envoie une balle toutes les 2 ticks (10 tirs/s) tant
  qu'il reste des munitions.
- **Chargeur vide** : le clic gauche suivant lance automatiquement un rechargement s'il reste des
  munitions dans l'inventaire.
- **Pendant un rechargement**, impossible de tirer.
- Chaque tir applique un **recul** à la caméra : la vue monte vite au moment du tir (jusqu'au
  recul complet de l'arme), puis redescend progressivement jusqu'à revenir exactement sur la
  visée d'avant le tir (environ une seconde et demie pour un tir isolé). En rafale de
  mitraillette, la vue monte tant que la gâchette est tenue (jusqu'à 8°), puis redescend dès que
  vous relâchez.
- Le tir utilise la direction du regard au moment où le serveur valide le coup ; les balles
  partent du canon, légèrement en avant des yeux.

## Recharger

- Touche **`R`** par défaut (modifiable dans les commandes du jeu, catégorie *Caliber & Forge*).
- Le rechargement consomme les **munitions correspondantes** de l'inventaire à la fin du
  rechargement (toutes les piles du bon type sont additionnées).
- Un rechargement ne démarre que si le chargeur n'est pas plein et qu'il reste au moins une
  munition du bon type (sinon un simple clic métallique retentit).
- Pendant le rechargement : chaque arme joue son propre son de rechargement (chargeur du pistolet,
  chargeur et culasse de la mitraillette, insertion des cartouches puis pompe du fusil à pompe,
  culasse du fusil de précision), la barre sous l'objet montre la progression et la barre d'action
  affiche le temps restant.
- À la fin, le chargeur est rempli au maximum avec les munitions disponibles et un clic métallique
  signale que l'arme est prête.

## HUD et retours à l'écran

| Élément | Ce qu'il affiche |
| --- | --- |
| Barre d'action (au-dessus de la barre d'objets) | Nom de l'arme, munitions du chargeur (`x / y`), réserve totale de munitions du bon type ; état « Rechargement… » ; messages « Appuie sur R pour recharger » ou « Plus de munitions » |
| Barre sous l'objet (remplace la durabilité) | Chargeur restant (vert → rouge quand il baisse) ou progression du rechargement (orange) |
| Infobulle de l'arme (survol dans l'inventaire) | Dégâts, munitions, chargeur, cadence, temps de rechargement, particularité et rappel des commandes (clic droit : viser · clic gauche : tirer) |
| Effets de tir | Petit éclair et fines volutes de fumée à la sortie du canon, balles traçantes lumineuses avec halo de bloom (ambre, ou bleu blanc pour le fusil de précision), recul de la caméra (montée puis retour à la visée), son de tir propre à chaque arme |
| Impacts | Petites étincelles (et un peu de poussière sur les blocs), claquement discret d'impact |

## Dégâts et projectiles

| Arme | Type de dégâts | Dégâts | Particularités |
| --- | --- | --- | --- |
| Pistolet tactique | `caliberforge:pistol_bullet` | 6 | Projectile rapide sans gravité |
| Mitraillette | `caliberforge:smg_bullet` | 4 | Rafale de 10 balles/s, chaque balle compte |
| Fusil à pompe | `caliberforge:shotgun_pellet` | 5 × 6 plombs | Cône de 6 plombs, portée ≈ 28 blocs |
| Fusil de précision | `caliberforge:sniper_bullet` | 24 | Ignore les armures et les enchantements de protection |

- Tous les projectiles sont des projectiles de dégâts (`is_projectile`), volent **sans gravité ni
  ralentissement** et disparaissent au premier impact ou après leur durée de vie.
- Tous ignorent la **période d'invulnérabilité** après un coup (`bypasses_cooldown`) : plusieurs
  balles rapprochées infligent bien tous leurs dégâts.
- Les messages de mort utilisent le nom de l'arme utilisée (par exemple « X a été abattu par Y avec
  Pistolet tactique »).

## Conseils de combat

- **Pistolet** : visez au clic droit pour doubler la précision ; parfait pour économiser les
  munitions.
- **Mitraillette** : gardez le clic gauche enfoncé à moyenne portée ; visez pour resserrer la
  dispersion, mais la réserve de balles part très vite.
- **Fusil à pompe** : réservez-le aux distances courtes (moins de 15 blocs) et utilisez la visée
  pour concentrer les plombs.
- **Fusil de précision** : installez-vous à distance, visez (lunette de visée, zoom ×0,4 à travers
  la lentille) et placez une balle par cible ; les cibles en armure ne résistent pas à ses 24 dégâts.
- **Accroupi** : réduit votre silhouette et vous permet de viser ou tirer dans la même posture
  (le zoom vient toujours du clic droit, pas de l'accroupissement).
- **Multijoueur** : le serveur et le client doivent tous deux avoir Caliber & Forge et Fabric API.

## Guide de l'armurier

Un livre écrit, le **Guide de l'armurier** (`caliberforge:guide_book`), est donné dans l'inventaire
de chaque joueur lors de sa première arrivée dans un monde. Un clic droit l'ouvre sur un écran de
livre illustré : ses 23 pages résument les armes, munitions, minerais, blocs, l'établi d'armurerie,
les crafts et les commandes, et chaque page montre sous le texte une image des objets à utiliser,
des blocs et de la disposition des recettes.
On peut aussi l'obtenir dans l'onglet créatif ou avec `/give @s caliberforge:guide_book`.

Voir aussi : [Armes](Armes.md) · [Munitions](Munitions.md) · [Établi d'armurerie](Etabli-d-armurerie.md)
