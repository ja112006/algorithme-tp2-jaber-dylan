package RandomTreeAlgos;

import Graph.*;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Random;

/**
 * 3.6 : algorithme de Wilson. 
 * Marches aléatoires à effacement de cycles (technique des marques : nextArc[x] = dernier arc utilisé pour quitter x), 
 * depuis chaque sommet pas encore dans l'arbre, jusqu'à toucher l'arbre. 
 * 
 * Uniforme quelle que soit la racine et l'ordre des sommets de départ. 
 * 
 * Espérance : temps de atteinte moyen, souvent bien meilleur que le temps de couverture.
 * La racine est un sommet de degré maximum.
 */
public class Wilson extends AbstractTreeGenerator {
    public Wilson() {
        super("wilson", "3.6 Marches à effacement de cycles (uniforme)", true);
    }

    @Override
    protected ArrayList<Edge> run(Graph g, Random rnd) {
        BitSet inTree = new BitSet(g.upperBound);
        Arc[] nextArc = new Arc[g.upperBound];
        ArrayList<Edge> tree = new ArrayList<>(g.order - 1);
        inTree.set(maxDegreeVertex(g));
        for (int u = g.nextVertex(0); u >= 0; u = g.nextVertex(u + 1)) {
            if (inTree.get(u)) continue;
            // 1) marche aléatoire jusqu'à l'arbre, en mémorisant le dernier arc sortant
            int x = u;
            while (!inTree.get(x)) {
                nextArc[x] = randomOutArc(g, x, rnd);
                x = nextArc[x].getDest();
            }
            // 2) on suit les marques depuis u : chemin sans cycle, ajouté à l'arbre
            x = u;
            while (!inTree.get(x)) {
                inTree.set(x);
                tree.add(nextArc[x].support);
                x = nextArc[x].getDest();
            }
        }
        return tree;
    }
}
