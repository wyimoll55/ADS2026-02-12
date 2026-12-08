package by.it.group510901.dremluk.lesson14;
import java.util.*;

public class PointsA {

    static class DSU {
        private final int[] parent;
        private final int[] size;
        public DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        public int find(int x) {
            if (parent[x] != x) { // если x не корень (родитель — не он сам), надо подняться выше
                parent[x] = find(parent[x]); // рекурсивно находим корень и сразу перевешиваем x к нему
            }
            return parent[x];
        }

        // Объединяет множества, содержащие a и b
        public void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) return;

            //  меньшее дерево подвешиваем к большему
            if (size[ra] < size[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;     // rb — корень меньшего дерева
            }
            parent[rb] = ra;      // меньшее дерево подвешиваем к большему
            size[ra] += size[rb]; // обновляем размер нового корня
        }

        // Возвращает размер множества
        public int getSize(int x) {
            return size[find(x)]; // находим корень x и берём размер именно этого корня
        }
    }
    static class Point {
        final long x, y, z; // три неизменяемые координаты

        Point(long x, long y, long z) { // конструктор
            this.x = x; // сохраняем координату
            this.y = y;
            this.z = z;
        }

        // Квадрат расстояния
        long distSq(Point other) {
            long dx = x - other.x;
            long dy = y - other.y;
            long dz = z - other.z; // разность по z
            return dx * dx + dy * dy + dz * dz;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLong()) {
            return;
        }
        // Читаем пороговое расстояние D и количество точек N
        long D = scanner.nextLong();
        int N = scanner.nextInt();
        // Читаем все точки
        Point[] points = new Point[N]; // массив точек длины N
        for (int i = 0; i < N; i++) {
            long x = scanner.nextLong();
            long y = scanner.nextLong();
            long z = scanner.nextLong(); // читаем z
            points[i] = new Point(x, y, z); // создаём объект точки и кладём в массив
        }
        // Квадрат порога: сравниваем квадраты расстояний, чтобы не извлекать корень
        long Dsq = D * D;
        // Создаём изначально каждая точка — отдельный кластер
        DSU dsu = new DSU(N); //  на N элементов
        // Проверяем все пары точек
        for (int i = 0; i < N; i++) { // внешний цикл по точкам
            for (int j = i + 1; j < N; j++) { // внутренний цикл по последующим точкам
                if (points[i].distSq(points[j]) < Dsq) { // если квадрат расстояния строго меньше D² — точки близки
                    dsu.union(i, j); // объединяем их кластеры
                }
            }
        }
        // Считаем размер каждого кластера
        Map<Integer, Integer> clusterSizes = new HashMap<>(); // карта: корень -> количество точек в кластере
        for (int i = 0; i < N; i++) {
            int root = dsu.find(i); // корень кластера точки i
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) + 1); // увеличиваем счётчик для этого корня на 1
        }

        // Достаём размеры и сортируем по возрастанию
        List<Integer> sizes = new ArrayList<>(clusterSizes.values()); // копируем все размеры в список
        Collections.sort(sizes); // сортируем по возрастанию

        // Печатаем размеры через пробел
        StringBuilder sb = new StringBuilder(); // строитель строк для эффективной конкатенации
        for (int i = 0; i < sizes.size(); i++) { // цикл по размерам
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));   // добавляем очередной размер
        }
        System.out.println(sb); // печатаем результат с новой строки

        scanner.close(); // закрываем сканер
    }
}