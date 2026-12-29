package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Random;

/**
 * 3.8 : suppression de cycles. Chaque sommet v != r choisit une arête incidente
 * (son « père »). Tant qu'il existe un cycle, chaque sommet du cycle retire son
 * choix et en tire un nouveau.
 *
 * Détection : depuis chaque sommet v pas encore « validé », on suit les pères en
 * marquant les sommets (tampon = numéro du départ). Si on retombe sur un sommet
 * marqué, c'est un cycle ; on tire de nouveaux pères pour ses sommets, on retire
 * leurs marques et on reprend la marche au sommet d'entrée du cycle. Si on atteint
 * un sommet validé, tout le chemin parcouru est validé (il mène à r).
 *
 * Cette méthode est uniforme (théorème de Propp-Wilson : l'arbre final ne dépend
 * pas de l'ordre de dépilage des cycles, et sa loi est uniforme) ; c'est une sorte
 * d'algorithme de Wilson vu autrement.
 */
public class CycleRemoval extends AbstractTreeGenerator {
    public CycleRemoval() {
        super("cycles", "3.8 Suppression de cycles (cycle popping, uniforme)", true);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        int ub = g.upperBound;
        int root = randomVertex(g, rnd);
        Arc[] next = new Arc[ub];
        for (int v = g.nextVertex(0); v >= 0; v = g.nextVertex(v + 1))
            if (v != root) next[v] = randomOutArc(g, v, rnd);

        BitSet done = new BitSet(ub);
        done.set(root);
        int[] stamp = new int[ub];
        int run = 0;
        for (int v = g.nextVertex(0); v >= 0; v = g.nextVertex(v + 1)) {
            if (done.get(v)) continue;
            run++;
            int x = v;
            while (!done.get(x)) {
                if (stamp[x] == run) {
                    // cycle passant par x : tous ses sommets retirent leur choix
                    int y = x;
                    do {
                        int following = next[y].getDest();
                        next[y] = randomOutArc(g, y, rnd);
                        stamp[y] = 0;
                        y = following;
                    } while (y != x);
                    continue; // on reprend la marche en x avec son nouveau choix
                }
                stamp[x] = run;
                x = next[x].getDest();
            }
            for (int y = v; !done.get(y); y = next[y].getDest()) done.set(y);
        }
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        for (int v = g.nextVertex(0); v >= 0; v = g.nextVertex(v + 1))
            if (v != root) tree.add(next[v].support);
        return tree;
    }
}
