# TP2 Algorithmique 2 : génération aléatoire d'arbres couvrants (Java)
# Taper "make help" pour la liste des cibles.

# Le nom de votre classe principale
MAINCLASS=Main
## Le chemin vers où vos classes compilées sont installées
INSTALLDIR=out/production/TP3
JARFILE=TP3RandomTrees

SOURCES=$(shell find src -name '*.java')
STAMP=$(INSTALLDIR)/.compiled

# Options JVM : sortie en UTF-8 (accents corrects dans les terminaux ASCII)
JOPTS=-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8
# Pour les cibles qui n'ont pas besoin de fenêtre
HEADLESS=-Djava.awt.headless=true
JAVA=java $(JOPTS)

# Arguments passés au programme :  make exec ARGS="-g grid:50:30 -a wilson -n 5"
ARGS ?=
SEED ?= 2024

.PHONY: all help compile install jar exec demo show test uniformity bench list clean zip zipVerify

all: compile test

help:
    @echo "Cibles disponibles :"
    @echo "  compile     compile les sources dans $(INSTALLDIR)"
    @echo "  jar         construit $(JARFILE).jar"
    @echo "  exec        lance le jar ; options via ARGS=\"...\" (voir 'java -jar $(JARFILE).jar --help')"
    @echo "  demo        démonstration : compare 6 algorithmes sur une grille et écrit resources/demo-*.png"
    @echo "  show        affiche un labyrinthe dans une fenêtre (Wilson, grille 60x40)"
    @echo "  test        tests unitaires + tests statistiques d'uniformité (chi-deux, Kirchhoff)"
    @echo "  uniformity  tableau des p-valeurs du chi-deux pour tous les algorithmes"
    @echo "  bench       refait les expériences du README (résultats dans results/)"
    @echo "  list        liste les algorithmes"
    @echo "  clean       supprime out/, jar et archives"
    @echo "  zip         crée l'archive de rendu (sources, ressources, README, Makefile)"
    @echo "  zipVerify   liste le contenu de l'archive"

# Cible pour compiler (recompile seulement si une source a changé)
compile: $(STAMP)

$(STAMP): $(SOURCES)
    @mkdir -p $(INSTALLDIR)
    javac -g -encoding UTF-8 -d $(INSTALLDIR) $(SOURCES)
    @touch $(STAMP)

# Les classes sont directement compilées dans INSTALLDIR : rien d'autre à installer
install: compile

jar: compile
    @echo "Main-Class: $(MAINCLASS)" > $(INSTALLDIR)/manifest.txt
    jar cfm $(JARFILE).jar $(INSTALLDIR)/manifest.txt -C $(INSTALLDIR) .
    @rm -f $(INSTALLDIR)/manifest.txt
    @echo "créé : $(JARFILE).jar"

# Cible qui explique comment exécuter
exec: jar
    $(JAVA) -jar $(JARFILE).jar $(ARGS)

list: jar
    $(JAVA) -jar $(JARFILE).jar -list

# Démarre automatiquement une démonstration de votre programme
demo: compile
    @mkdir -p resources
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) $(MAINCLASS) -g grid:60:40 \
      -a bfs,kruskal,rbfs,aldous-broder,wilson,flips -n 10 -seed $(SEED) -img resources/demo.png

show: compile
    $(JAVA) -cp $(INSTALLDIR) $(MAINCLASS) -g grid:60:40 -a wilson -n 1 -show

# Exécute automatiquement les tests (le code de retour est non nul en cas d'échec)
test: compile
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) Tests.AllTests

uniformity: compile
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) Tests.TestUniformity

# Expériences du README (quelques minutes)
SCALING_ALGOS=kruskal,insertion,search,aldous-broder,wilson,cycles,flips
bench: compile
    @mkdir -p results
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) Tests.TestUniformity > results/uniformity.txt
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) $(MAINCLASS) -g grid:30:20    -a all -n 300 -seed $(SEED) > results/grid-30x20-n300.txt
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) $(MAINCLASS) -g grid:60:40    -a all -n 30  -seed $(SEED) > results/grid-60x40.txt
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) $(MAINCLASS) -g complete:200  -a all -n 30  -seed $(SEED) > results/complete-200.txt
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) $(MAINCLASS) -g erdos:1000:6  -a all -n 30  -seed $(SEED) > results/erdos-1000.txt
    $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) $(MAINCLASS) -g lollipop:150  -a all -n 30  -seed $(SEED) > results/lollipop-150.txt
    @echo "graphe;n;algorithme;ms_par_arbre" > results/scaling-grid.csv
    @for k in 20 40 80 160; do \
      $(JAVA) $(HEADLESS) -cp $(INSTALLDIR) $(MAINCLASS) -g grid:$$k:$$k -a $(SCALING_ALGOS) -n 5 -seed $(SEED) -csv \
      | tail -n +2 | awk -F';' -v k=$$k '{print "grille " k "x" k ";" k*k ";" $$1 ";" $$9}' >> results/scaling-grid.csv ; \
    done
    @echo "résultats dans results/"

clean:
    rm -rf out
    rm -f *.jar *.zip manifest.txt

# Cible pour créer son rendu de tp
zip:
    moi=$$(whoami) ; rm -f $${moi}_renduTP2.zip ; \
    zip -r $${moi}_renduTP2.zip Makefile README.md .gitignore src resources results pdf .idea tp3-git.iml \
      -x '*.class' -x '*/.DS_Store'

# Cible pour vérifier le contenu de son rendu de tp
zipVerify:
    moi=$$(whoami) ; unzip -l $${moi}_renduTP2.zip
