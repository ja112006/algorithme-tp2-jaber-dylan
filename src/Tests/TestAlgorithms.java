package Tests;

import Graph.*;
import GraphClasses.*;
import RandomTreeAlgos.*;

import java.util.ArrayList;
import java.util.Random;

/** Chaque algorithme doit toujours rendre un arbre couvrant du graphe, quel que soit le graphe. */
public class TestAlgorithms {

    private static Graph cycle(int n) {
        Graph g = new Graph(n);
        for (int i = 0; i < n; i++) g.addEdge(new Edge(i, (i + 1) % n, 0));
        return g;
    }

    private static Graph path(int n) {
        Graph g = new Graph(n);
        for (int i = 0; i + 1 < n; i++) g.addEdge(new Edge(i, i + 1, 0));
        return g;
    }

    /** Triangle dont l'arête {0,1} est doublée, + boucle sur 2 : 5 arbres couvrants. */
    public static Graph multigraph() {
        Graph g = new Graph(3);
        g.addEdge(new Edge(0, 1, 0));
        g.addEdge(new Edge(0, 1, 0));
        g.addEdge(new Edge(1, 2, 0));
        g.addEdge(new Edge(0, 2, 0));
        g.addEdge(new Edge(2, 2, 0));
        return g;
    }

    /** « Diamant » : deux triangles accolés par {1,2} ; 8 arbres couvrants. */
    public static Graph diamond() {
        Graph g = new Graph(4);
        g.addEdge(new Edge(0, 1, 0));
        g.addEdge(new Edge(0, 2, 0));
        g.addEdge(new Edge(1, 2, 0));
        g.addEdge(new Edge(1, 3, 0));
        g.addEdge(new Edge(2, 3, 0));
        return g;
    }

    public static void run() {
        Check.section("Algorithmes : validité des arbres produits");
        Random seed = new Random(7);
        String[] names = {"K9", "grille 6x5", "grille 1x8 (chemin)", "Erdős–Rényi 50", "sucette 14",
                "cycle C8", "multigraphe", "K2", "sommet isolé"};
        Graph[] graphs = {
                new Complete(9).graph, new Grid(6, 5).graph, new Grid(1, 8).graph,
                new ErdosRenyi(50, 3f, seed).graph, new Lollipop(14, seed).graph,
                cycle(8), multigraph(), path(2), new Graph(1)};

        for (TreeGenerator gen : Algorithms.all().values()) {
            for (int gi = 0; gi < graphs.length; gi++) {
                Graph g = graphs[gi];
                boolean valid = true;
                for (int rep = 0; rep < 25 && valid; rep++) {
                    ArrayList<Edge> t = gen.generate(g, seed);
                    valid = TreeChecker.isSpanningTreeOf(g, t);
                }
                Check.that(valid, gen.name() + " sur " + names[gi] + " : arbre couvrant valide");
            }

            // sur un arbre, le seul arbre couvrant est le graphe lui-même
            Graph p = path(10);
            ArrayList<Edge> t = gen.generate(p, seed);
            Check.that(t.size() == 9 && TreeChecker.isSpanningTreeOf(p, t),
                    gen.name() + " sur un chemin rend le chemin");

            // graphe non connexe : refusé proprement
            Graph disc = new Graph(4);
            disc.addEdge(new Edge(0, 1, 0));
            disc.addEdge(new Edge(2, 3, 0));
            Check.throwsIllegalArgument(() -> gen.generate(disc, new Random(1)),
                    gen.name() + " refuse un graphe non connexe");

            // reproductibilité : même graine => même arbre
            Graph g = graphs[1];
            ArrayList<Edge> t1 = gen.generate(g, new Random(42)), t2 = gen.generate(g, new Random(42));
            Check.that(t1.equals(t2) || sameEdges(t1, t2), gen.name() + " reproductible (même graine)");
        }

        // sommets supprimés : l'arbre doit couvrir exactement les sommets vivants
        Graph h = new Complete(8).graph;
        h.deleteVertex(3);
        h.deleteVertex(5);
        for (TreeGenerator gen : Algorithms.all().values()) {
            ArrayList<Edge> t = gen.generate(h, seed);
            boolean noDead = true;
            for (Edge e : t) noDead &= h.isVertex(e.source) && h.isVertex(e.dest);
            Check.that(noDead && TreeChecker.isSpanningTree(h, t),
                    gen.name() + " gère un graphe dont des sommets ont été supprimés");
        }

        // articulation : un chemin 0-1-2-3 a pour sommets d'articulation 1 et 2
        boolean[] art = VertexDeletion.articulationPoints(path(4));
        Check.that(!art[0] && art[1] && art[2] && !art[3], "points d'articulation d'un chemin");
        boolean[] artC = VertexDeletion.articulationPoints(cycle(5));
        boolean none = true;
        for (boolean b : artC) none &= !b;
        Check.that(none, "un cycle n'a pas de sommet d'articulation");
        boolean[] artS = VertexDeletion.articulationPoints(new Lollipop(9, new Random(3)).graph);
        int n = 0;
        for (boolean b : artS) if (b) n++;
        Check.equal(3, n, "sucette(9) : 3 sommets d'articulation (les 3 derniers du chemin)");
    }

    private static boolean sameEdges(ArrayList<Edge> a, ArrayList<Edge> b) {
        if (a.size() != b.size()) return false;
        java.util.Set<Edge> sa = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        sa.addAll(a);
        for (Edge e : b) if (!sa.contains(e)) return false;
        return true;
    }
}
