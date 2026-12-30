import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

class Geo {
    private static final double R = 6371E3;

    public static double Haversine(double lat1, double lon1, double lat2, double lon2) {
        double half_dlat = Math.toRadians(lat2 - lat1)/2;
        double half_dlon = Math.toRadians(lon2 - lon1)/2;
        double a = Math.pow(Math.sin(half_dlat), 2) + Math.pow(Math.sin(half_dlon), 2) * Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2));
        double c = 2 * R * Math.asin(Math.sqrt(a));
        return c;
    }
}

class Node {
    private double lon;
    private double lat;

    Node(double lon, double lat) {
        this.lon = lon;
        this.lat = lat;
    }

    public double getLon() {
        return lon;
    }

    public double getLat() {
        return lat;
    }

    public static Node input(String in) {
        String[] line = in.split(",");
        double lat = Double.parseDouble(line[0]);
        double lon = Double.parseDouble(line[1]);
        return new Node(lon, lat);
    }
}

class Edge {
    private String id;
    private String target;
    private ArrayList<Node> geometry = new ArrayList<Node>();
    private final double V_PEDESTRIAN = 1.5;

    public Edge(String id, String target) {
        this.id = id;
        this.target = target;
    }

    public String getTarget() {
        return target;
    }

    public String getID() {
        return id;
    }

    public void setGeometry(String geometry) {
        String[] line = geometry.split("[()]");
        String[] coords = line[1].split(",");
        for (int i = 0; i < coords.length; i++) {
            String[] coord1 = coords[i].trim().split(" ");
            double lon = Double.parseDouble(coord1[0]);
            double lat = Double.parseDouble(coord1[1]);
            this.geometry.add(new Node(lon, lat));
        }
    }

    public ArrayList<Node> getGeometry() {
        return geometry;
    }

    public double getWeight() {
        double dist = 0;
        for (int i = 1; i < geometry.size(); i++) {
            Node node1 = geometry.get(i);
            Node node2 = geometry.get(i - 1);
            dist+=Geo.Haversine(node1.getLon(), node1.getLat(), node2.getLon(), node2.getLat());
        }
        return dist/V_PEDESTRIAN;
    }
}

class Graph {
    private HashMap<String, Node> nodes = new  HashMap<String, Node>();
    private HashMap<String, List<Edge>> edges = new HashMap<>();
    private static final double DELTA = 0.1;

    public Graph() {}

    public void importGraph(String pathToNodes, String pathToEdges) throws FileNotFoundException {
        File fileNodes = new File(pathToNodes);
        File fileEdges = new File(pathToEdges);

        Scanner readerNodes = new Scanner(fileNodes);
        String[] namesNodes = readerNodes.nextLine().split(",");

        while(readerNodes.hasNextLine())
        {
            String[] line = readerNodes.nextLine().split(",");
            String id = line[0];
            double lon = Double.parseDouble(line[1]);
            double lat = Double.parseDouble(line[2]);
            nodes.put(id, new Node(lon, lat));
        }

        readerNodes.close();

        Scanner readerEdges = new Scanner(fileEdges);
        String[] namesEdges = readerEdges.nextLine().split(",");

        while(readerEdges.hasNextLine())
        {
            String[] line = readerEdges.nextLine().split(",");

            String id = line[0];
            String source = line[1];
            String target = line[2];
            String geometry = line[4];
            for(int i = 5; i < line.length - 1; i++) geometry += ("," + line[i]);
            Edge e = new Edge(id, target);
            e.setGeometry(geometry);
            edges.computeIfAbsent(source, k -> new ArrayList<Edge>()).add(e);
        }

        readerEdges.close();
    }

    public String toNearestEdge(double lat, double lon, String nameOfPoint) {
        String nearestID = "";
        double minDistance = 1;
        double[] nearestEdge = new double[2];
        for (Map.Entry<String, List<Edge>> entry : edges.entrySet()) {
            for (int j = 0; j < entry.getValue().size(); j++) {
                for (int i = 1; i < entry.getValue().get(j).getGeometry().size(); i++) {
                    Node thisNode = entry.getValue().get(j).getGeometry().get(i);
                    Node previousNode = entry.getValue().get(j).getGeometry().get(i - 1);
                    if (Math.abs(thisNode.getLat() - lat) < DELTA && Math.abs(thisNode.getLon() - lon) < DELTA) {
                        nearestEdge = nodeToPathDistance(new Node(lon, lat), thisNode, previousNode);
                        double space = nearestEdge[0];
                        if (space < minDistance) {
                            minDistance = space;
                            nearestID = entry.getValue().get(j).getID();
                        }
                    }
                }
            }
        }

        ////New node and two new edges
        //Node node_source = nodes.get(edges.get(nearestID).getSource());
        //Node node_target = nodes.get(edges.get(nearestID).getTarget());
        //double lon_point = node_source.getLon() + nearestEdge[1]*(node_target.getLon() - node_source.getLon());
        //double lat_point = node_source.getLat() + nearestEdge[1]*(node_target.getLat() - node_source.getLat());
        //nodes.put(nameOfPoint, new Node(lon_point, lat_point));
        //edges.put(nameOfPoint + "-0", new Edge(nameOfPoint, edges.get(nearestID).getSource(), ""));
        //edges.put(nameOfPoint + "-1", new Edge(nameOfPoint, edges.get(nearestID).getTarget(), ""));

        return nearestID;
    }

    public double[] nodeToPathDistance(Node node0, Node node1, Node node2) {
        double lon0 = node0.getLon();
        double lat0 = node0.getLat();
        double lon1 = node1.getLon();
        double lat1 = node1.getLat();
        double lon2 = node2.getLon();
        double lat2 = node2.getLat();

        double l1 = Math.pow(lon1 - lon0, 2) + Math.pow(lat1 - lat0, 2);
        double l2 = Math.pow(lon2 - lon0, 2) + Math.pow(lat2 - lat0, 2);
        double l = Math.pow(lon2 - lon1, 2) + Math.pow(lat2 - lat1, 2);

        double ratio = (l1 - l2 + l) / 2 / l;
        if (ratio > 1) ratio = 1;
        if (ratio < 0) ratio = 0;
        double h = Math.sqrt(l1 - ratio * ratio * l);


        return new double[]{h, ratio};
    }

    public double Dijkstra(Node start, Node finish) {

        return 0;
    }
}



class RAPTOR {

}