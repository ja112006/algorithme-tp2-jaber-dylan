package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.Random;

/** Référence déterministe : parcours en profondeur depuis le premier sommet. */
public class BaselineDFS extends AbstractTreeGenerator {
    public BaselineDFS() {
        super("dfs", "Référence : parcours en profondeur non randomisé (déterministe)", false);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        for (Arc a : DepthFirstSearch.generateTree(g, g.nextVertex(0))) tree.add(a.support);
        return tree;
    }
}
