package RandomTreeAlgos;

/**
 * Structure Union-Find (ensembles disjoints) avec compression de chemin
 * (itérative, donc sans risque de débordement de pile) et union par taille.
 * Coût amorti quasi constant (inverse d'Ackermann) par opération.
 */
public class UnionFind {
    private final int[] parent;
    private final int[] size;
    private int components;

    public UnionFind(int n) {
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        components = n;
    }

    /**Représentant de la classe de x. */
    public int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) { // compression de chemin
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    /** Fusionne les classes de a et b, renvoie faux si elles étaient déjà égales. */
    public boolean union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return false;
        if (size[ra] < size[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        size[ra] += size[rb];
        components--;
        return true;
    }

    public boolean connected(int a, int b) {
        return find(a) == find(b);
    }

    /** Nombre de classes restantes. */
    public int components() {
        return components;
    }
}
