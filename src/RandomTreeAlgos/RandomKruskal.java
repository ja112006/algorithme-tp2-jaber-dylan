package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class RandomKruskal extends AbstractTreeGenerator {
    public RandomKruskal() {
        super("kruskal", "3.1 Poids aléatoires + Kruskal (Union-Find)", false);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        ArrayList<Edge> edges = g.edges();
        int m = edges.size();
        double[] w = new double[m];
        Integer[] order = new Integer[m];
        for (int i = 0; i < m; i++) {
            w[i] = rnd.nextDouble();
            order[i] = i;
        }
        Arrays.sort(order, (x, y) -> Double.compare(w[x], w[y]));
        UnionFind uf = new UnionFind(g.upperBound);
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        for (int i = 0; i < m && tree.size() < g.order - 1; i++) {
            Edge e = edges.get(order[i]);
            if (uf.union(e.source, e.dest)) tree.add(e);
        }
        return tree;
    }
}
