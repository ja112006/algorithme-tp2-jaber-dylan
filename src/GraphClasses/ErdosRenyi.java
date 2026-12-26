package GraphClasses;
import Graph.* ;
import RandomTreeAlgos.BreadthFirstSearch;

import java.util.ArrayList;
import java.util.Random;


public class ErdosRenyi {

    private final Random gen;
    public Graph graph;
    private int order;
    private double edgeProbability;
    
    
    private boolean isConnected() {
       if (graph == null) return false;
       ArrayList<Arc> tree = BreadthFirstSearch.generateTree(graph, 0);
       return tree.size() == order - 1;
       
    }
    
    private void genGraph() {
       graph = new Graph(order);
       for (int i = 0; i < order; i++)
          for (int j = i+1; j < order; j++) {
             if (gen.nextDouble() < edgeProbability)
                graph.addEdge(new Edge(i,j,0));
          }
    }
    
    public ErdosRenyi(int order, float expectedAverageDegree) {
       this(order, expectedAverageDegree, new Random());
    }

    /** Version reproductible : le générateur est fourni (graine). */
    public ErdosRenyi(int order, float expectedAverageDegree, Random gen) {
       this.gen = gen;
       this.edgeProbability = Math.max(1.5, expectedAverageDegree) / (order-1);
       this.order = order;
       while (!isConnected()) genGraph();    
    }
}
