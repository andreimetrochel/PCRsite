import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class ImportGraph {
    public static Node findNodeID(long id, Node[] nodes) {
        for (int j = 1; j < nodes.length; j++) {
            if(nodes[j].id==id) return nodes[j];
        }
        return null;
    }

    public static Node[] importNodeGraph(String path) throws FileNotFoundException {
        File file = new File(path);

        Scanner reader = new Scanner(file);
        String[] names = reader.nextLine().split(",");
        ArrayList<Node> nodes = new ArrayList<Node>();

        while (reader.hasNextLine()) {
            String[] line = reader.nextLine().split(",");
            long id = Long.parseLong(line[0]);
            double lon = Double.parseDouble(line[1]);
            double lat = Double.parseDouble(line[2]);
            int uses = Integer.parseInt(line[3]);
            nodes.add(new Node(id, lon, lat, uses));
            System.out.println(id);
        }

        reader.close();
        return nodes.toArray(new Node[0]);
    }

    public static Edge[] importEdgeGraph(String path, Node[] nodes) throws FileNotFoundException {
        File file = new File(path);

        Scanner reader = new Scanner(file);
        String[] names = reader.nextLine().split(",");
        ArrayList<Edge> edges = new ArrayList<Edge>();

        while(reader.hasNextLine()) {
            String[] line = reader.nextLine().split(",");
            String id = line[0];
            long sourceID = Long.parseLong(line[1]);
            long targetID = Long.parseLong(line[2]);
            String name = line[3];
            String geometry = line[4];
            for (int i = 5; i < line.length; i++) geometry = geometry + "," + line[i];

            //Find of target and source nodes with ID
            Node source = findNodeID(sourceID, nodes);
            Node target = findNodeID(targetID, nodes);

            edges.add(new Edge(id, source, target, name, geometry));
            System.out.println(id);
        }

        reader.close();
        return edges.toArray(new Edge[0]);
    }

    public static void main(String[] args) throws IOException {
        //Import
        Node[] nodes = importNodeGraph("..\\..\\Non-delete_map\\Graphs\\nodes_test.csv");
        Edge[] edges = importEdgeGraph("..\\..\\Non-delete_map\\Graphs\\edges_test.csv", nodes);

        //Serialize
        Graph SPb = new Graph(nodes, edges);

        try (FileOutputStream outputStream = new FileOutputStream("..\\ser\\GraphTest.bin");
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(outputStream)) {

            objectOutputStream.writeObject(SPb);
        }

        System.out.println("Ready!");
    }
}
