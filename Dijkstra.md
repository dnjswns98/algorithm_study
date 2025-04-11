# 알고리즘 - 다익스트라

### 🎯 내용 : 다익스트라를 이용한 여행계획 최단경로 찾기 서비스

적용 알고리즘 : 다익스트라 (Dijkstra)

### 알고리즘 개요

- 다익스트라 알고리즘은 하나의 시작 정점에서 다른 모든 정점까지의 최단 경로를 구하는 데 사용되는 탐욕적(greedy) 알고리즘이다.
- 음의 가중치를 가지지 않는 그래프에서 동작하며, 각 정점을 방문하면서 최단 거리를 점진적으로 업데이트한다.
- 일반적으로 우선순위 큐(Priority Queue) 혹은 힙(Heap) 자료구조와 함께 사용된다.

### 적용서비스: 나만의 여행계획

서비스 개요
사용자가 선택한 여러 여행지를 기반으로, 이동 거리를 최소화하는 경로를 자동으로 추천해주는 서비스

이때 보행자 경로 모드 / 차량 경로 모드 / 휠체어 경로 모드로 나누어 지원할 수 있다.

1. 사용자가 원하는 여행지 입력와 경로 모드를 선택한다.
2. 다익스트라 알고리즘을 이용해 최적 경로 계산한다.
3. 지도 상에 시각적으로 경로 표시한다.

### 적용 서비스 개발 개요

✅[소스코드 확인](/dijkstra/Dijkstra.java)

```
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
```

실행결과

![image](/images/dijkstra.png)
