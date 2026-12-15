# ICSlime

Mini-projet 2 de CS-107, par Selim et Adam.

## Lancer le jeu

Lancer `main` dans `ch.epfl.cs107.Play`. La partie commence dans `DarkAnteroom`.

## Le jeu

Une tempête a séparé deux slimes inséparables. Le joueur incarne l'un d'eux et doit retrouver
son âme sœur au Paradise. En chemin, il change de taille avec des fragments, pousse des blocs,
active des plaques de pression et des leviers, et affronte des vagues de monstres.
On gagne en retrouvant l'âme sœur ; on perd quand le slime n'a plus de fragment rouge.

## Contrôles (clavier AZERTY)

- `Z` `Q` `S` `D` : se déplacer.
- Maintenir une direction (0,5 s) contre une pierre, un bloc ou un levier : faire exploser la pierre,
  pousser le bloc, basculer le levier.
- `J` : attaquer (portée et effet selon le type de slime).
- `R`, `G`, `B` : lancer un fragment rouge, vert ou bleu (il en reste toujours au moins un de chaque).
- `Entrée` : phrase suivante d'un dialogue. `Échap` : fermer tout le dialogue.
  Pendant un dialogue, le jeu est figé.
- `P` : pause.
- `E` : recommencer la partie, y compris depuis les écrans GAME OVER et VICTORY.
- Triche : `T` change de type de slime ; `M` fait apparaître un monstre (dans `DiamondLand` seulement).

## Scénario

Au lancement, un dialogue raconte comment une tempête de ténèbres a séparé notre slime de son âme sœur.
Il glisse aussi une énigme sur trois leviers.

Le slime se réveille dans la **DarkAnteroom**. Il y ramasse des pièces, fait exploser des pierres et
collecte des fragments pour changer de taille, ce qui lui permet de pousser les blocs et de se faufiler
dans les couloirs. Pour avancer, il pose un bloc sur la plaque de pression en (4,10), puis marche
lui-même sur celle en (7,11), qui ne réagit qu'aux slimes. Le grand portail en (14,14) s'ouvre alors
vers **Island**. Un petit téléporteur en (2,2) mène aussi à **DiamondLand**.

**DiamondLand** est un losange de neige au milieu de l'eau, avec un arbre, un igloo et un rocher qui
change de forme à chaque partie. Trois leviers, en (13,8), (14,8) et (15,8), offrent un raccourci vers
Island à qui a bien écouté l'énigme. Gauche baissé, milieu levé et droite baissé ouvrent un
téléporteur en (8,14). Céder à la voix pressante et tout baisser déclenche au contraire une vague de
monstres difficile. Le téléporteur en (10,6) ramène à la DarkAnteroom.

Sur **Island**, le slime doit prendre exactement la bonne taille pour recouvrir la plaque 2x2 en (11,9).
Le portail en (14,15) apparaît alors et reste ouvert ; il mène à **BattleField**.

Sur **BattleField**, la plaque en (5,9) déclenche une première vague de monstres. Une fois celle-ci
vaincue, la plaque en (15,20) en déclenche une seconde, plus difficile. Quand elle tombe à son tour,
un portail s'ouvre en (11,19) vers le **Paradise**.

Au **Paradise**, le slime retrouve enfin son âme sœur. En la regardant, un cœur apparaît au-dessus
d'elle et deux bébés slimes naissent à ses côtés. Quelques secondes plus tard, un dernier dialogue
célèbre les retrouvailles, puis l'écran VICTORY s'affiche.

Si le slime perd son dernier fragment rouge, il meurt et l'écran GAME OVER apparaît. Dans les deux
cas, `E` relance la partie.

## Extensions

Slimes non jouables (âme sœur et bébés), leviers, dialogues, pause et écrans de fin, barres de vie
des monstres, clignotement pendant l'immunité. Leur conception est décrite dans `CONCEPTION.md`.

## Fichiers JSON

Les fichiers fournis sont utilisés tels quels. Dans la légende, `rock_N` désigne l'image numéro N
des rochers, donc la variante d'indice N−1 (images numérotées à partir de 1).
