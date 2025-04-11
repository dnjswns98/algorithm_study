package MST;

import java.util.*;

public class Kruskal {
    List<Location> locations;
    List<Edge> edges = new ArrayList<>();
    int[] parent;

    public Kruskal(List<Location> locations) {
        this.locations = locations;
        buildEdges();
    }

    void buildEdges() {
        int n = locations.size();
        for (int i = 0; i < n; i++) {
            Location a = locations.get(i);
            for (int j = i + 1; j < n; j++) {
                Location b = locations.get(j);
                double d = GeoUtil.calculateDistance(a.lat, a.lon, b.lat, b.lon);
                edges.add(new Edge(i, j, d));
            }
        }
    }

    // Find with path compression
    int find(int x) {
        if (parent[x] != x)
            parent[x] = find(parent[x]);
        return parent[x];
    }

    // Union by rank
    void union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX != rootY) {
            parent[rootY] = rootX;
        }
    }

    public void build() {
        int n = locations.size();
        parent = new int[n];
        for (int i = 0; i < n; i++)
            parent[i] = i;

        // 간선 비용을 오름차순으로 정렬
        Collections.sort(edges);

        List<Edge> mstEdges = new ArrayList<>();
        double total = 0;

        // 크루스칼 알고리즘 수행
        for (Edge e : edges) {
            if (find(e.u) != find(e.v)) {
                union(e.u, e.v);
                mstEdges.add(e);
                total += e.cost;
            }
        }

        // MST 경로 출력
        printMSTPathWithDistances(mstEdges, total);
    }

    void printMSTPathWithDistances(List<Edge> mstEdges, double totalCost) {
        // 출력을 위한 간선 정렬: 시작점을 기준으로 경로를 만들기 위해
        Map<Integer, List<Edge>> tree = new HashMap<>();
        for (Edge e : mstEdges) {
            tree.computeIfAbsent(e.u, k -> new ArrayList<>()).add(e);
            tree.computeIfAbsent(e.v, k -> new ArrayList<>()).add(new Edge(e.v, e.u, e.cost)); // 역방향 간선 추가
        }

        // DFS로 간선 기반 순서 만들기
        Set<Integer> visited = new HashSet<>();
        List<String> result = new ArrayList<>();
        dfsWithCost(0, -1, tree, visited, result);

        // 한 줄 출력
        System.out.println("\n[크루스칼]");
        System.out.println("경로: " + String.join(" ", result));
        System.out.printf("총 누적 거리: %.2f km\n", totalCost);
    }

    void dfsWithCost(int current, int parent,
            Map<Integer, List<Edge>> tree,
            Set<Integer> visited,
            List<String> result) {
        visited.add(current);
        if (parent == -1) {
            result.add(locations.get(current).name);
        } else {
            double dist = GeoUtil.calculateDistance(
                    locations.get(parent).lat, locations.get(parent).lon,
                    locations.get(current).lat, locations.get(current).lon);
            result.add(String.format("→ %s (%.2f km)", locations.get(current).name, dist));
        }

        for (Edge e : tree.getOrDefault(current, new ArrayList<>())) {
            if (!visited.contains(e.v)) {
                dfsWithCost(e.v, current, tree, visited, result);
            }
        }
    }

}
