package RandomTreeAlgos;

import Graph.Edge;
import Graph.Graph;

import java.util.IdentityHashMap;
import java.util.List;

/** Vérifie qu'une liste d'arêtes est bien un arbre couvrant d'un graphe. */
public class TreeChecker {

    /** Vérification structurelle : |V|-1 arêtes, acyclique (donc connexe et couvrant). */
    public static boolean isSpanningTree(Graph g, List<Edge> tree) {
        if (tree.size() != g.order - 1) return false;
        UnionFind uf = new UnionFind(g.upperBound);
        for (Edge e : tree) {
            if (!g.isVertex(e.source) || !g.isVertex(e.dest)) return false;
            if (!uf.union(e.source, e.dest)) return false; // cycle ou boucle
        }
        return true;
    }

    /** Idem + chaque arête appartient bien au graphe (identité d'objet). */
    public static boolean isSpanningTreeOf(Graph g, List<Edge> tree) {
        IdentityHashMap<Edge, Boolean> members = new IdentityHashMap<>();
        for (Edge e : g.edges()) members.put(e, Boolean.TRUE);
        for (Edge e : tree) if (!members.containsKey(e)) return false;
        return isSpanningTree(g, tree);
    }
}
