package Tests;

import Graph.*;
import GraphClasses.*;
import RandomTreeAlgos.UnionFind;

import java.util.Random;

/** Tests de Graph, UnionFind et des classes de graphes. */
public class TestGraph {
    public static void run() {
        Check.section("Graph / UnionFind / classes de graphes");

        // ---- construction de base
        Graph g = new Graph(4);
        Check.equal(4, g.order, "ordre initial");
        Check.equal(4, g.upperBound, "upperBound initial");
        Edge e01 = new Edge(0, 1, 0), e12 = new Edge(1, 2, 0), e23 = new Edge(2, 3, 0);
        g.addEdge(e01); g.addEdge(e12); g.addEdge(e23);
        Check.equal(3, g.edgeCount(), "3 arêtes");
        Check.equal(2, g.degree(1), "degré de 1");
        Check.equal(1, g.degree(0), "degré de 0");
        Check.that(g.isConnected(), "chemin connexe");
        Check.equal(3, g.edges().size(), "edges() sans doublon");
        Check.equal(2, g.outEdges(2).length, "outEdges compat. prototype");
        boolean ok = true;
        for (Arc a : g.outArcs(1)) ok &= a.getSource() == 1 && a.support.oppositeExtremity(1) == a.getDest();
        Check.that(ok, "chaque arc sortant de 1 part de 1 et mène à l'autre extrémité");
        Check.equal(1, g.inArcs(0).size(), "arcs entrants de 0");

        // ---- boucles et arêtes parallèles (multigraphe)
        Graph m = new Graph(3);
        Edge a = new Edge(0, 1, 0), b = new Edge(0, 1, 0), loop = new Edge(2, 2, 0), c = new Edge(1, 2, 0);
        m.addEdge(a); m.addEdge(b); m.addEdge(loop); m.addEdge(c);
        Check.equal(4, m.edgeCount(), "multigraphe : 4 arêtes");
        Check.equal(2, m.degree(0), "arêtes parallèles comptées séparément");
        Check.equal(2, m.degree(2), "boucle = 1 arc + arête vers 1");
        Check.equal(4, m.edges().size(), "edges() avec boucle et parallèles");
        Check.that(m.isConnected(), "multigraphe connexe");

        // ---- suppression de sommets
        Graph h = g.copy();
        h.deleteVertex(1);
        Check.equal(3, h.order, "ordre après suppression");
        Check.equal(4, h.upperBound, "upperBound conservé");
        Check.that(!h.isVertex(1) && h.isVertex(0), "isVertex après suppression");
        Check.equal(1, h.edgeCount(), "il ne reste que {2,3}");
        Check.that(!h.isConnected(), "supprimer 1 déconnecte le chemin");
        Check.equal(0, h.degree(0), "0 isolé");
        Check.equal(3, g.edgeCount(), "la copie ne modifie pas l'original");
        h.deleteVertex(1); // idempotent
        Check.equal(3, h.order, "suppression idempotente");
        h.addVertex(1);
        Check.equal(4, h.order, "ressusciter un sommet");
        h.ensureVertex(7);
        Check.equal(8, h.upperBound, "ensureVertex agrandit");
        Check.equal(5, h.order, "ensureVertex ajoute un sommet");
        Check.equal(5, h.vertices().length, "vertices()");

        // ---- Union-Find
        UnionFind uf = new UnionFind(6);
        Check.equal(6, uf.components(), "6 classes");
        Check.that(uf.union(0, 1) && uf.union(1, 2), "unions");
        Check.that(!uf.union(0, 2), "0 et 2 déjà liés");
        Check.that(uf.connected(0, 2) && !uf.connected(0, 3), "connected");
        Check.equal(4, uf.components(), "4 classes");
        UnionFind big = new UnionFind(200000);
        for (int i = 1; i < 200000; i++) big.union(i - 1, i); // chaîne : pas de débordement de pile
        Check.equal(1, big.components(), "200000 sommets chaînés");
        Check.that(big.connected(0, 199999), "connexité sur grande chaîne");

        // ---- classes de graphes
        Grid grid = new Grid(5, 4);
        Check.equal(20, grid.graph.order, "grille : sommets");
        Check.equal(5 * 3 + 4 * 4, grid.graph.edgeCount(), "grille 5x4 : arêtes");
        Check.that(grid.graph.isConnected(), "grille connexe");
        Complete k = new Complete(7);
        Check.equal(21, k.graph.edgeCount(), "K7 : 21 arêtes");
        Random rnd = new Random(1);
        Graph er = new ErdosRenyi(60, 4f, rnd).graph;
        Check.that(er.isConnected() && er.order == 60, "Erdős–Rényi connexe");
        Graph lol = new Lollipop(12, rnd).graph;
        Check.equal(12, lol.order, "sucette : sommets");
        Check.that(lol.isConnected(), "sucette connexe");
        // reproductibilité
        Graph er1 = new ErdosRenyi(30, 3f, new Random(9)).graph, er2 = new ErdosRenyi(30, 3f, new Random(9)).graph;
        Check.equal(er1.edgeCount(), er2.edgeCount(), "ErdosRenyi reproductible avec la même graine");
        Check.that(new Graph(0).order == 0 && new Graph(1).isConnected(), "graphes triviaux");
    }
}

