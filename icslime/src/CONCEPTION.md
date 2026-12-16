# Conception

## 1. Modifications et choix personnels

- **Changement d'aire** : le joueur ne donne pas au jeu la porte qu'il traverse (objet modifiable).
  Il expose seulement `isPassingDoor`, `getDoorDestination` et `getDoorArrival`.
- **Fichiers JSON** : `player_spawn` est relatif à `terrain_spawn`, comme les acteurs du tableau
  `terrain`. Le fichier est lu une seule fois dans `ICSlimeArea.begin`, juste avant `createArea` :
  ainsi, aucune aire concrète n'a à le lire elle-même dans son `createArea`.
- **Portail d'Island** : son signal est `PersistentSignal(plaque)`. Pour entrer dans le portail 2x2,
  le slime doit quitter la plaque 2x2 : sans persistance, le portail se refermerait.
- **Vagues** : rayon de 2 cases (constante `WAVE_RADIUS`), soit une zone de 5x5 cases. Elle est assez
  grande pour les 4 monstres d'une vague difficile (la plus nombreuse), même si quelques cellules
  sont occupées, et assez petite pour que les monstres apparaissent groupés près de ce qui les
  déclenche (plaque ou leviers).
- **Obstacles structuraux** : le `Sprite` prend la largeur et la hauteur de son `SpriteConfig`, et non
  celles du `Type` comme dans l'exemple de l'énoncé. Avec celles du `Type` (1x1 pour un arbre),
  l'image serait réduite à une case et l'ancre fournie (par exemple −0,9) la décalerait sur la case
  voisine.
- **Reset** : il relance aussi le dialogue d'accueil, comme au premier lancement ; `Échap` le passe.

## 2. Classes ajoutées (hors extensions)

- `ICSlimeCollectable` (`icslime.actor.collectable`) : classe abstraite mère de `Coin` et `Fragment`.
  Elle regroupe ce qu'ils ont en commun : une cellule, traversable, contact seulement, disparition
  quand on la ramasse.
- `CellUtils` (`icslime.actor.util`) : calcule les cellules d'un rectangle. Utilisée par `Obstacle`,
  `PressurePlate`, `Teleporter`, le slime et `MonsterWave`, pour ne pas répéter la double boucle.

## 3. Extensions

- **Slimes non jouables** : `NonPlayableSlime` (`icslime.actor`), classe abstraite qui hérite
  d'`AreaEntity`, avec deux sous-classes, `FriendlySlime` et `BabySlime`. Ce n'est pas un
  `FragmentedCharacter` : ces slimes ne se déplacent pas, n'ont pas de fragments et ne subissent
  pas de dégâts. `FriendlySlime.meet()` enregistre les bébés dans son aire. Le joueur mémorise sa
  victoire (`hasWon()`), et `ICSlime` la consulte pour terminer la partie.
- **Leviers** : `Lever` (`icslime.actor`) hérite d'`AreaEntity` et implémente `Logic`. Dans
  `DiamondLand`, les leviers se combinent avec les signaux fournis (`MultipleAnd`, `Not`). Le joueur
  les bascule avec `consumePush`, comme les pierres et les blocs.
- **Interactions** : deux méthodes par défaut ont été ajoutées à `ICSlimeInteractionHandler`,
  `interactWith(FriendlySlime)` et `interactWith(Lever)`. Seul le gestionnaire du joueur les redéfinit.
- **Dialogues, pause et fin de partie** : gérés dans `ICSlime`, avec le `Dialog` fourni, un
  `ICSlimeMenu` (`setPauseMenu`, `requestPause`) et un `Cooldown` pour le délai de fin.
  `ICSlimeMenu` (`icslime.handler`) est une sous-classe de `PauseMenu` qui affiche un texte au
  centre ; elle se ferme avec `P` pour la pause, mais pas pour GAME OVER et VICTORY. Deux touches
  ont été ajoutées à `KeyBindings` : `NEXT_DIALOG` et `SKIP_DIALOG`.
- **Barres de vie** : un attribut `Health` (classe fournie) dans `Monster`.

## Annexe : réponses aux questions

1. **Pacman** : le moteur fait déjà tout ce qui est commun aux jeux sur grille. Il construit la
   grille à partir d'une image, déplace les acteurs case par case, gère les aires et les passages
   de l'une à l'autre. Il détecte aussi qui touche qui (contact) et qui voit qui (à distance), puis
   appelle les bonnes méthodes d'interaction. Pour un Pacman, il suffirait de définir ce qui est
   propre au jeu :
   - les types de cellules (murs non traversables, couloirs) ;
   - Pacman, un `Interactor` contrôlé au clavier ;
   - les pac-gommes, que Pacman ramasse par contact ;
   - les fantômes, qui repèrent Pacman à distance ;
   - une interface de gestionnaire d'interactions (méthodes vides par défaut) et un gestionnaire par
     `Interactor`, qui dit ce qui se passe quand Pacman touche une gomme ou un fantôme ;
   - le jeu et ses aires.
2. **Type énuméré pour les fragments** : une sous-classe se justifie quand elle se comporte
   autrement. Or tous les fragments s'animent, se ramassent et se lancent de la même façon ; seules
   des données changent (couleur, effet sur la taille). Trois sous-classes seraient trois copies du
   même code. Il faudrait en plus tester le type réel d'un fragment pour savoir quoi compter.
   L'énumération décrit un ensemble fini de catégories et s'utilise directement :
   - comme clé de l'inventaire (`Map<FragmentType, Integer>`) ;
   - pour trouver la touche de lancer (`throwKey(type)`) ;
   - pour tirer une catégorie au hasard (`randomEnumValue`).
3. **Test sur `SoftBody`** : pour qu'un fragment lancé puisse partager sa case avec le slime, la
   cellule doit savoir qui a le droit de cohabiter.
   - Tester les classes concrètes (`ICSlimePlayer`, `FragmentProjectile`) lierait la cellule à toute
     la hiérarchie des acteurs : il faudrait la modifier à chaque nouvel acteur concerné, au risque
     d'en oublier un.
   - `SoftBody` décrit une capacité (« je peux partager ma case »), pas la nature d'un objet. Un
     nouvel acteur l'acquiert en implémentant l'interface, et `canEnter` ne change jamais.
4. **Enregistrer les `Tile`** : seule une aire peut enregistrer des acteurs, mais seule la grille
   connaît ses cellules. `ICSlimeBehavior` offre donc une méthode de visibilité paquetage,
   `registerActors(Area area)`. Dans `begin`, quand la grille est générée, `ICSlimeArea` l'appelle
   juste après `setBehavior`, en se passant elle-même. La méthode crée un `Tile` par cellule,
   construit à partir de sa cellule (qui ne donne que le nom de son image).
   - La grille ne garde aucune référence à l'aire : elle la reçoit en paramètre le temps de l'appel.
   - Les cellules et leur masque ne sortent jamais de la grille.
   - La visibilité paquetage limite l'appel aux classes du paquetage `area`.
