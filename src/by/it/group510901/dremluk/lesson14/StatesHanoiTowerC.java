package by.it.group510901.dremluk.lesson14;
import java.util.Scanner;

public class StatesHanoiTowerC {
    static class DSU {
        int[] parent;
        int[] size;
        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }
        int find(int x) {
            while (parent[x] != x) { // пока x не корень
                parent[x] = parent[parent[x]]; // перевешиваем x к деду
                x = parent[x];                 // поднимаемся на уровень выше
            }
            return x;
        }
        // Объединяет множества, содержащие a и b
        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) return;
            if (size[ra] < size[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;     // rb — корень меньшего дерева
            }
            parent[rb] = ra;          // корень меньшего становится потомком большего
            size[ra] += size[rb];     // обновляем размер нового корня
        }
    }
    static int[][] towers; // диск
    static int[] heights;  // сколько дисков

    // Перекладывает верхний диск со стержня from на стержень to
    static void move(int from, int to) {
        int disk = towers[from][heights[from] - 1]; // берём верхний диск на from
        heights[from]--;                            // убираем его со from
        towers[to][heights[to]] = disk;             // кладём на верх to
        heights[to]++;
    }
    // Возвращает новый
    static int solve(int n, int from, int to, int aux, int stepIndex, int[] stepKeys) {
        if (n == 0) return stepIndex;

        // переложить n-1 диск
        stepIndex = solve(n - 1, from, aux, to, stepIndex, stepKeys);

        // переложить самый большой диск
        move(from, to); // выполняем ход

        // записываем максимальную высоту среди трёх стержней ПОСЛЕ хода
        stepKeys[stepIndex] = Math.max(heights[0], Math.max(heights[1], heights[2])); // ключ шага = максимум высот
        stepIndex++; // увеличиваем номер шага

        //  переложить n-1 диск
        stepIndex = solve(n - 1, aux, to, from, stepIndex, stepKeys);

        return stepIndex;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt(); // читаем количество дисков N
        scanner.close();
        if (N <= 0) { // если N некорректно
            System.out.println(); // печатаем пустую строку
            return;
        }
        long stepsLong = (1L << N) - 1; // сдвиг влево = 2^N, минус 1 = количество ходов
        // Если не влезает сообщаем и выходим
        if (stepsLong > Integer.MAX_VALUE - 8) { // проверяем, влезает ли в int
            System.out.println("N слишком велико");
            return;
        }
        int steps = (int) stepsLong; // приводим к int
        towers = new int[3][N]; // три стержня по N позиций
        heights = new int[3];
        for (int i = 0; i < N; i++) { // заполняем первый стержень
            towers[0][i] = N - i; // снизу больший диск (N), сверху меньший (1)
        }
        heights[0] = N; // на первом стержне N дисков
        heights[1] = 0;
        heights[2] = 0;

        // Моделируем все ходы, записывая после каждого максимальную высоту
        int[] stepKeys = new int[steps];
        // массив ключей для каждого хода
        solve(N, 0, 1, 2, 0, stepKeys); // запускаем рекурсию

        // количеству шагов
        DSU dsu = new DSU(steps);

        // firstStepOfKey[key] — индекс первого шага с максимальной высотой key
        int[] firstStepOfKey = new int[N + 2]; // ключи от 1 до N, размер N+2 — с запасом
        for (int k = 0; k <= N + 1; k++) firstStepOfKey[k] = -1; // инициализация -1 (ещё не встречался)

        // Группируем шаги по одинаковому значению максимальной высоты
        for (int i = 0; i < steps; i++) { // проходим по всем шагам
            int key = stepKeys[i]; // ключ текущего шага
            if (firstStepOfKey[key] == -1) { // если ключ встречается впервые
                // Первый шаг с таким ключом — запоминаем
                firstStepOfKey[key] = i; // запоминаем индекс первого шага с этим ключом
            } else { // ключ уже встречался
                // Объединяем с первым шагом того же ключа
                dsu.union(i, firstStepOfKey[key]); // объединяем текущий шаг с первым шагом того же ключа
            }
        }

        // Собираем размеры всех компонент DSU
        int[] rootSizes = new int[steps]; // массив размеров компонент (не больше steps)
        int countRoots = 0; // сколько корней (компонент) нашли

        // Отмечаем, какие индексы являются корнями
        boolean[] isRoot = new boolean[steps]; // isRoot[i] = true, если i — корень компоненты
        for (int i = 0; i < steps; i++) { // проходим по всем шагам
            isRoot[dsu.find(i)] = true; // корень шага i — точно корень компоненты
        }

        // Для каждого корня берём размер его компоненты
        for (int i = 0; i < steps; i++) { // проходим по всем индексам
            if (isRoot[i]) { // если i — корень
                rootSizes[countRoots++] = dsu.size[i]; // записываем размер его компоненты
            }
        }

        // Сортировка вставками по возрастанию (только первые countRoots элементов)
        for (int i = 1; i < countRoots; i++) { // начиная со второго элемента
            int key = rootSizes[i]; // текущий элемент для вставки
            int j = i - 1; // идём влево по отсортированной части
            while (j >= 0 && rootSizes[j] > key) { // пока элемент слева больше key
                rootSizes[j + 1] = rootSizes[j]; // сдвигаем его вправо
                j--; // идём дальше влево
            }
            rootSizes[j + 1] = key; // вставляем key на его место
        }

        // Печатаем размеры компонент через пробел
        StringBuilder sb = new StringBuilder(); // строитель строк для эффективной конкатенации
        for (int i = 0; i < countRoots; i++) { // цикл по всем компонентам
            if (i > 0) sb.append(' '); // пробел перед каждым элементом, кроме первого
            sb.append(rootSizes[i]);   // добавляем очередной размер
        }
        System.out.println(sb); // печатаем результат с новой строки
    }
}