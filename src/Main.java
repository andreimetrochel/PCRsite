import java.util.*;
import java.io.*;

public class Main {
    public static double nodeToEdgeDistance(Node node0, Edge edge, Graph graph) {
        double lon0 = node0.lon;
        double lat0 = node0.lat;
        double lon1 = graph.nodes.get(edge.source).lon;
        double lat1 = graph.nodes.get(edge.source).lat;
        double lon2 = graph.nodes.get(edge.target).lon;
        double lat2 = graph.nodes.get(edge.target).lat;

        double l1 = Math.pow(lon1 - lon0, 2) + Math.pow(lat1 - lat0, 2);
        double l2 = Math.pow(lon2 - lon0, 2) + Math.pow(lat2 - lat0, 2);
        double l = Math.pow(lon2 - lon1, 2) + Math.pow(lat2 - lat1, 2);

        double ratio = (l1 - l2 + l)/2/l;
        if (ratio > 1) ratio = 1;
        if (ratio < 0) ratio = 0;
        double h = Math.sqrt(l1 - ratio*ratio*l);

        return h;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        final double DELTA = 0.01;

        String pathToNodes = "C:\\Users\\avb\\PCR Site project\\Main\\Non-delete_map\\Graphs\\nodes_SPb_footways.csv";
        String pathToEdges = "C:\\Users\\avb\\PCR Site project\\Main\\Non-delete_map\\Graphs\\edges_SPb_footways.csv";

        Graph SPb = ImportGraph.importGraph(pathToNodes, pathToEdges);

        System.out.println("Ready!");

        Scanner in = new Scanner(System.in);

        //Input of coordinates
        String coord = in.nextLine();
        String[] coords = coord.split(",");
        double lat0 = Double.parseDouble(coords[0]);
        double lon0 = Double.parseDouble(coords[1]);

        //Finding of the nearest road
        String nearestID = "";
        double minDistance = 1;
        //Node[] nodes = SPb.nodes;
        for (Map.Entry<String, Edge> entry : SPb.edges.entrySet()) {
            if (Math.abs(SPb.nodes.get(entry.getValue().source).lat - lat0) < DELTA && Math.abs(SPb.nodes.get(entry.getValue().source).lon - lon0) < DELTA) {
                double nodeToEdge = nodeToEdgeDistance(new Node(lon0, lat0, 0), entry.getValue(), SPb);
                if (nodeToEdge < minDistance) {
                    minDistance = nodeToEdge;
                    nearestID = entry.getKey();
                }
            }
        }

        System.out.println(SPb.edges.get(nearestID).name + " " + nearestID);
    }
}