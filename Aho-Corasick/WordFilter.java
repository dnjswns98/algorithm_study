import java.util.*;

public class WordFilter {

    static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>(); //각 노드의 자식노드 저장
        TrieNode fail; // 실패했을 때 이동해야할 지점을 가리킬 변수
        List<String> outputs = new ArrayList<>(); // 현재 노드에서 끝나는 금칙어 리스트
    }

    private final static TrieNode root = new TrieNode();

    // 금칙어 추가
    static void addForbiddenWord(String word) {
        TrieNode node = root; //시작 노드를 루트노드로 설정 (루트노드에는 값이 없음)
        
        //문자열의 각 단어를 가져와서 자식노드 중에 있는지 체크
        for (char ch : word.toCharArray()) {
        	// 현재 문자의 자식 노드가 없으면 새로 생성, 있으면 그쪽으로 이동
            node = node.children.computeIfAbsent(ch, k -> new TrieNode());
        }
        node.outputs.add(word); // 하나의 금칙어가 완성되는 지점에 해당 금칙어를 outputs 리스트에 추가
    }

    // 실패 함수 (KMP로 비교를 하다가 실패했을 때의 이동해야할 지점을 정의한다.)
    // 일반적인 KMP 구현에서 getPi() 메서드에 해당한다.
    static void build() {
        Queue<TrieNode> queue = new LinkedList<>();
        root.fail = root; // 루트의 실패 링크는 자기 자신
        queue.add(root);

        // 트리에 담긴 문자열에 대해 접두사-접미사가 동일한 것을 뽑아내야 한다. (BFS 이용)
        while (!queue.isEmpty()) {
            TrieNode current = queue.poll();

            // 현재 노드의 모든 자식 노드에 대해 실패 링크 설정
            for (Map.Entry<Character, TrieNode> entry : current.children.entrySet()) {
                char ch = entry.getKey();
                TrieNode nextNode = entry.getValue();
                
                // 현재 노드의 실패 노드를 따라가며 실패 링크 후보를 탐색
                TrieNode failNode = current.fail;
                while (failNode != root && !failNode.children.containsKey(ch)) {
                    failNode = failNode.fail;
                }

                // 실패 링크 설정: 같은 문자로 연결된 노드가 있으면 그쪽으로, 없으면 루트로
                if (failNode.children.containsKey(ch) && failNode.children.get(ch) != nextNode) {
                    nextNode.fail = failNode.children.get(ch);
                } else {
                    nextNode.fail = root;
                }
                
                // 실패 링크로 연결된 노드의 outputs도 현재 노드에 추가 (금칙어 매칭 보완용)
                nextNode.outputs.addAll(nextNode.fail.outputs);
                
                queue.add(nextNode);
            }
        }
    }

    // 필터링 (금칙어를 * 로 치환)
    static String filter(String text, String replacement) {
        TrieNode node = root;
        StringBuilder result = new StringBuilder(text); // 결과 문자열

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            // 현재 문자에 해당하는 자식 노드가 없으면 실패 링크를 따라감
            while (node != root && !node.children.containsKey(ch)) {
                node = node.fail;
            }

            // 자식 노드가 있으면 그쪽으로 이동, 없으면 루트로 돌아감
            node = node.children.getOrDefault(ch, root);

            // 현재 노드가 금칙어의 끝인 경우, 해당 단어를 찾아서 치환
            for (String word : node.outputs) {
                int start = i - word.length() + 1; // 금칙어 시작 위치
                for (int j = 0; j < word.length(); j++) {
                	// 치환 문자열이 금칙어보다 짧을 경우 반복해서 채움
                    result.setCharAt(start + j, replacement.charAt(j % replacement.length()));
                }
            }
        }

        return result.toString();
    }

    // 테스트
    public static void main(String[] args) {

        // 금칙어 등록
        addForbiddenWord("park");
        addForbiddenWord("won");
        addForbiddenWord("jun");
        addForbiddenWord("123");
        addForbiddenWord("kkk");

        // 트라이 구축 및 실패 링크 설정
        build();

        // 입력 문자열 필터링
        String input = "park won jun123 good 1kkk23";
        String output = filter(input, "*");

        System.out.println("원본: " + input);
        System.out.println("필터링: " + output);
    }
}
