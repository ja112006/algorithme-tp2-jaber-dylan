package RandomTreeAlgos;

import Graph.Edge;
import Graph.Graph;

import java.util.ArrayList;
import java.util.Random;

/** Un générateur d'arbre couvrant aléatoire. */
public interface TreeGenerator {
    /** Identifiant court (utilisé en ligne de commande). */
    String name();

    /** Description en une ligne. */
    String description();

    /** Vrai si la loi est (théoriquement) uniforme sur les arbres couvrants. */
    boolean isUniform();

    /**
     * Retourne les |V|-1 arêtes d'un arbre couvrant du graphe connexe g.
     * Les objets Edge retournés sont ceux du graphe.
     */
    ArrayList<Edge> generate(Graph g, Random rnd);
}
