package MST;

import java.util.*;

class Prim {
    List<Location> locations;
    List<List<Edge>> adj;

    public Prim(List<Location> locations) {
        this.locations = locations;
        buildAdjacencyList();
    }

    void buildAdjacencyList() {
        int n = locations.size();
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++)
            adj.add(new ArrayList<>());

        for (int i = 0; i < n; i++) {
            Location a = locations.get(i);
            for (int j = i + 1; j < n; j++) {
                Location b = locations.get(j);
                double d = GeoUtil.calculateDistance(a.lat, a.lon, b.lat, b.lon);
                adj.get(i).add(new Edge(i, j, d));
                adj.get(j).add(new Edge(j, i, d));
            }
        }
    }

    public void build() {
        int n = locations.size();
        boolean[] visited = new boolean[n];
        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingDouble(e -> e.cost));
        double total = 0;

        visited[0] = true;
        pq.addAll(adj.get(0));

        List<String> path = new ArrayList<>(); // 경로를 저장할 리스트
        double accumulatedDistance = 0;

        System.out.println("\n[프림 MST]");

        while (!pq.isEmpty()) {
            Edge e = pq.poll();
            if (visited[e.v])
                continue;
            visited[e.v] = true;
            total += e.cost;

            // 도시 간 거리 계산
            double dist = e.cost;
            accumulatedDistance += dist;

            // 경로 및 거리 추가
            path.add(locations.get(e.v).name + " (" + String.format("%.2f", dist)
                    + " km)");

            for (Edge next : adj.get(e.v)) {
                if (!visited[next.v]) {
                    pq.offer(next);
                }
            }
        }

        // 경로 한 줄로 출력
        System.out.print("경로: 서율 → ");
        for (int i = 0; i < path.size(); i++) {
            System.out.print(path.get(i));
            if (i != path.size() - 1) {
                System.out.print(" → ");
            }
        }

        // 누적 거리 출력
        System.out.printf("\n총 누적 거리: %.2f km\n", accumulatedDistance);
    }
}
