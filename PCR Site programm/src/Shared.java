import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

class Node implements Serializable {
    long id;
    double lon;
    double lat;
    int uses;

    Node(long id, double lon, double lat, int uses) {
        this.id = id;
        this.lon = lon;
        this.lat = lat;
        this.uses = uses;
    }
}

class Edge implements Serializable {
    String id;
    Node source;
    Node target;
    String name;
    String geometry;

    Edge(String id, Node source, Node target, String name, String geometry) {
        this.id = id;
        this.source = source;
        this.target = target;
        this.name = name;
        this.geometry = geometry;
    }
}

class Graph implements Serializable {
    Node[] nodes;
    Edge[] edges;

    public Graph(Node[] nodes, Edge[] edges) {
        this.edges = edges;
        this.nodes = nodes;
    }
}