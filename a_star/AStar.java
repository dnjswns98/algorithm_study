package a_star;

import java.util.*;

class CityNode implements Comparable<CityNode> {
    String name; // 도시 이름
    int gCost; // 시작 도시부터 현재 도시까지의 "실제" 거리
    double hCost; // 현재 도시에서 목적지까지의 "추정" 거리
    CityNode parent; // 이전 도시

    public CityNode(String name, int gCost, double hCost, CityNode parent) {
        this.name = name;
        this.gCost = gCost;
        this.hCost = hCost;
        this.parent = parent;
    }

    // f(n) = g(n) + h(n): 총 예상 거리 계산
    double fCost() {
        return gCost + hCost;
    }

    // fCost 기준으로 오름차순 정렬
    @Override
    public int compareTo(CityNode other) {
        return Double.compare(this.fCost(), other.fCost());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof CityNode) {
            CityNode other = (CityNode) obj;
            return this.name.equals(other.name);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}

public class AStar {

    // 도시 간 거리 (양방향)
    static Map<String, Map<String, Integer>> graph = new HashMap<>();

    // 도시 좌표 정보
    static Map<String, int[]> coordinates = new HashMap<>();

    // 목적지까지의 휴리스틱 값 (자동 계산됨)
    static Map<String, Double> heuristic = new HashMap<>();

    // 유클리디안 거리 기반 휴리스틱 계산
    static double calculateHeuristic(String city, String goal) {
        int[] start = coordinates.get(city);
        int[] end = coordinates.get(goal);
        int dx = start[0] - end[0];
        int dy = start[1] - end[1];
        return Math.sqrt(dx * dx + dy * dy) * 100; // 100은 거리 보정 상수
    }

    static void initGraph(String goal) {
        // 도시 간 연결
        graph.put("서울", Map.of("대전", 150, "광주", 300, "부산", 400));
        graph.put("대전", Map.of("서울", 150, "대구", 200));
        graph.put("대구", Map.of("대전", 200, "부산", 100));
        graph.put("부산", Map.of("서울", 400, "대구", 100, "제주", 500));
        graph.put("광주", Map.of("서울", 300, "제주", 350));
        graph.put("제주", Map.of("부산", 500, "광주", 350));

        // 도시 좌표 설정 (예시 좌표)
        coordinates.put("서울", new int[] { 0, 0 });
        coordinates.put("대전", new int[] { 1, -2 });
        coordinates.put("대구", new int[] { 3, -3 });
        coordinates.put("부산", new int[] { 5, -4 });
        coordinates.put("광주", new int[] { -2, -3 });
        coordinates.put("제주", new int[] { 3, -8 });

        // 목적지까지의 추정치 휴리스틱 자동 계산
        for (String city : coordinates.keySet()) {
            heuristic.put(city, calculateHeuristic(city, goal));
        }
    }

    static List<String> aStar(String start, String goal) {
        PriorityQueue<CityNode> openSet = new PriorityQueue<>(); // 탐색할 노드
        Set<String> closedSet = new HashSet<>(); // 이미 방문한 노드

        openSet.add(new CityNode(start, 0, heuristic.get(start), null));

        while (!openSet.isEmpty()) {
            CityNode current = openSet.poll();

            // 목적지에 도달
            if (current.name.equals(goal)) {
                List<String> path = new ArrayList<>();
                while (current != null) {
                    path.add(current.name);
                    current = current.parent;
                }
                Collections.reverse(path);
                return path;
            }

            // 현재 노드를 방문 처리
            closedSet.add(current.name);

            // 이웃 노드들을 탐색
            for (Map.Entry<String, Integer> neighborEntry : graph.getOrDefault(current.name, Map.of()).entrySet()) {
                String neighborName = neighborEntry.getKey(); // 연결된 도시
                int travelCost = neighborEntry.getValue(); // 이동 거리

                // 이미 방문한 도시면 건너뜀
                if (closedSet.contains(neighborName))
                    continue;

                // 새로운 gCost = 현재까지의 거리 + 이웃까지 거리
                int newG = current.gCost + travelCost;
                double newH = heuristic.getOrDefault(neighborName, Double.MAX_VALUE);

                CityNode neighborNode = new CityNode(neighborName, newG, newH, current);

                // 이미 openSet에 있는 같은 도시가 더 나은 경로라면 추가하지 않음
                boolean isBetter = openSet.stream()
                        .filter(n -> n.name.equals(neighborName))
                        .noneMatch(n -> n.gCost <= newG);

                if (isBetter) {
                    openSet.add(neighborNode);
                }
            }
        }

        return null; // 경로 없음
    }

    public static void main(String[] args) {
        String start = "서울";
        String goal = "제주";

        initGraph(goal); // 좌표 기반으로 휴리스틱 자동 계산

        List<String> path = aStar(start, goal);

        if (path != null) {
            System.out.println("최단 경로: " + String.join(" → ", path));
        } else {
            System.out.println("경로를 찾을 수 없습니다.");
        }
    }
}
