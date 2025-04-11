## 아호 코라식(Aho-Corasick) 알고리즘

내용 : 금칙어가 포함되어 있는 글이라면 금칙어 치환
</br>
선행 알고리즘 : Trie, KMP

Trie : 문자열을 저장하고, 빠르게 탐색하기 위한 트리 형태의 자료구조
</br>
KMP : 일대일 문자열 패턴 매칭

Trie 구조로 금칙어를 저장하고,
Aho-Corasick 알고리즘으로 모든 금칙어를 한 번의 문자열 순회로 효율적으로 탐색하며, 출력에서 금칙어 부분만 치환해서 반환


### 아호 코라식(Aho-Corasick) 알고리즘이란?
- KMP 알고리즘의 확장이며, 메커니즘은 비슷
- 일대다 문자열 패턴 매칭

원본 문자열 S와 금칙어들이 저장된 트라이 간의 패턴 매칭을 통해 일치하는 단어 찾기

***

### 알고리즘 구현
#### 1. 실패 함수의 계산

![alt text](images/ahocorasick.png)
    
아호-코라식 알고리즘을 사용하기 위해서는 트라이 자료구조에서 다음과 같은 정보를 추가적으로 가지고 있어야 한다.

- 실패 링크(failure link)는 이 노드에서의 실패 함수 값으로, 이 노드에서 다음 글자가 대응하는 데 실패했을 때 다음으로 가서 시도해야 할 노드의 포인터이다. 위 그림에서 점선 화살표들이 실패 링크를 나타낸다.

- 출력 문자열 목록은 각 노드에 도달했을 때 어떤 문자열(pattern)들을 발견하게 되는지를 저장한다. (여기서는 저장된 금칙어들을 얘기한다.)

#### 2. 실패 링크 만들기

1) 루트의 자식들은 모두 실패 링크를 루트로 설정

2) 그 외 노드들은 다음과 같은 방식으로 설정:

    - 현재 노드의 부모의 실패 링크(fail) 를 따라가며, 현재 노드의 문자와 일치하는 자식 노드가 있는지를 찾는다.
    - 있으면, 그 자식을 현재 노드의 실패 링크로 설정
    - 없다면 실패 링크는 루트로 설정

ex) 현재 s → h → e 노드(즉 "she")에서 실패 링크를 설정
    
    부모 노드는 "sh"이고, "sh"의 실패 링크는 "s"로 되어 있다

    - "s"에서 "e"로 가는 자식이 있는지 본다.

    - 없다면 "s"의 실패 링크를 따라감 (즉 루트)

    - 루트에서 "e"로 가는 자식이 있는지 본다.

    - 여전히 없다면 실패 링크는 root.

```java
TrieNode failNode = current.fail;

while (failNode != root && !failNode.children.containsKey(ch)) {
    failNode = failNode.fail; // 실패 링크를 계속 타고 올라간다
}

if (failNode.children.containsKey(ch)) {
    nextNode.fail = failNode.children.get(ch); // 매칭되는 자식이 있다면 그걸 실패 링크로
} else {
    nextNode.fail = root; // 아무것도 없으면 루트로
}
```

#### 3. BFS 탐색으로 구현
- 실패 링크를 만들기 위해서는 부모가 먼저 처리되어야 하므로, BFS로 트라이를 순회해야 한다.
- 부모가 먼저 큐에서 꺼내지고, 그 후에 자식들이 큐에 들어가, 자식의 실패 링크를 만들 때는 부모의 실패 링크가 이미 세팅되어 있다.

#### 4. 출력 문자열 목록을 계산 (output)
- 트라이의 각 노드에는 outputs 리스트가 존재
- 이는 현재 노드까지 도달했을 때 완성되는 금칙어들을 담는 리스트
- 하지만 outputs는 단지 그 노드에서 끝나는 금칙어만 포함하면 안 된다
   - why? 실패 링크를 통해 도달할 수 있는 금칙어들도 포함되어야 하기 때문

ex) 금칙어 목록: she, his, he hers

    "s" → "h" → "e" → "r" → "s"는 "hers"의 끝이니까
    outputs = ["hers"]
    하지만, "he"라는 금칙어를 내부에 포함
    따라서 "hers"의 마지막 노드에서는 outputs = ["hers", "he"]

```java
nextNode.outputs.addAll(nextNode.fail.outputs);
```


### 코드
```java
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
```
![alt text](images/ahocorasick_output.png)