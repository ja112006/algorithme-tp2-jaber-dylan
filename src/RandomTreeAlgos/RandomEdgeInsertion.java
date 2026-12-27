package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.Random;

public class RandomEdgeInsertion extends AbstractTreeGenerator {
    public RandomEdgeInsertion() {
        super("insertion", "3.3 Insertion d'arrêtes tirées au hasard (Union-Find)", false);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        ArrayList<Edge> pool = g.edges();
        int left = pool.size();
        UnionFind uf = new UnionFind(g.upperBound);
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        while (tree.size() < g.order - 1 && left > 0) {
            int i = rnd.nextInt(left);
            Edge e = pool.get(i);
            pool.set(i, pool.get(--left));
            if (uf.union(e.source, e.dest)) tree.add(e);
        }
        return tree;
    }
}
