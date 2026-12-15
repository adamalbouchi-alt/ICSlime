# Conception

## 1. Modifications et choix personnels

- **Changement d'aire** : le joueur ne donne pas au jeu la porte qu'il traverse (objet modifiable).
  Il expose seulement `isPassingDoor`, `getDoorDestination` et `getDoorArrival`.
- **Fichiers JSON** : `player_spawn` est relatif à `terrain_spawn` ; `rock_N` donne la variante N−1
  (images numérotées à partir de 1). Le fichier est lu dans `ICSlimeArea.begin`, juste avant
  `createArea`. Une aire sans fichier redéfinit `getPlayerSpawnPosition`.
- **Portail d'Island** : son signal est `PersistentSignal(plaque)`. Pour entrer dans le portail 2x2,
  le slime doit quitter la plaque 2x2 : sans persistance, le portail se refermerait.
- **Seconde vague de BattleField** : `And(PersistentSignal(plaque), Not(premièreVague))`, car l'énoncé
  dit que la plaque « a été activée ». Une vague étant allumée tant qu'elle n'est pas vaincue,
  « vaincue » s'écrit `Not(vague)`.
- **Vagues** : rayon de 2 cases (constante `WAVE_RADIUS`).
- **Fragment lancé** : il est « stoppé » dès qu'il touche un monstre ou ne peut pas entrer dans la
  cellule suivante, puis redevient un fragment ramassable.
- **Combat** : un dommage `NONE` ne devient pas l'effet courant du monstre, mais lui retire un point
  de vie. Un monstre oublie une cible morte.
- **Champ de vision du slime** : hors attaque, les cellules qui font face aux siennes, sans ses
  propres cellules.
- **Touches** : `PLAYER_AZERTY`, et deux touches ajoutées à `KeyBindings` (`NEXT_DIALOG`,
  `SKIP_DIALOG`).
- **Reset** : il relance aussi le dialogue d'accueil, comme au premier lancement ; `Échap` le passe.
- **Tuiles** : 1,1 case de côté, pour éviter des démarcations entre elles.

## 2. Classes ajoutées (hors extensions)

- `ICSlimeCollectable` (`icslime.actor.collectable`) : classe abstraite mère de `Coin` et `Fragment`.
  Elle regroupe ce qu'ils ont en commun : une cellule, traversable, contact seulement, disparition
  quand on la ramasse.
- `CellUtils` (`icslime.actor.util`) : calcule les cellules d'un rectangle. Utilisée par `Obstacle`,
  `PressurePlate`, `Teleporter`, le slime et `MonsterWave`, pour ne pas répéter la double boucle.
- `Monster.Strength` (énumération imbriquée, `icslime.actor.harmful`) : pour chaque niveau de force,
  la pièce lâchée, les points de vie et la portée de détection.
- `MonsterWave.Difficulty` (énumération imbriquée, `icslime.actor`) : le nombre de monstres de chaque
  force pour une difficulté.
- `ICSlimeMenu` (`icslime.handler`) : sous-classe de `PauseMenu` qui affiche un texte au centre.
  Elle se ferme avec `P` pour la pause, mais pas pour GAME OVER et VICTORY.

## 3. Extensions

- **Slimes non jouables** : `NonPlayableSlime` (`icslime.actor`), abstraite, hérite d'`AreaEntity`.
  C'est un slime immobile sur une cellule, non traversable, qui joue son animation de repos.
  Ce n'est pas un `FragmentedCharacter` : il ne se déplace pas, n'a pas de fragments et ne subit
  pas de dégâts.
  - `FriendlySlime`, l'âme sœur, accepte les interactions à distance. Quand le joueur lui fait face,
    elle appelle `meet()` : un cœur animé s'affiche et deux `BabySlime` de type aléatoire
    apparaissent sur les cellules libres à côté. Le joueur passe alors dans l'état « gagné ».
  - `BabySlime` fait la moitié de la taille et n'accepte aucune interaction.
- **Leviers** : `Lever` (`icslime.actor`) hérite d'`AreaEntity` et implémente `Logic`. Il est allumé
  quand il est baissé. Le joueur le bascule en le poussant 0,5 s, avec la même méthode que pour les
  pierres et les blocs (`consumePush`). Dans `DiamondLand`, `MultipleAnd` et `Not` combinent les
  trois leviers pour ouvrir un téléporteur ou déclencher une vague piège.
- **Interactions** : `ICSlimeInteractionHandler` a reçu deux méthodes par défaut,
  `interactWith(FriendlySlime)` et `interactWith(Lever)`.
- **Dialogues** : `ICSlime` utilise le `Dialog` fourni : le dialogue d'accueil au début, celui des
  retrouvailles après la victoire. Tant qu'un dialogue est affiché, le jeu n'est pas mis à jour.
- **Pause et fin de partie** : `ICSlime` installe un `ICSlimeMenu` avec `setPauseMenu`. Après la mort
  ou la victoire, un `Cooldown` de 3 s laisse voir la fin avant GAME OVER ou VICTORY. `E` relance
  la partie même depuis ces écrans.
- **Barres de vie** : chaque `Monster` dessine sa `Health` (classe fournie).
- **Immunité visible** : `ICSlimeCharacter` fait clignoter le personnage pendant son immunité.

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
   `registerActors(Area area)`. Dans `begin`, juste après `setBehavior`, `ICSlimeArea` l'appelle en
   se passant elle-même. La méthode crée un `Tile` par cellule, construit à partir de sa cellule
   (qui ne donne que le nom de son image).
   - La grille ne garde aucune référence à l'aire : elle la reçoit en paramètre le temps de l'appel.
   - Les cellules et leur masque ne sortent jamais de la grille.
   - La visibilité paquetage limite l'appel aux classes du paquetage `area`.
