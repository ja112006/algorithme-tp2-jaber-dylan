package Tests;

import Graph.*;
import GraphClasses.*;
import RandomTreeAlgos.*;

import java.math.BigInteger;
import java.util.Map;
import java.util.Random;

/**
 * Tests statistiques (graines fixes => résultats déterministes) :
 * - Kirchhoff : nombre exact d'arbres couvrants ;
 * - chi-deux d'adéquation à la loi uniforme : les algorithmes annoncés uniformes doivent passer (p > 0,001), les autres doivent être rejetés ;
 * - chi-deux d'homogénéité : Kruskal, Prim, insertion et contraction ont la même loi.
 */

public class TestUniformity {
    static final double ALPHA = 0.001;

    static String fmt(double p) {
        return p < 1e-300 ? "<1e-300" : String.format(java.util.Locale.ROOT, "%.3g", p);
    }

    public static void run() {
        Check.section("Kirchhoff : nombre d'arbres couvrants");
        Check.that(Uniformity.countSpanningTrees(new Complete(5).graph).equals(BigInteger.valueOf(125)), "K5 : 5^3 = 125");
        Check.that(Uniformity.countSpanningTrees(new Complete(8).graph).equals(BigInteger.valueOf(262144)), "K8 : 8^6 = 262144");
        Check.that(Uniformity.countSpanningTrees(new Grid(3, 3).graph).equals(BigInteger.valueOf(192)), "grille 3x3 : 192");
        Check.that(Uniformity.countSpanningTrees(new Grid(2, 2).graph).equals(BigInteger.valueOf(4)), "grille 2x2 : 4");
        Check.that(Uniformity.countSpanningTrees(new Grid(4, 4).graph).equals(BigInteger.valueOf(100352)), "grille 4x4 : 100352");
        Check.that(Uniformity.countSpanningTrees(TestAlgorithms.multigraph()).equals(BigInteger.valueOf(5)), "multigraphe : 5");
        Check.that(Uniformity.countSpanningTrees(TestAlgorithms.diamond()).equals(BigInteger.valueOf(8)), "diamant : 8");

        Check.section("Uniformité (chi-deux, p > " + ALPHA + " attendu pour les algorithmes uniformes)");
        Random r = new Random(99);
        Graph[] graphs = {new Complete(5).graph, new Grid(3, 3).graph, new Lollipop(6, r).graph,
                TestAlgorithms.multigraph(), TestAlgorithms.diamond()};
        String[] names = {"K5", "grille 3x3", "sucette 6", "multigraphe", "diamant"};
        int[] perTree = {400, 400, 400, 2000, 3000};

        Map<String, TreeGenerator> algos = Algorithms.all();
        for (TreeGenerator gen : algos.values()) {
            if (gen.name().equals("bfs") || gen.name().equals("dfs")) continue; // déterministes
            for (int gi = 0; gi < graphs.length; gi++) {
                Uniformity.Result res = Uniformity.test(gen, graphs[gi], perTree[gi], 2024 + gi);
                if (gen.isUniform()) {
                    Check.that(res.pValue > ALPHA && res.distinct == res.trees,
                            gen.name() + " uniforme sur " + names[gi] + " (p=" + fmt(res.pValue) + ")");
                }
            }
        }
        // les non-uniformes sont rejetés là où le biais est net (grille 3x3, K5)
        for (String n : new String[]{"kruskal", "prim", "insertion", "contraction", "search", "rbfs",
                "rdfs", "rbfs-level", "vertex-deletion"}) {
            Uniformity.Result res = Uniformity.test(algos.get(n), graphs[1], 400, 31337);
            Check.that(res.pValue < 1e-6,
                    n + " rejeté comme non uniforme sur la grille 3x3 (p=" + fmt(res.pValue) + ")");
        }

        // diamant : Kruskal donne 2/15 à quatre arbres et 7/60 aux quatre autres (calcul exact)
        Uniformity.Result dk = Uniformity.test(algos.get("kruskal"), graphs[4], 3000, 77);
        Check.that(dk.pValue < 1e-6, "kruskal rejeté sur le diamant (p=" + fmt(dk.pValue) + ")");

        Check.section("Homogénéité : Kruskal = Prim = insertion = contraction (même loi)");
        for (String n : new String[]{"prim", "insertion", "contraction"}) {
            double p = Uniformity.homogeneityPValue(algos.get("kruskal"), algos.get(n), graphs[1], 400, 555);
            Check.that(p > ALPHA, "kruskal ~ " + n + " sur la grille 3x3 (p=" + fmt(p) + ")");
        }
        double pDiff = Uniformity.homogeneityPValue(algos.get("kruskal"), algos.get("wilson"), graphs[1], 400, 555);
        Check.that(pDiff < 1e-6, "kruskal != wilson (p=" + fmt(pDiff) + ")");
    }

    /** Tableau complet des p-valeurs (utilisé pour le README) : java Tests.TestUniformity */
    public static void main(String[] args) {
        Random r = new Random(99);
        Graph[] graphs = {new Complete(5).graph, new Grid(3, 3).graph, new Lollipop(6, r).graph,
                TestAlgorithms.multigraph(), TestAlgorithms.diamond()};
        String[] names = {"K5 (125 arbres)", "grille 3x3 (192)", "sucette 6 (16)", "multigraphe (5)", "diamant (8)"};
        int[] perTree = {400, 400, 400, 2000, 3000};
        System.out.printf("%-16s", "algorithme");
        for (String n : names) System.out.printf(" %-18s", n);
        System.out.println();
        for (TreeGenerator gen : Algorithms.all().values()) {
            if (gen.name().equals("bfs") || gen.name().equals("dfs")) continue;
            System.out.printf("%-16s", gen.name());
            for (int gi = 0; gi < graphs.length; gi++) {
                Uniformity.Result res = Uniformity.test(gen, graphs[gi], perTree[gi], 2024 + gi);
                System.out.printf(" p=%-8s %-7s", fmt(res.pValue), res.distinct + "/" + res.trees);
            }
            System.out.println();
        }

        // Robustesse vis-à-vis de la graine : chi-deux moyen sur 12 graines (attendu = df = 124)
        System.out.println("\nK5, 12 graines différentes : chi-deux moyen (attendu 124 si uniforme)");
        for (String n : new String[]{"aldous-broder", "wilson", "flips", "cycles"}) {
            double sum = 0;
            for (long sd = 1; sd <= 12; sd++)
                sum += Uniformity.test(Algorithms.all().get(n), graphs[0], 400, sd * 7919).chi2;
            System.out.printf(java.util.Locale.ROOT, "  %-14s %.1f%n", n, sum / 12);
        }
    }
}
