package Graph;

import java.util.ArrayList;
import java.util.BitSet;

/**
 * Graphe non orienté (multigraphe : boucles et arêtes parallèles autorisées)
 * permettant de manipuler en même temps des arcs (orientés), pour pouvoir
 * stocker un arbre couvrant en plus du graphe.
 *
 * <p>Représentation : listes d'incidence (une liste par sommet).
 * Les sommets sont numérotés 0..upperBound-1 ; seuls ceux marqués « vivants »
 * font partie du graphe (utile pour la suppression de sommets).
 * Chaque arête {u,v} produit deux arcs : u→v (non inversé) dans la liste
 * sortante de u, et v→u (inversé) dans celle de v. Une boucle ne produit
 * qu'un seul arc (afin que la marche aléatoire ne la favorise pas deux fois
 * et que le degré d'une boucle soit cohérent avec les arêtes).</p>
 */
public class Graph {

    /** Nombre de sommets vivants. */
    public int order;
    /** Les sommets possibles sont 0..upperBound-1. */
    public int upperBound;
    int edgeCardinality;

    private final BitSet alive;
    final ArrayList<ArrayList<Edge>> incidency;
    final ArrayList<ArrayList<Arc>> inIncidency;
    final ArrayList<ArrayList<Arc>> outIncidency;

    /**
     * Crée un graphe dont tous les sommets 0..upperBound-1 sont vivants
     * (donc au début upperBound == order).
     */
    public Graph(int upperBound) {
        if (upperBound < 0) throw new IllegalArgumentException("upperBound < 0");
        this.upperBound = upperBound;
        this.order = upperBound;
        this.edgeCardinality = 0;
        this.alive = new BitSet(upperBound);
        this.alive.set(0, upperBound);
        incidency = new ArrayList<>(upperBound);
        inIncidency = new ArrayList<>(upperBound);
        outIncidency = new ArrayList<>(upperBound);
        for (int i = 0; i < upperBound; i++) {
            incidency.add(new ArrayList<>());
            inIncidency.add(new ArrayList<>());
            outIncidency.add(new ArrayList<>());
        }
    }

    // ------------------------------------------------------------ sommets

    /** Vrai si le sommet est « vivant » (dans le graphe). */
    public boolean isVertex(int vertex) {
        return vertex >= 0 && vertex < upperBound && alive.get(vertex);
    }

    /** Ajoute (ou ressuscite) un sommet ; l'ordre du graphe est mis à jour. */
    public void addVertex(int vertex) {
        if (vertex < 0) throw new IllegalArgumentException("sommet négatif");
        while (vertex >= upperBound) {
            incidency.add(new ArrayList<>());
            inIncidency.add(new ArrayList<>());
            outIncidency.add(new ArrayList<>());
            upperBound++;
        }
        if (!alive.get(vertex)) {
            alive.set(vertex);
            order++;
        }
    }

    /** Synonyme sans effet si le sommet existe déjà. */
    public void ensureVertex(int vertex) {
        if (!isVertex(vertex)) addVertex(vertex);
    }

    /** Supprime le sommet et toutes ses arêtes incidentes. */
    public void deleteVertex(int vertex) {
        if (!isVertex(vertex)) return;
        // copie : on modifie les listes pendant le parcours
        for (Edge e : new ArrayList<>(incidency.get(vertex))) removeEdge(e);
        alive.clear(vertex);
        order--;
    }

    /** Itère sur les sommets vivants : premier sommet >= from, ou -1. */
    public int nextVertex(int from) {
        return alive.nextSetBit(Math.max(from, 0));
    }

    /** Tableau des sommets vivants. */
    public int[] vertices() {
        int[] res = new int[order];
        int k = 0;
        for (int v = alive.nextSetBit(0); v >= 0; v = alive.nextSetBit(v + 1))
            res[k++] = v;
        return res;
    }

    // ------------------------------------------------------------- arêtes

    /** Ajoute une arête (et ses deux arcs). Les extrémités sont créées si besoin. */
    public void addEdge(Edge edge) {
        ensureVertex(edge.source);
        ensureVertex(edge.dest);
        incidency.get(edge.source).add(edge);
        if (edge.source != edge.dest) incidency.get(edge.dest).add(edge);
        addArc(new Arc(edge, false));
        if (edge.source != edge.dest) addArc(new Arc(edge, true));
        edgeCardinality++;
    }

    /** Ajoute un arc seul (sans l'arête support dans les listes d'arêtes). */
    public void addArc(Arc arc) {
        outIncidency.get(arc.getSource()).add(arc);
        inIncidency.get(arc.getDest()).add(arc);
    }

    /** Supprime une arête (instance exacte) ainsi que ses arcs. */
    public void removeEdge(Edge e) {
        int u = e.source, v = e.dest;
        boolean found = incidency.get(u).removeIf(x -> x == e);
        if (u != v) incidency.get(v).removeIf(x -> x == e);
        if (!found) return;
        outIncidency.get(u).removeIf(a -> a.support == e);
        inIncidency.get(u).removeIf(a -> a.support == e);
        if (u != v) {
            outIncidency.get(v).removeIf(a -> a.support == e);
            inIncidency.get(v).removeIf(a -> a.support == e);
        }
        edgeCardinality--;
    }

    /** Nombre d'arêtes. */
    public int edgeCount() {
        return edgeCardinality;
    }

    /** Nombre d'arêtes incidentes à un sommet (une boucle compte une fois). */
    public int degree(int vertex) {
        return outIncidency.get(vertex).size();
    }

    /** Arêtes incidentes à un sommet (vue directe, ne pas modifier). */
    public ArrayList<Edge> incidentEdges(int vertex) {
        return incidency.get(vertex);
    }

    /** Arcs sortants d'un sommet (vue directe, ne pas modifier : accès O(1)). */
    public ArrayList<Arc> outArcs(int vertex) {
        return outIncidency.get(vertex);
    }

    /** Arcs entrants d'un sommet (vue directe, ne pas modifier). */
    public ArrayList<Arc> inArcs(int vertex) {
        return inIncidency.get(vertex);
    }

    /** Copie du tableau des arcs sortants (API du prototype fourni). */
    public Arc[] outEdges(int vertex) {
        return outIncidency.get(vertex).toArray(new Arc[0]);
    }

    /** Liste de toutes les arêtes du graphe (chacune une seule fois). */
    public ArrayList<Edge> edges() {
        ArrayList<Edge> res = new ArrayList<>(edgeCardinality);
        for (int v = 0; v < upperBound; v++) {
            if (!alive.get(v)) continue;
            for (Edge e : incidency.get(v)) {
                // chaque arête apparaît dans la liste de ses deux extrémités :
                // on ne la retient que depuis l'extrémité « source »
                if (e.source == v) res.add(e);
            }
        }
        return res;
    }

    /** Vrai si le graphe (sommets vivants) est connexe. */
    public boolean isConnected() {
        if (order <= 1) return true;
        int start = alive.nextSetBit(0);
        BitSet seen = new BitSet(upperBound);
        int[] stack = new int[upperBound];
        int sp = 0;
        stack[sp++] = start;
        seen.set(start);
        int count = 1;
        while (sp > 0) {
            int u = stack[--sp];
            for (Arc a : outIncidency.get(u)) {
                int w = a.getDest();
                if (!seen.get(w)) {
                    seen.set(w);
                    count++;
                    stack[sp++] = w;
                }
            }
        }
        return count == order;
    }

    /** Copie profonde de la structure (les objets Edge sont partagés). */
    public Graph copy() {
        Graph g = new Graph(upperBound);
        for (int v = 0; v < upperBound; v++) if (!alive.get(v)) g.deleteVertex(v);
        for (Edge e : edges()) g.addEdge(e);
        return g;
    }
}
