import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

class Geo {
    private static final double R = 6371E3;

    public static double Haversine(double lon1, double lat1, double lon2, double lat2) {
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
    private double weight;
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

    public void setWeight(double weight) { this.weight = weight; }

    public void setGeometry(String geometry) {
        String[] line = geometry.split("[()]");
        String[] coords = line[1].split(",");
        for (int i = 0; i < coords.length; i++) {
            String[] coord1 = coords[i].trim().split(" ");
            double lon = Double.parseDouble(coord1[0]);
            double lat = Double.parseDouble(coord1[1]);
            this.geometry.add(new Node(lon, lat));
        }
        double dist = 0;
        for (int i = 1; i < this.geometry.size(); i++) {
            Node node1 = this.geometry.get(i);
            Node node2 = this.geometry.get(i - 1);
            dist+=Geo.Haversine(node1.getLon(), node1.getLat(), node2.getLon(), node2.getLat());
        }
        weight = dist/V_PEDESTRIAN;
    }

    public void setGeometryByNodes (ArrayList<Node> geometry) {
        this.geometry = geometry;
        double dist = 0;
        for (int i = 1; i < this.geometry.size(); i++) {
            Node node1 = this.geometry.get(i);
            Node node2 = this.geometry.get(i - 1);
            dist+=Geo.Haversine(node1.getLon(), node1.getLat(), node2.getLon(), node2.getLat());
        }
        weight = dist/V_PEDESTRIAN;
    }

    public ArrayList<Node> getGeometry() {
        return geometry;
    }

    public double getWeight() {
        return weight;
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

            e = new Edge(id, source);
            e.setGeometry(geometry);
            Collections.reverse(e.getGeometry());
            edges.computeIfAbsent(target, k -> new ArrayList<Edge>()).add(e);
        }

        readerEdges.close();
    }

    public String toNearestEdge(double lat, double lon, String nameOfPoint) {
        double minDistance = 500;
        double[] nearestPathToNode = new double[2];

        String edgeID = null;
        String sourceID = null;
        int edgeInSourceIndex = 0;
        int pathInEdgeGeometryIndex = 0;
        for (Map.Entry<String, List<Edge>> entry : edges.entrySet()) {
            for (int j = 0; j < entry.getValue().size(); j++) {
                for (int i = 1; i < entry.getValue().get(j).getGeometry().size(); i++) {
                    Node thisNode = entry.getValue().get(j).getGeometry().get(i);
                    Node previousNode = entry.getValue().get(j).getGeometry().get(i - 1);
                    if (Math.abs(thisNode.getLat() - lat) < DELTA && Math.abs(thisNode.getLon() - lon) < DELTA) {
                        double[] test = nodeToPathDistance(new Node(lon, lat), thisNode, previousNode);
                        if (test[0] < minDistance) {
                            nearestPathToNode = test;
                            minDistance = nearestPathToNode[0];
                            edgeID = entry.getValue().get(j).getID();
                            sourceID = entry.getKey();
                            edgeInSourceIndex = j;
                            pathInEdgeGeometryIndex = i;
                        }
                    }
                }
            }
        }

        if (edgeID == null) return "Edges hasn't been found";

        //New node and two new edges in both directions

        Node node1 = edges.get(sourceID).get(edgeInSourceIndex).getGeometry().get(pathInEdgeGeometryIndex);
        Node node2 = edges.get(sourceID).get(edgeInSourceIndex).getGeometry().get(pathInEdgeGeometryIndex - 1);
        Node source = nodes.get(sourceID);
        Node target = nodes.get(edges.get(sourceID).get(edgeInSourceIndex).getTarget());
        double ratio = nearestPathToNode[1];

        double lon_point = node1.getLon() + ratio*(node2.getLon() - node1.getLon());
        double lat_point = node1.getLat() + ratio*(node2.getLat() - node1.getLat());
        Node newNode = new Node(lon_point, lat_point);
        nodes.put(nameOfPoint, newNode);

        ArrayList<Node> geometry = edges.get(sourceID).get(edgeInSourceIndex).getGeometry();

        //g - geometry, e - edge, s - source, n - new, t - target
        ArrayList<Node> g_s_n = new ArrayList<>();
        for (int k = 0; k <= pathInEdgeGeometryIndex - 1; k++)
            g_s_n.add(geometry.get(k));
        g_s_n.add(newNode);

        ArrayList<Node> g_n_t = new ArrayList<>();
        g_n_t.add(newNode);
        for (int k = pathInEdgeGeometryIndex; k < geometry.size(); k++)
            g_n_t.add(geometry.get(k));

        ArrayList<Node> g_n_s = new ArrayList<>(g_s_n);
        Collections.reverse(g_n_s);

        ArrayList<Node> g_t_n = new ArrayList<>(g_n_t);
        Collections.reverse(g_t_n);

        List<Edge> fromNew = new ArrayList<>();
        Edge e1 = new Edge(nameOfPoint + "-0", sourceID);
        e1.setGeometryByNodes(g_n_s);
        fromNew.add(e1);

        Edge e2 = new Edge(nameOfPoint + "-1", edges.get(sourceID).get(edgeInSourceIndex).getTarget());
        e2.setGeometryByNodes(g_n_t);
        fromNew.add(e2);

        edges.put(nameOfPoint, fromNew);

        Edge e1_rev = new Edge(nameOfPoint + "-0", nameOfPoint);
        e1_rev.setGeometryByNodes(g_s_n);

        Edge e2_rev = new Edge(nameOfPoint + "-1", nameOfPoint);
        e2_rev.setGeometryByNodes(g_t_n);

        edges.get(sourceID).add(e1_rev);
        edges.get(edges.get(sourceID).get(edgeInSourceIndex).getTarget()).add(e2_rev);

        //remove old edges
        List<Edge> targetEdges = edges.get(edges.get(sourceID).get(edgeInSourceIndex).getTarget());
        for (int i = 0; i < targetEdges.size(); i++) {
            if (targetEdges.get(i).getID().equals(edgeID)) {
                targetEdges.remove(i);
                break;
            }
        }
        edges.get(sourceID).remove(edgeInSourceIndex);

        return edgeID;
    }

    public double[] nodeToPathDistance(Node node0, Node node1, Node node2) {
        double lon0 = node0.getLon();
        double lat0 = node0.getLat();
        double lon1 = node1.getLon();
        double lat1 = node1.getLat();
        double lon2 = node2.getLon();
        double lat2 = node2.getLat();

        double l1 = Geo.Haversine(lon1, lat1, lon0, lat0);
        double l2 = Geo.Haversine(lon2, lat2, lon0, lat0);
        double l = Geo.Haversine(lon1, lat1, lon2, lat2);;

        double ratio = (l1 - l2 + l) / 2 / l;
        if (ratio > 1) ratio = 1;
        if (ratio < 0) ratio = 0;
        double h = Math.sqrt(l1 - ratio * ratio * l);


        return new double[]{h, ratio};
    }

    public double Dijkstra(String start, String finish) {
        HashMap<String, Double> times = new HashMap<>();
        
        PriorityQueue<AbstractMap.SimpleEntry<Double, String>> queue = new PriorityQueue<>(Comparator.comparingDouble(AbstractMap.SimpleEntry::getKey));
        times.put(start, 0.0);
        queue.add(new AbstractMap.SimpleEntry<>(0.0, start));
        while (!queue.isEmpty()) {
            AbstractMap.SimpleEntry<Double, String> current = queue.poll();
            String thisNode = current.getValue();
            double thisTime = current.getKey();

            if (thisNode.equals(finish)) return thisTime;
            double currentTime = times.getOrDefault(thisNode, Double.POSITIVE_INFINITY);
            if (currentTime < thisTime) continue;

            List<Edge> outers = edges.get(thisNode);
            if (outers == null) continue;

            for (Edge e : outers) {
                String nextNode = e.getTarget();
                double newTime = thisTime + e.getWeight();

                double timeToNext = times.getOrDefault(nextNode, Double.POSITIVE_INFINITY);
                if (newTime < timeToNext) {
                    times.put(nextNode, newTime);
                    queue.add(new AbstractMap.SimpleEntry<>(newTime, nextNode));
                }
            }
        }

        return Double.POSITIVE_INFINITY;
    }
}



class RAPTOR {

}