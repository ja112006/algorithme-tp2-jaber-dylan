package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.Random;

/** Référence déterministe : parcours en largeur (fourni) depuis le premier sommet. */
public class BaselineBFS extends AbstractTreeGenerator {
    public BaselineBFS() {
        super("bfs", "Référence : parcours en largeur non randomisé (déterministe)", false);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        for (Arc a : BreadthFirstSearch.generateTree(g, g.nextVertex(0))) tree.add(a.support);
        return tree;
    }
}
