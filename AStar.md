A\*는 다익스트라 알고리즘과 휴리스틱을 결합한 방식으로

이미 이동한 거리와 목표까지 얼마나 멀 것 같은지에 대한 추정치 두 가지를 더해서 가장 유리한 경로를 먼저 탐색한다.

수식으로 나타내면 아래와 같다.

`f(n) = g(n) + h(n)`

- `f(n)`: 시작점에서 목표까지 이 노드를 경유했을 때의 총 예상 비용
- `g(n)`: 시작점에서 현재 노드까지의 실제 비용
- `h(n)`: 현재 노드에서 목표 노드까지의 **추정 비용** (휴리스틱)

휴리스틱 알고리즘은 예를 들어 맨해튼 거리, 유클리디안 거리 등을 이용할 수 있다.

- **맨해튼 거리**: `|x1 - x2| + |y1 - y2|`
- **유클리디안 거리**: `√((x1 - x2)² + (y1 - y2)²)`

[알고리즘 요약]

1. 시작 노드를 오픈 리스트(Open List)에 넣음.
2. 오픈 리스트에서 `f(n)` 값이 가장 낮은 노드를 꺼냄.
3. 그 노드를 "방문"했다고 표시하고(Closed List로 이동),
4. 인접한 노드들에 대해 `g`, `h`, `f` 값을 계산하고,
5. 더 좋은 경로라면 업데이트하고 오픈 리스트에 추가.
6. 목표 노드에 도달할 때까지 반복.

휴리스틱 알고리즘이 정확할 수록 정확한 최단 경로를 구할 수 있다.

다익스트라 등등의 알고리즘과 비교해서 더 적은 정보로 최단 경로를 구할 수 있고, 휴리스틱 알고리즘이 일반적으로 간단하기 때문에 빠르게 계산할 수 있다는 장점이 있다.

### 코드

✅[소스코드](/a_star/AStar.java)

```
static List<String> aStar(String start, String goal) {
    PriorityQueue<CityNode> openSet = new PriorityQueue<>(); // 탐색할 노드
    Set<String> closedSet = new HashSet<>();  // 이미 방문한 노드

    openSet.add(new CityNode(start, 0, heuristic.get(start), null));

    while (!openSet.isEmpty()) {
        CityNode current = openSet.poll();

                    // 목적지에 도달하면 경로를 반환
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
            int travelCost = neighborEntry.getValue();    // 이동 거리

                            // 이미 방문한 도시면 건너뜀
            if (closedSet.contains(neighborName)) continue;

                            // 새로운 gcost = 현재까지의 거리 + 이웃까지의 거리
            int newG = current.gCost + travelCost;
            int newH = heuristic.getOrDefault(neighborName, Integer.MAX_VALUE);

            CityNode neighborNode = new CityNode(neighborName, newG, newH, current);

                            // 이미 openSet에 있는 같은 도시가 더 빠른 경로라면 추가하지 않음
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
```

실행 결과

![image](/images/astar.png)
