package dijkstra;

import java.util.*;

enum Mode {
    PEDESTRIAN, VEHICLE, WHEELCHAIR
}

class Location {
    int id;
    String name;
    double lat;
    double lon;

    public Location(int id, String name, double lat, double lon) {
        this.id = id;
        this.name = name;
        this.lat = lat;
        this.lon = lon;
    }
}

class Edge {
    int to;
    double distance;
    boolean walkable;
    boolean drivable;
    boolean accessible;

    public Edge(int to, double distance, boolean walkable, boolean drivable, boolean accessible) {
        this.to = to;
        this.distance = distance;
        this.walkable = walkable;
        this.drivable = drivable;
        this.accessible = accessible;
    }
}

class Node implements Comparable<Node> {
    int index;
    double distance;

    public Node(int index, double distance) {
        this.index = index;
        this.distance = distance;
    }

    @Override
    public int compareTo(Node o) {
        return Double.compare(this.distance, o.distance);
    }
}

public class Dijkstra {

    static List<Location> locations = new ArrayList<>();
    static List<List<Edge>> graph = new ArrayList<>();
    static double[] dist;
    static int[] prev;

    public static void main(String[] args) {
        // 위치 등록
        addLocation("서울", 37.5665, 126.9780);
        addLocation("부산", 35.1796, 129.0756);
        addLocation("대구", 35.8714, 128.6014);
        addLocation("광주", 35.1595, 126.8526);
        addLocation("대전", 36.3504, 127.3845);

        initGraph(locations.size());

        // 간선 등록
        addEdge(0, 1, true, true, false); // 서울-부산
        addEdge(0, 2, true, true, true); // 서울-대구
        addEdge(2, 3, true, false, true); // 대구-광주 (인도 전용)
        addEdge(3, 4, false, true, true); // 광주-대전 (차량 전용)
        addEdge(0, 4, true, true, true); // 서울-대전
        addEdge(1, 2, true, true, true); // 부산-대구
        addEdge(1, 3, true, false, true); // 부산-광주 (보행자만)
        addEdge(2, 4, true, true, false); // 대구-대전 (휠체어 X)
        addEdge(1, 4, false, true, true); // 부산-대전 (차량 전용)
        addEdge(0, 3, true, false, true); // 서울-광주 (산책로)

        // 테스트: 특정 지점 간 최단 경로
        printShortestPathBetween(0, 3, Mode.PEDESTRIAN); // 서울 → 광주
        printShortestPathBetween(0, 3, Mode.VEHICLE); // 서울 → 광주
        printShortestPathBetween(0, 3, Mode.WHEELCHAIR); // 서울 → 광주
    }

    static void addLocation(String name, double lat, double lon) {
        locations.add(new Location(locations.size(), name, lat, lon));
    }

    static void initGraph(int n) {
        graph.clear();
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<>());
        }
        dist = new double[n];
        prev = new int[n];
    }

    static void addEdge(int from, int to, boolean walk, boolean drive, boolean access) {
        Location a = locations.get(from);
        Location b = locations.get(to);
        double distance = GeoUtil.calculateDistance(a.lat, a.lon, b.lat, b.lon);

        graph.get(from).add(new Edge(to, distance, walk, drive, access));
        graph.get(to).add(new Edge(from, distance, walk, drive, access));
    }

    static void runDijkstra(int start, Mode mode) {
        int n = graph.size();
        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(prev, -1);
        boolean[] visited = new boolean[n];

        PriorityQueue<Node> pq = new PriorityQueue<>();
        dist[start] = 0;
        pq.offer(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node now = pq.poll();
            if (visited[now.index])
                continue;
            visited[now.index] = true;

            for (Edge edge : graph.get(now.index)) {
                if (!isAllowed(edge, mode))
                    continue;

                double cost = dist[now.index] + edge.distance;
                if (cost < dist[edge.to]) {
                    dist[edge.to] = cost;
                    prev[edge.to] = now.index;
                    pq.offer(new Node(edge.to, cost));
                }
            }
        }
    }

    static boolean isAllowed(Edge edge, Mode mode) {
        switch (mode) {
            case PEDESTRIAN:
                return edge.walkable;
            case VEHICLE:
                return edge.drivable;
            case WHEELCHAIR:
                return edge.walkable && edge.accessible;
        }
        return false;
    }

    static void printShortestPathBetween(int start, int end, Mode mode) {
        runDijkstra(start, mode);

        System.out.println("\n==============================");
        System.out.println("출발지: " + locations.get(start).name);
        System.out.println("도착지: " + locations.get(end).name);
        System.out.println("이동 모드: " + mode.name());

        if (dist[end] == Double.MAX_VALUE) {
            System.out.println("❌ 해당 모드에서는 경로를 찾을 수 없습니다.");
            return;
        }

        List<Integer> path = new ArrayList<>();
        for (int at = end; at != -1; at = prev[at]) {
            path.add(at);
        }
        Collections.reverse(path);

        System.out.print("경로: ");
        for (int i = 0; i < path.size(); i++) {
            System.out.print(locations.get(path.get(i)).name);
            if (i != path.size() - 1)
                System.out.print(" → ");
        }
        System.out.printf(" (총 거리: %.2f km)\n", dist[end]);
    }
}
