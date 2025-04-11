package TSP;

import java.util.*;

public class TSP {
    static class Location {
        String name;
        double lat, lon;

        Location(String name, double lat, double lon) {
            this.name = name;
            this.lat = lat;
            this.lon = lon;
        }

        // Haversine distance
        static double distance(Location a, Location b) {
            double R = 6371; // km
            double dLat = Math.toRadians(b.lat - a.lat);
            double dLon = Math.toRadians(b.lon - a.lon);
            double lat1 = Math.toRadians(a.lat);
            double lat2 = Math.toRadians(b.lat);

            double aVal = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                    Math.sin(dLon / 2) * Math.sin(dLon / 2) * Math.cos(lat1) * Math.cos(lat2);
            double c = 2 * Math.atan2(Math.sqrt(aVal), Math.sqrt(1 - aVal));
            return R * c;
        }
    }

    static int N;
    static double[][] dist;
    static double[][] dp;
    static int[][] path;

    public static void main(String[] args) {
        Location[] locations = {
                new Location("서울", 37.5665, 126.9780),
                new Location("부산", 35.1796, 129.0756),
                new Location("대구", 35.8714, 128.6014),
                new Location("광주", 35.1595, 126.8526),
                new Location("대전", 36.3504, 127.3845)
        };

        N = locations.length;
        dist = new double[N][N];

        // 거리 계산
        for (int i = 0; i < N; i++)
            for (int j = 0; j < N; j++)
                dist[i][j] = Location.distance(locations[i], locations[j]);

        int size = 1 << N;
        dp = new double[size][N];
        path = new int[size][N];

        for (double[] row : dp)
            Arrays.fill(row, Double.MAX_VALUE);
        dp[1][0] = 0; // 시작 도시: 서울 (0번)

        for (int mask = 1; mask < size; mask++) {
            for (int u = 0; u < N; u++) {
                if ((mask & (1 << u)) == 0)
                    continue;
                for (int v = 0; v < N; v++) {
                    if ((mask & (1 << v)) != 0)
                        continue;
                    int next = mask | (1 << v);
                    double cost = dp[mask][u] + dist[u][v];
                    if (cost < dp[next][v]) {
                        dp[next][v] = cost;
                        path[next][v] = u;
                    }
                }
            }
        }

        // 최종 최소 비용 계산
        double minCost = Double.MAX_VALUE;
        int last = -1;
        int fullMask = (1 << N) - 1;
        for (int i = 1; i < N; i++) {
            double cost = dp[fullMask][i] + dist[i][0];
            if (cost < minCost) {
                minCost = cost;
                last = i;
            }
        }

        // 경로 추적
        List<Integer> route = new ArrayList<>();
        int mask = fullMask;
        int curr = last;
        while (mask != 0) {
            route.add(curr);
            int prev = path[mask][curr];
            mask ^= (1 << curr);
            curr = prev;
        }
        route.add(0);
        Collections.reverse(route);

        // 출력
        System.out.println("최적 경로:");
        for (int i = 1; i < route.size(); i++)
            System.out.print(locations[route.get(i)].name + " -> ");
        System.out.println(locations[0].name);
        System.out.println("총 거리: " + minCost + " km");
    }
}
