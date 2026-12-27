package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Random;

/**
 * 3.2 (variantes) : parcours en largeur / en profondeur / en largeur par niveaux,
 * où l'ordre des arcs sortants est aléatoire.
 * 
 *     BFS : les arcs sortants d'un sommet sont mélangés avant d'entrer dans la file ;
 *     DFS : idem avec une pile ;
 *     LEVEL : on mélange ensemble tous les arcs sortants des sommets d'un même niveau.
 */
public class RandomOrderSearch extends AbstractTreeGenerator {
    public enum Kind { BFS, DFS, LEVEL }

    private final Kind kind;

    public RandomOrderSearch(Kind kind) {
        super(kind == Kind.BFS ? "rbfs" : kind == Kind.DFS ? "rdfs" : "rbfs-level",
                kind == Kind.BFS ? "3.2 Largeur, arcs sortants mélangés par sommet"
                        : kind == Kind.DFS ? "3.2 Profondeur, arcs sortants mélangés par sommet"
                        : "3.2 Largeur, arcs mélangés par niveau entier",
                false);
        this.kind = kind;
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        int start = randomVertex(g, rnd);
        return kind == Kind.LEVEL ? levels(g, start, rnd) : queueOrStack(g, start, rnd);
    }

    private ArrayList<Edge> queueOrStack(Graph g, int start, Random rnd) {
        BitSet reached = new BitSet(g.upperBound);
        ArrayDeque<Arc> frontier = new ArrayDeque<>();
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        reached.set(start);
        push(g, start, reached, frontier, rnd);
        while (tree.size() < g.order - 1 && !frontier.isEmpty()) {
            Arc a = frontier.pollFirst(); // file (BFS) ou pile (DFS)
            int v = a.getDest();
            if (reached.get(v)) continue;
            reached.set(v);
            tree.add(a.support);
            push(g, v, reached, frontier, rnd);
        }
        return tree;
    }

    /** BFS : ajout en queue (offerLast) ; DFS : ajout en tête (offerFirst), on lit toujours en tête. */
    private void push(Graph g, int v, BitSet reached, ArrayDeque<Arc> frontier, Random rnd) {
        ArrayList<Arc> arcs = new ArrayList<>(g.outArcs(v).size());
        for (Arc a : g.outArcs(v)) if (!reached.get(a.getDest())) arcs.add(a);
        Collections.shuffle(arcs, rnd);
        if (kind == Kind.BFS) for (Arc a : arcs) frontier.offerLast(a);
        else for (Arc a : arcs) frontier.offerFirst(a);
    }

    private ArrayList<Edge> levels(Graph g, int start, Random rnd) {
        BitSet reached = new BitSet(g.upperBound);
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        ArrayList<Integer> level = new ArrayList<>();
        level.add(start);
        reached.set(start);
        while (!level.isEmpty()) {
            ArrayList<Arc> arcs = new ArrayList<>();
            for (int u : level)
                for (Arc a : g.outArcs(u)) if (!reached.get(a.getDest())) arcs.add(a);
            Collections.shuffle(arcs, rnd);
            ArrayList<Integer> next = new ArrayList<>();
            for (Arc a : arcs) {
                int v = a.getDest();
                if (reached.get(v)) continue;
                reached.set(v);
                tree.add(a.support);
                next.add(v);
            }
            level = next;
        }
        return tree;
    }
}
