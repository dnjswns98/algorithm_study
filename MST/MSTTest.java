package MST;

import java.util.*;

public class MSTTest {
    public static void main(String[] args) {
        List<Location> cities = Arrays.asList(
                new Location("서울", 37.5665, 126.9780),
                new Location("부산", 35.1796, 129.0756),
                new Location("대구", 35.8714, 128.6014),
                new Location("광주", 35.1595, 126.8526),
                new Location("대전", 36.3504, 127.3845));

        new Kruskal(cities).build();
        new Prim(cities).build();
    }
}