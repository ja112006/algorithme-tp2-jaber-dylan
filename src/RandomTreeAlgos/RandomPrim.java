package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * 3.1 : poids i.i.d. uniformes dans [0,1] sur les arêtes, puis arbre couvrant de
 * poids minimum par l'algorithme de Prim (tas binaire). O(m log m).
 * 
 * Les poids sont tirés paresseusement : un arc n'entre dans la frontière que si
 * sa destination n'est pas atteinte, et une même arête n'y entre jamais deux fois
 * (ses deux extrémités seraient alors atteintes), donc un tirage par arc pushé
 * équivaut à un poids i.i.d. par arête.
 */
public class RandomPrim extends AbstractTreeGenerator {
    public RandomPrim() {
        super("prim", "3.1 Poids aléatoires + Prim (tas binaire)", false);
    }

    private static final class Item implements Comparable<Item> {
        final double w;
        final Arc arc;
        Item(double w, Arc arc) { this.w = w; this.arc = arc; }
        @Override public int compareTo(Item o) { return Double.compare(w, o.w); }
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        BitSet reached = new BitSet(g.upperBound);
        PriorityQueue<Item> heap = new PriorityQueue<>();
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        int start = randomVertex(g, rnd);
        reached.set(start);
        push(g, start, reached, heap, rnd);
        while (tree.size() < g.order - 1 && !heap.isEmpty()) {
            Arc a = heap.poll().arc;
            int v = a.getDest();
            if (reached.get(v)) continue;
            reached.set(v);
            tree.add(a.support);
            push(g, v, reached, heap, rnd);
        }
        return tree;
    }

    private static void push(Graph g, int v, BitSet reached, PriorityQueue<Item> heap, Random rnd) {
        for (Arc a : g.outArcs(v))
            if (!reached.get(a.getDest())) heap.add(new Item(rnd.nextDouble(), a));
    }
}
