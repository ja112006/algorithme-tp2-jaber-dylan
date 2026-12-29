package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * 3.5 : contraction d'arêtes. On tire une arête e uniformément parmi les arêtes
 * qui ne sont pas des boucles, on la retient dans l'arbre et on la contracte ; on
 * recommence dans le multigraphe obtenu (boucles et arêtes parallèles autorisées)
 * jusqu'à n'avoir plus qu'un sommet. Te ∪ {e} est un arbre couvrant de G.
 *
 * Implémentation : la contraction est réellement effectuée, sur des tableaux
 * d'extrémités mutables (ends A[], B[]) et des listes d'incidence par sommet.
 * Contracter e=(x,y) revient à fusionner la liste du plus petit des deux sommets
 * dans celle de l'autre (petit dans grand, donc O(m log m) au total) en
 * renommant les extrémités ; les arêtes devenues des boucles (e elle-même et ses
 * parallèles) sont retirées du tableau des arêtes vivantes en O(1).
 *
 * A savoir quue la loi obtenue est la même que pour Kruskal à poids aléatoires
 * (un ordre aléatoire des arêtes), donc non uniforme.
 */
public class EdgeContraction extends AbstractTreeGenerator {
    public EdgeContraction() {
        super("contraction", "3.5 Contraction d'arêtes aléatoires (multigraphe)", false);
    }

    /** Liste d'entiers extensible. */
    private static final class IntList {
        int[] data = new int[4];
        int size = 0;
        void add(int x) {
            if (size == data.length) data = Arrays.copyOf(data, 2 * size);
            data[size++] = x;
        }
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        ArrayList<Edge> edges = g.edges();
        int m = edges.size();
        int[] a = new int[m], b = new int[m];
        IntList[] inc = new IntList[g.upperBound];
        for (int v = g.nextVertex(0); v >= 0; v = g.nextVertex(v + 1)) inc[v] = new IntList();

        int[] live = new int[m]; // indices des arêtes qui ne sont pas des boucles
        int[] pos = new int[m];
        boolean[] removed = new boolean[m];
        int liveCount = 0;
        for (int i = 0; i < m; i++) {
            Edge e = edges.get(i);
            a[i] = e.source;
            b[i] = e.dest;
            if (a[i] == b[i]) { removed[i] = true; continue; } // boucle initiale
            inc[a[i]].add(i);
            inc[b[i]].add(i);
            pos[i] = liveCount;
            live[liveCount++] = i;
        }

        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        while (tree.size() < g.order - 1) {
            int e = live[rnd.nextInt(liveCount)];
            tree.add(edges.get(e));
            int x = a[e], y = b[e];
            int keep = inc[x].size >= inc[y].size ? x : y;
            int gone = (keep == x) ? y : x;
            IntList list = inc[gone];
            for (int k = 0; k < list.size; k++) {
                int f = list.data[k];
                if (removed[f]) continue;
                if (a[f] == gone) a[f] = keep;
                if (b[f] == gone) b[f] = keep;
                if (a[f] == b[f]) { // devenue une boucle : retrait O(1)
                    int idx = pos[f];
                    int last = live[--liveCount];
                    live[idx] = last;
                    pos[last] = idx;
                    removed[f] = true;
                } else {
                    inc[keep].add(f);
                }
            }
            inc[gone] = null;
        }
        return tree;
    }
}
