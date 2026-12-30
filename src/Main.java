import Experiments.GraphFactory;
import Experiments.Stats;
import Graph.*;
import Graphics.Labyrinth;
import GraphClasses.Grid;
import RandomTreeAlgos.*;

import javax.swing.JFrame;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Génération aléatoire d'arbres couvrants : point d'entrée en ligne de commande.
 * Voir « java Main --help ».
 */
public class Main {

    private static final String HELP = String.join("\n",
            "Usage : java Main [options]",
            "  -g  <graphe>     " + GraphFactory.USAGE + "   (défaut grid:60:40)",
            "  -a  <algos>      noms séparés par des virgules, ou « all » (défaut wilson)",
            "  -n  <entier>     nombre d'arbres générés par algorithme (défaut 10)",
            "  -seed <entier>   graine du générateur aléatoire (défaut : aléatoire)",
            "  -warmup <entier> arbres générés avant la mesure des temps, pour chauffer la JVM (défaut 2)",
            "  -flips <réel>    facteur de flips pour l'algorithme « flips » (défaut "
                    + Algorithms.DEFAULT_FLIP_FACTOR + ")",
            "  -img <fichier>   (grille) enregistre l'image PNG du dernier arbre ; si plusieurs",
            "                   algorithmes, le nom de l'algorithme est inséré avant l'extension",
            "  -show            (grille) affiche le dernier arbre dans une fenêtre",
            "  -csv             sortie CSV au lieu du tableau",
            "  -list            liste les algorithmes disponibles",
            "  -h, --help       cette aide");

    public static void main(String[] argv) throws Exception {
        String graphSpec = "grid:60:40";
        String algoSpec = "wilson";
        int samples = 10;
        int warmup = 2;
        Long seed = null;
        double flipFactor = Algorithms.DEFAULT_FLIP_FACTOR;
        String img = null;
        boolean show = false, csv = false;

        try {
            for (int i = 0; i < argv.length; i++) {
                switch (argv[i]) {
                    case "-g": graphSpec = argv[++i]; break;
                    case "-a": algoSpec = argv[++i]; break;
                    case "-n": samples = Integer.parseInt(argv[++i]); break;
                    case "-warmup": warmup = Integer.parseInt(argv[++i]); break;
                    case "-seed": seed = Long.parseLong(argv[++i]); break;
                    case "-flips": flipFactor = Double.parseDouble(argv[++i]); break;
                    case "-img": img = argv[++i]; break;
                    case "-show": show = true; break;
                    case "-csv": csv = true; break;
                    case "-list": listAlgorithms(); return;
                    case "-h": case "--help": System.out.println(HELP); return;
                    default: throw new IllegalArgumentException("option inconnue : " + argv[i]);
                }
            }
            if (samples < 1) throw new IllegalArgumentException("-n doit être >= 1");
            if (warmup < 0) throw new IllegalArgumentException("-warmup doit être >= 0");
        } catch (ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
            System.err.println("Erreur : " + (e instanceof ArrayIndexOutOfBoundsException
                    ? "valeur manquante après une option" : e.getMessage()));
            System.err.println(HELP);
            System.exit(2);
            return;
        }

        long usedSeed = seed != null ? seed : System.nanoTime();
        Random rnd = new Random(usedSeed);
        GraphFactory.Instance inst;
        ArrayList<TreeGenerator> gens;
        try {
            inst = GraphFactory.parse(graphSpec, rnd);
            gens = selectAlgorithms(algoSpec, flipFactor);
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur : " + e.getMessage());
            System.exit(2);
            return;
        }
        Graph graph = inst.graph;

        if (!csv) {
            System.out.printf("Graphe : %s (%d sommets, %d arêtes) — %d arbre(s) par algorithme — graine %d%n%n",
                    inst.label, graph.order, graph.edgeCount(), samples, usedSeed);
            System.out.printf("%-16s %-17s %-17s %-22s %9s %9s %9s %10s%n", "algorithme",
                    "diamètre", "excentr. moy.", "Wiener", "feuilles", "degré 2", "degré 3", "ms/arbre");
        } else {
            System.out.println("algorithme;diametre;ecart_diametre;excentricite;wiener;feuilles_pct;deg2_pct;deg3_pct;ms_par_arbre");
        }

        for (TreeGenerator gen : gens) {
            Stats stats = new Stats();
            ArrayList<Edge> last = null;
            for (int w = 0; w < warmup; w++) gen.generate(graph, rnd); // chauffe la JVM, non mesuré
            for (int s = 0; s < samples; s++) {
                long t0 = System.nanoTime();
                ArrayList<Edge> tree = gen.generate(graph, rnd);
                stats.addTime(System.nanoTime() - t0);
                if (!TreeChecker.isSpanningTree(graph, tree))
                    throw new IllegalStateException(gen.name() + " a produit un arbre invalide !");
                stats.update(new RootedTree(tree, graph.nextVertex(0)), graph.order);
                last = tree;
            }
            printRow(gen, stats, csv);
            if (inst.grid != null && last != null) {
                if (img != null) saveImage(inst.grid, last, imagePath(img, gen.name(), gens.size() > 1));
                if (show) showGrid(inst.grid, last, gen.name());
            }
        }
        if ((img != null || show) && inst.grid == null)
            System.err.println("(-img et -show ne concernent que les grilles)");
    }

    // ----------------------------------------------------------------- aide

    private static void listAlgorithms() {
        for (TreeGenerator t : Algorithms.all().values())
            System.out.printf("%-16s %s%s%n", t.name(), t.description(),
                    t.isUniform() ? "  [uniforme]" : "");
    }

    private static ArrayList<TreeGenerator> selectAlgorithms(String spec, double flipFactor) {
        Map<String, TreeGenerator> all = Algorithms.all(flipFactor);
        ArrayList<TreeGenerator> res = new ArrayList<>();
        if (spec.equals("all")) {
            res.addAll(all.values());
            return res;
        }
        for (String name : spec.split(",")) {
            TreeGenerator t = all.get(name.trim());
            if (t == null)
                throw new IllegalArgumentException("algorithme inconnu « " + name
                        + " ». Disponibles : " + String.join(", ", all.keySet()));
            res.add(t);
        }
        return res;
    }

    private static void printRow(TreeGenerator gen, Stats st, boolean csv) {
        Locale l = Locale.ROOT;
        if (csv) {
            System.out.println(String.format(l, "%s;%.2f;%.2f;%.3f;%.0f;%.2f;%.2f;%.2f;%.2f",
                    gen.name(), st.mean(0), st.stdDev(0), st.mean(1), st.mean(2),
                    st.mean(3), st.mean(4), st.mean(5), st.millisPerTree()));
            return;
        }
        System.out.println(String.format(l, "%-16s %-17s %-17.2f %-22s %8.2f%% %8.2f%% %8.2f%% %10.2f",
                gen.name(),
                String.format(l, "%.1f ± %.1f", st.mean(0), st.stdDev(0)),
                st.mean(1),
                String.format(l, "%.0f ± %.0f", st.mean(2), st.stdDev(2)),
                st.mean(3), st.mean(4), st.mean(5), st.millisPerTree()));
    }

    // ------------------------------------------------------------ images

    private static String imagePath(String base, String algo, boolean several) {
        if (!several) return base;
        int dot = base.lastIndexOf('.');
        return dot < 0 ? base + "-" + algo : base.substring(0, dot) + "-" + algo + base.substring(dot);
    }

    private static Labyrinth makeLabyrinth(Grid grid, ArrayList<Edge> tree) {
        RootedTree rooted = new RootedTree(tree, 0);
        Labyrinth laby = new Labyrinth(grid, rooted);
        laby.setStyleBalanced();
        laby.setShapeSmoothSmallNodes();
        for (Edge e : tree) laby.addEdge(e);
        laby.drawLabyrinth();
        return laby;
    }

    /** Écrit un PNG sans ouvrir de fenêtre (fonctionne en mode headless). */
    private static void saveImage(Grid grid, ArrayList<Edge> tree, String path) {
        try {
            makeLabyrinth(grid, tree).saveImage(path);
            System.err.println("image enregistrée : " + path);
        } catch (IOException e) {
            System.err.println("impossible d'écrire " + path + " : " + e.getMessage());
        }
    }

    private static void showGrid(Grid grid, ArrayList<Edge> tree, String title)
            throws InterruptedException {
        if (java.awt.GraphicsEnvironment.isHeadless()) {
            System.err.println("Pas d'affichage graphique disponible : utilisez -img.");
            return;
        }
        JFrame window = new JFrame("arbre couvrant — " + title);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.getContentPane().add(makeLabyrinth(grid, tree));
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}
