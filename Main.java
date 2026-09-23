import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Plumber / brick wall: minimum number of Green bricks to break to connect S to D.
 *
 * Each brick (not each unit cell) is a node. Two bricks are adjacent when they share
 * an edge. Red bricks are walls. Entering a Green brick costs 1; S and D cost 0.
 * Since every intermediate node costs exactly 1, a plain BFS over bricks is optimal:
 * answer = (number of bricks on the shortest S->D path) - 2.
 *
 * Complexity: O(N^2) time and memory (N <= 25).
 */
public class Main {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        String line = nextNonEmpty(br);
        if (line == null) {
            return;
        }
        int n = Integer.parseInt(line.trim());

        int[][] id = new int[n][n];
        List<int[]> bricks = new ArrayList<>(); // {row, startCol, length}
        List<Character> types = new ArrayList<>();
        int src = -1;
        int dst = -1;

        for (int r = 0; r < n; r++) {
            String row = nextNonEmpty(br);
            if (row == null) {
                row = "";
            }
            int col = 0;
            int i = 0;
            int len = row.length();
            while (i < len && col < n) {
                char ch = row.charAt(i);
                if (!Character.isDigit(ch)) {
                    i++; // skip spaces or stray characters
                    continue;
                }
                int size = 0;
                while (i < len && Character.isDigit(row.charAt(i))) {
                    size = size * 10 + (row.charAt(i) - '0');
                    i++;
                }
                while (i < len && Character.isWhitespace(row.charAt(i))) {
                    i++;
                }
                if (i >= len) {
                    break;
                }
                char type = Character.toUpperCase(row.charAt(i++));
                size = Math.min(size, n - col);
                if (size <= 0) {
                    continue;
                }

                int b = bricks.size();
                bricks.add(new int[] {r, col, size});
                types.add(type);
                if (type == 'S') {
                    src = b;
                } else if (type == 'D') {
                    dst = b;
                }
                for (int c = col; c < col + size; c++) {
                    id[r][c] = b;
                }
                col += size;
            }
            // Any unfilled cells (malformed input) are treated as Red.
            if (col < n) {
                int b = bricks.size();
                bricks.add(new int[] {r, col, n - col});
                types.add('R');
                for (int c = col; c < n; c++) {
                    id[r][c] = b;
                }
            }
        }

        System.out.println(solve(n, id, bricks, types, src, dst));
    }

    private static int solve(int n, int[][] id, List<int[]> bricks, List<Character> types,
                             int src, int dst) {
        if (src < 0 || dst < 0) {
            return -1;
        }
        if (src == dst) {
            return 0;
        }

        int count = bricks.size();
        int[] dist = new int[count];
        java.util.Arrays.fill(dist, -1);
        int[] queue = new int[count];
        int head = 0;
        int tail = 0;
        queue[tail++] = src;
        dist[src] = 0;

        while (head < tail) {
            int cur = queue[head++];
            int[] brick = bricks.get(cur);
            int r = brick[0];
            for (int c = brick[1]; c < brick[1] + brick[2]; c++) {
                for (int d = 0; d < 4; d++) {
                    int nr = r + DR[d];
                    int nc = c + DC[d];
                    if (nr < 0 || nr >= n || nc < 0 || nc >= n) {
                        continue;
                    }
                    int nb = id[nr][nc];
                    if (dist[nb] != -1) {
                        continue;
                    }
                    char t = types.get(nb);
                    if (t == 'D') {
                        // dist[cur] = number of green bricks broken so far.
                        return dist[cur];
                    }
                    if (t == 'G') {
                        dist[nb] = dist[cur] + 1;
                        queue[tail++] = nb;
                    }
                }
            }
        }
        return -1; // destination unreachable
    }

    private static String nextNonEmpty(BufferedReader br) throws IOException {
        String s;
        while ((s = br.readLine()) != null) {
            if (!s.trim().isEmpty()) {
                return s;
            }
        }
        return null;
    }
}
