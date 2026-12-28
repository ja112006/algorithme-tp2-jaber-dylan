package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Random;

/**
 * 3.4 : algorithme d'Aldous-Broder. Marche aléatoire simple ; l'arête de
 * première entrée dans chaque sommet est retenue. Uniforme.
 *
 * Espérance = temps de couverture (O(n log n) sur Kn, O(n^3) au pire).
 *
 * Sur un multigraphe, la marche est uniforme sur les arcs sortants (une arête
 * double est deux fois plus probable), ce qui donne l'uniformité sur les arbres
 * du multigraphe (chaque arête parallèle compte comme un arbre distinct).
 */
public class AldousBroder extends AbstractTreeGenerator {
    public AldousBroder() {
        super("aldous-broder", "3.4 Marche aléatoire, arêtes de première entrée (uniforme)", true);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        BitSet visited = new BitSet(g.upperBound);
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        int current = randomVertex(g, rnd);
        visited.set(current);
        int remaining = g.order - 1;
        while (remaining > 0) {
            Arc a = randomOutArc(g, current, rnd);
            int next = a.getDest();
            if (!visited.get(next)) {
                visited.set(next);
                tree.add(a.support);
                remaining--;
            }
            current = next;
        }
        return tree;
    }
}
