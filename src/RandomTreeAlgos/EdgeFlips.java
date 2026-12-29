package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * 3.7 : flips successifs. L'arbre est codé par parentEdge[v] (arête vers le père,
 * null pour la racine r). Un flip : on tire une arête e=(r,u) incidente à la racine
 * dans G ; si e est une boucle on ne fait rien ; sinon on retire l'arête
 * parentEdge[u] (qui est sur l'unique cycle de T+e), on fait de e l'arête-père de
 * r, et la racine devient u. Chaque flip est en O(1).
 *
 * Point de départ :un arbre BFS (très peu aléatoire). Le nombre de flips est {flipFactor * n * (1 + ln n)}.
 */
public class EdgeFlips extends AbstractTreeGenerator {
    private final double flipFactor;

    public EdgeFlips(double flipFactor) {
        super("flips", "3.7 Flips successifs depuis un arbre BFS (uniforme à la limite)", true);
        this.flipFactor = flipFactor;
    }

    public long numberOfFlips(int n) {
        return (long) Math.ceil(flipFactor * n * (1 + Math.log(n)));
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        int root = randomVertex(g, rnd);
        Edge[] parentEdge = new Edge[g.upperBound];
        for (Arc a : BreadthFirstSearch.generateTree(g, root)) parentEdge[a.getDest()] = a.support;

        long flips = numberOfFlips(g.order);
        int r = root;
        for (long i = 0; i < flips; i++) {
            Arc a = randomOutArc(g, r, rnd);
            int u = a.getDest();
            if (u == r) continue;        // boucle
            parentEdge[r] = a.support;   // e devient l'arête-père de l'ancienne racine
            parentEdge[u] = null;        // l'ancienne arête-père de u quitte l'arbre
            r = u;
        }
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        for (int v = g.nextVertex(0); v >= 0; v = g.nextVertex(v + 1))
            if (parentEdge[v] != null) tree.add(parentEdge[v]);
        return tree;
    }
}

