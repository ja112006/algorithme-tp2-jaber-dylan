package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Random;

/**
 * 3.2 : parcours « à frontière aléatoire » 
 *  À chaque étape, l'arc extrait est tiré uniformément dans la
 * frontière. Les arcs menant à un sommet déjà atteint sont inutiles : on ne les
 * empile pas, et on rejette ceux devenus inutiles à l'extraction (conditionnellement
 * à être utile, le tirage reste uniforme parmi les arcs utiles).
 */
public class RandomFrontierSearch extends AbstractTreeGenerator {
    public RandomFrontierSearch() {
        super("search", "3.2 Parcours à frontière aléatoire (arc tiré uniformément)", false);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        BitSet reached = new BitSet(g.upperBound);
        ArrayList<Arc> frontier = new ArrayList<>();
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        int start = randomVertex(g, rnd);
        reached.set(start);
        push(g, start, reached, frontier);
        while (tree.size() < g.order - 1 && !frontier.isEmpty()) {
            int i = rnd.nextInt(frontier.size());
            Arc a = frontier.get(i);
            frontier.set(i, frontier.get(frontier.size() - 1)); // suppression en O(1)
            frontier.remove(frontier.size() - 1);
            int v = a.getDest();
            if (reached.get(v)) continue;
            reached.set(v);
            tree.add(a.support);
            push(g, v, reached, frontier);
        }
        return tree;
    }

    private static void push(Graph g, int v, BitSet reached, ArrayList<Arc> frontier) {
        for (Arc a : g.outArcs(v)) if (!reached.get(a.getDest())) frontier.add(a);
    }
}
