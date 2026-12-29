package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.Random;

/**
 * 3.9 : suppression de sommets. On choisit un sommet v qui n'est pas un sommet
 * d'articulation (tiré uniformément), une arête incidente e (tirée uniformément,
 * pas une boucle), on supprime v, on obtient récursivement un arbre du graphe
 * restant, et on y ajoute e. (Itératif : v1, v2, ... sont supprimés l'un après
 * l'autre, le dernier sommet restant est la racine.)
 *
 * Les sommets d'articulation sont calculés par un parcours en profondeur
 * itératif (Tarjan) : u != racine DFS est d'articulation s'il a un fils w avec
 * low[w] >= disc[u] ; la racine l'est si elle a au moins 2 fils. Un graphe connexe
 * d'au moins 2 sommets a toujours au moins deux sommets non articulation.
 * Coût : O(n (n+m)).
 */
public class VertexDeletion extends AbstractTreeGenerator {
    public VertexDeletion() {
        super("vertex-deletion", "3.9 Suppression de sommets non articulation", false);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        Graph work = g.copy();
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        int[] candidates = new int[g.upperBound];
        while (work.order > 1) {
            boolean[] articulation = articulationPoints(work);
            int count = 0;
            for (int v = work.nextVertex(0); v >= 0; v = work.nextVertex(v + 1))
                if (!articulation[v]) candidates[count++] = v;
            int v = candidates[rnd.nextInt(count)];
            // arête incidente non boucle, tirée uniformément
            ArrayList<Edge> options = new ArrayList<>();
            for (Edge e : work.incidentEdges(v)) if (e.source != e.dest) options.add(e);
            tree.add(options.get(rnd.nextInt(options.size())));
            work.deleteVertex(v);
        }
        return tree;
    }

    /** Sommets d'articulation d'un graphe connexe (Tarjan, sans récursion). */
    public static boolean[] articulationPoints(Graph g) {
        int ub = g.upperBound;
        int[] disc = new int[ub], low = new int[ub], parent = new int[ub], it = new int[ub];
        int[] stack = new int[ub];
        boolean[] art = new boolean[ub];
        int start = g.nextVertex(0);
        int time = 0, sp = 0, rootChildren = 0;
        disc[start] = low[start] = ++time;
        parent[start] = -1;
        stack[sp++] = start;
        while (sp > 0) {
            int u = stack[sp - 1];
            ArrayList<Arc> out = g.outArcs(u);
            if (it[u] < out.size()) {
                int w = out.get(it[u]++).getDest();
                if (w == u) continue;
                if (disc[w] == 0) {
                    parent[w] = u;
                    disc[w] = low[w] = ++time;
                    stack[sp++] = w;
                    if (u == start) rootChildren++;
                } else if (w != parent[u]) {
                    low[u] = Math.min(low[u], disc[w]);
                }
            } else {
                sp--;
                int p = parent[u];
                if (p != -1) {
                    low[p] = Math.min(low[p], low[u]);
                    if (p != start && low[u] >= disc[p]) art[p] = true;
                }
            }
        }
        if (rootChildren > 1) art[start] = true;
        return art;
    }
}
