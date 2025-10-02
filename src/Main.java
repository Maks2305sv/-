import java.util.Random;
import java.util.Scanner;
public class Main {

    enum Cellstatus {
        FLAG("^ "),
        CLOSE("* "),
        MINED("! "),
        EMPTY("# "),   // внутренняя пустая (0)
        EMPTY1("1 "),
        EMPTY2("2 "),
        EMPTY3("3 "),
        EMPTY4("4 "),
        EMPTY5("5 "),
        EMPTY6("6 "),
        EMPTY7("7 "),
        EMPTY8("8 "),
        PROM("@ ");    // отображение «пустой раскрытой» для пользователя

        String value;
        Cellstatus(String value) { this.value = value; }
    }

    enum Playstate {
        WIN("you winner"),
        LOSE("you loser"),
        INPROGRESS("in progress");
        String value;
        Playstate(String value) { this.value = value; }
    }



    // ---------- ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ----------

    static boolean isNumber(Cellstatus cs) {
        return cs == Cellstatus.EMPTY1 ||
                cs == Cellstatus.EMPTY2 ||
                cs == Cellstatus.EMPTY3 ||
                cs == Cellstatus.EMPTY4 ||
                cs == Cellstatus.EMPTY5 ||
                cs == Cellstatus.EMPTY6 ||
                cs == Cellstatus.EMPTY7 ||
                cs == Cellstatus.EMPTY8;
    }

    static void printUser(Cellstatus[][] user) {
        int n = user.length;
        System.out.print("   ");
        for (int j = 1; j <= n; j++) System.out.print(j + (j < 10 ? " " : "")); // простая шапка
        System.out.println();
        for (int i = 0; i < n; i++) {
            System.out.printf("%2d ", (i + 1));
            for (int j = 0; j < n; j++) {
                System.out.print(user[i][j].value);
            }
            System.out.println();
        }
    }

    static void revealAllMines(Cellstatus[][] comp, Cellstatus[][] user) {
        int n = user.length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (comp[i + 1][j + 1] == Cellstatus.MINED) {
                    user[i][j] = Cellstatus.MINED;
                }
            }
        }
    }

    static int countRevealedSafe(Cellstatus[][] user) {
        int n = user.length, cnt = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                Cellstatus cs = user[i][j];
                if (cs == Cellstatus.PROM || isNumber(cs)) cnt++;
            }
        return cnt;
    }

    // Рекурсивное раскрытие как в классическом сапёре
    static void revealFrom(Cellstatus[][] comp, Cellstatus[][] user, int size, int i, int j) {
        // i,j — индексы user: [0..size-1]
        if (i < 0 || i >= size || j < 0 || j >= size) return;

        // Флаги и уже раскрытые — не трогаем
        if (user[i][j] == Cellstatus.FLAG) return;
        if (user[i][j] != Cellstatus.CLOSE && user[i][j] != Cellstatus.FLAG) return;

        Cellstatus src = comp[i + 1][j + 1];

        // Мина — открыли (проигрыш обработаем снаружи)
        if (src == Cellstatus.MINED) {
            user[i][j] = Cellstatus.MINED;
            return;
        }

        // Число — просто открыть
        if (isNumber(src)) {
            user[i][j] = src;
            return;
        }

        // Пустая — раскрываем и распространяемся на соседей
        if (src == Cellstatus.EMPTY) {
            user[i][j] = Cellstatus.PROM;

            for (int di = -1; di <= 1; di++) {
                for (int dj = -1; dj <= 1; dj++) {
                    if (di == 0 && dj == 0) continue;
                    int ni = i + di, nj = j + dj;
                    if (ni < 0 || ni >= size || nj < 0 || nj >= size) continue;

                    Cellstatus neigh = comp[ni + 1][nj + 1];
                    if (neigh == Cellstatus.EMPTY) {
                        // рекурсивно тянем пустоту
                        if (user[ni][nj] == Cellstatus.CLOSE) {
                            revealFrom(comp, user, size, ni, nj);
                        }
                    } else if (isNumber(neigh)) {
                        // граница пустой области — просто открыть цифру
                        if (user[ni][nj] == Cellstatus.CLOSE) {
                            user[ni][nj] = neigh;
                        }
                    }
                }
            }
        }
    }

    // Подсчёт числа мин вокруг для всех пустых клеток
    static void computeAdjacency(Cellstatus[][] comp, int size) {
        for (int i = 1; i <= size; i++) {
            for (int j = 1; j <= size; j++) {

                if (comp[i][j] != Cellstatus.EMPTY) continue;

                int cnt = 0;
                for (int di = -1; di <= 1; di++) {
                    for (int dj = -1; dj <= 1; dj++) {
                        if (di == 0 && dj == 0) continue;
                        if (comp[i + di][j + dj] == Cellstatus.MINED) cnt++;
                    }
                }
                switch (cnt) {
                    case 0:
                        comp[i][j] = Cellstatus.EMPTY;
                        break;
                    case 1:
                        comp[i][j] = Cellstatus.EMPTY1;
                        break;
                    case 2:
                        comp[i][j] = Cellstatus.EMPTY2;
                        break;
                    case 3:
                        comp[i][j] = Cellstatus.EMPTY3;
                        break;
                    case 4:
                        comp[i][j] = Cellstatus.EMPTY4;
                        break;
                    case 5:
                        comp[i][j] = Cellstatus.EMPTY5;
                        break;
                    case 6:
                        comp[i][j] = Cellstatus.EMPTY6;
                        break;
                    case 7:
                        comp[i][j] = Cellstatus.EMPTY7;
                        break;
                    case 8:
                        comp[i][j] = Cellstatus.EMPTY8;
                        break;
                }
            }
        }
    }

    static void setBorder(Cellstatus[][] comp, int size) {
        for (int k = 0; k < size + 2; k++) {
            comp[0][k] = Cellstatus.CLOSE;
            comp[size + 1][k] = Cellstatus.CLOSE;
            comp[k][0] = Cellstatus.CLOSE;
            comp[k][size + 1] = Cellstatus.CLOSE;
        }
    }

    // ---------- MAIN (игровой цикл) ----------

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();

        System.out.println("Введите размер поля N и число мин M (например: 9 10):");
        int size, bombs;
        while (true) {
            size = sc.nextInt();
            bombs = sc.nextInt();
            if (size >= 2 && bombs >= 1 && bombs < size * size) break;
            System.out.println("Повторите ввод: N>=2, 1<=M<N*N");
        }

        // Внутреннее поле компьютера: (size+2)x(size+2) с рамкой
        Cellstatus[][] comp = new Cellstatus[size + 2][size + 2];
        // Поле пользователя: size x size
        Cellstatus[][] user = new Cellstatus[size][size];

        // Инициализация
        for (int i = 0; i < size + 2; i++)
            for (int j = 0; j < size + 2; j++)
                comp[i][j] = Cellstatus.EMPTY;

        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                user[i][j] = Cellstatus.CLOSE;

        // Расставляем мины в [1..size][1..size]
        int placed = 0;
        while (placed < bombs) {
            int r = 1 + random.nextInt(size);
            int c = 1 + random.nextInt(size);
            if (comp[r][c] == Cellstatus.MINED) continue;
            comp[r][c] = Cellstatus.MINED;
            placed++;
        }

        // Ставим рамку и считаем числа
        setBorder(comp, size);
        computeAdjacency(comp, size);

        // Игровой цикл
        Playstate state = Playstate.INPROGRESS;

        System.out.println("\nКоманды:");
        System.out.println("  o i j   — открыть (строка i, столбец j), индексы 1-based");
        System.out.println("  f i j   — поставить/снять флаг");
        System.out.println("  q       — выход\n");

        while (state == Playstate.INPROGRESS) {
            printUser(user);

            System.out.print("> ");
            String cmd = sc.next();

            if (cmd.equalsIgnoreCase("q")) {
                System.out.println("Выход. Пока!");
                return;
            } else if (cmd.equalsIgnoreCase("o")) {
                int ri = sc.nextInt();
                int rj = sc.nextInt();
                int i = ri - 1, j = rj - 1;
                if (i < 0 || i >= size || j < 0 || j >= size) {
                    System.out.println("За пределами поля.");
                    continue;
                }

                // Нельзя открывать флаг
                if (user[i][j] == Cellstatus.FLAG) {
                    System.out.println("Сначала снимите флаг (команда f).");
                    continue;
                }

                // Если мина — проигрыш
                if (comp[i + 1][j + 1] == Cellstatus.MINED) {
                    revealAllMines(comp, user);
                    printUser(user);
                    System.out.println(Playstate.LOSE.value);
                    return;
                }

                // Иначе рекурсивно раскрываем
                revealFrom(comp, user, size, i, j);

                // Проверка победы
                int revealedSafe = countRevealedSafe(user);
                int need = size * size - bombs;
                if (revealedSafe == need) {
                    printUser(user);
                    System.out.println(Playstate.WIN.value);
                    return;
                }

            } else if (cmd.equalsIgnoreCase("f")) {
                int ri = sc.nextInt();
                int rj = sc.nextInt();
                int i = ri - 1, j = rj - 1;
                if (i < 0 || i >= size || j < 0 || j >= size) {
                    System.out.println("За пределами поля.");
                    continue;
                }
                if (user[i][j] == Cellstatus.CLOSE) {
                    user[i][j] = Cellstatus.FLAG;
                } else if (user[i][j] == Cellstatus.FLAG) {
                    user[i][j] = Cellstatus.CLOSE;
                } else {
                    System.out.println("Эта клетка уже открыта.");
                }
            } else {
                System.out.println("Неизвестная команда.");
            }
        }
    }


    // открытие цифр
//        for (int num1 = 0; num1 < list1.toArray().length - 1; num1++) {
//            if (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.PROM) {
//                fielduser[list1.get(num1)][list1.get(num1 + 1)] = Cellstatus.EMPTY;
//                int[] imassive = {list1.get(num1) - 1, list1.get(num1), list1.get(num1) + 1};
//                int[] jmassive = {list1.get(num1 + 1) - 1, list1.get(num1 + 1), list1.get(num1 + 1) + 1};
//                for (int bebra1 : imassive) {
//                    for (int bebra2 : jmassive) {
//                        if (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY1 ||
//                                (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY2) ||
//                                (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY3) ||
//                                (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY4) ||
//                                (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY5) ||
//                                (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY6) ||
//                                (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY7) ||
//                                (fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1] == Cellstatus.EMPTY8)) {
//                            fielduser[list1.get(num1)][list1.get(num1 + 1)] = fieldcomp[list1.get(num1) + 1][list1.get(num1 + 1) + 1];
//                        }
//
//
//                    }
//                }
//
//
//            }
//        }

}
