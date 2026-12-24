import java.util.*;
import java.io.*;

public class Main {
    public static double nodeToEdgeDistance(Node node0, Edge edge) {
        double lon0 = node0.lon;
        double lat0 = node0.lat;
        double lon1 = edge.source.lon;
        double lat1 = edge.source.lat;
        double lon2 = edge.target.lon;
        double lat2 = edge.target.lat;

        double l1 = (lon1 - lon0)*(lat1 - lat0);
        double l2 = (lon2 - lon0)*(lat2 - lat0);
        double l = (lon2 - lon1)*(lat2 - lat1);

        double dist = Math.sqrt((l1*l1)+(l2*l2)-(l*l)/2/l - (l1*l1 - l2*l2)*(l1*l1 - l2*l2)/4/l/l);
        return dist;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        final double DELTA = 0.01;

        //Deserialize
        Graph SPb;
        try (FileInputStream fileInputStream = new FileInputStream("..\\ser\\GraphTest.bin");
            ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream)) {

            SPb = (Graph) objectInputStream.readObject();
            objectInputStream.close();
        }

        Scanner in = new Scanner(System.in);

        //System.out.println(SPb.nodes[2].lat);

        //Input of coordinates
        String coord = in.nextLine();
        String[] coords = coord.split(",");
        int lat0 = Integer.parseInt(coords[0]);
        int lon0 = Integer.parseInt(coords[1]);

        //Finding of the nearest road
        Edge nearest = new Edge("", new Node(0, 0, 0, 0), new Node(0, 0, 0, 0), "", "");
        double minDistance = 100;
        Edge[] edges = SPb.edges;
        //Node[] nodes = SPb.nodes;
        for (int i = 1; i < edges.length; i++) {
            if (edges[i].source.lat - lat0 < DELTA && edges[i].source.lon - lon0 < DELTA) {
                if (nodeToEdgeDistance(new Node(0, lon0, lat0, 0), edges[i]) < minDistance) {
                    minDistance = nodeToEdgeDistance(new Node(lon0, lat0, lat0, 0), edges[i]);
                    nearest = edges[i];
                }
            }
        }

        System.out.println(nearest.name + " " + nearest.id);
    }
}