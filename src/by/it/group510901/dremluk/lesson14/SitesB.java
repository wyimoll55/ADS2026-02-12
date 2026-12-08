package by.it.group510901.dremluk.lesson14;

import java.util.*;
public class SitesB {
    static class DSU {
        private final Map<String, String> parent;
        private final Map<String, Integer> size;

        public DSU() {
            parent = new HashMap<>();
            size = new HashMap<>();
        }
        public void add(String x) {
            if (!parent.containsKey(x)) { // если узла ещё нет в карте
                parent.put(x, x); // изначально каждый сам себе родитель
                size.put(x, 1);
            }
        }
        public String find(String x) {
            String p = parent.get(x); // получаем родителя x
            if (!p.equals(x)) { // если x не корень
                String root = find(p); // рекурсивно ищем корень для родителя
                parent.put(x, root);   // теперь x напрямую ссылается на корень
                return root;
            }
            return x;
        }

        // Объединяет множества, содержащие a и b
        public void union(String a, String b) {
            add(a);
            add(b);
            String ra = find(a);
            String rb = find(b); // корень множества b
            if (ra.equals(rb)) return; // если корни совпали — уже в одном множестве, выходим

            int sa = size.get(ra);
            int sb = size.get(rb);
            if (sa < sb) { // если дерево a меньше — меняем корни местами
                String tmp = ra; // сохраняем ra
                ra = rb;
                rb = tmp;        // rb — корень меньшего дерева
            }
            parent.put(rb, ra);                        // корень меньшего — потомок большего
            size.put(ra, size.get(ra) + size.get(rb)); // обновляем размер нового корня
        }

        // Возвращает карту
        public Map<String, Integer> getClusterSizes() {
            Map<String, Integer> rootSizes = new HashMap<>(); // карта
            for (String x : parent.keySet()) { // проходим по всем известным узлам
                String root = find(x); // находим корень узла x
                if (!rootSizes.containsKey(root)) { // если корень ещё не записан
                    rootSizes.put(root, size.get(root)); // размер уже поддерживается в union — берём его
                }
            }
            return rootSizes;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DSU dsu = new DSU();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break; // "end" — останавливаем чтение
            // Ищем разделитель "+"
            int plusIdx = line.indexOf('+');
            if (plusIdx < 0) continue; // нет "+" — некорректная строка, пропускаем

            // Разделяем строку на две вершины
            String a = line.substring(0, plusIdx).trim();
            String b = line.substring(plusIdx + 1).trim();       //  вторая вершина

            dsu.add(a);
            dsu.add(b); //вершина b

            // Объединяем только если вершины разные
            if (!a.equals(b)) { // если a и b — разные вершины
                dsu.union(a, b); // объединяем их кластеры
            }
        }
        scanner.close();

        // Достаём размеры кластеров и сортируем по возрастанию
        Collection<Integer> sizes = dsu.getClusterSizes().values(); // все размеры кластеров
        List<Integer> sorted = new ArrayList<>(sizes);              // копируем в список для сортировки
        Collections.sort(sorted);                                   // сортируем по возрастанию

        // Печатаем размеры через пробел
        StringBuilder sb = new StringBuilder(); // строитель строк для эффективной конкатенации
        for (int i = 0; i < sorted.size(); i++) { // цикл по всем размерам
            if (i > 0) sb.append(' '); // пробел перед каждым элементом, кроме первого
            sb.append(sorted.get(i));  // добавляем очередной размер
        }
        System.out.println(sb); // печатаем результат с новой строки
    }
}