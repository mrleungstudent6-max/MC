package net.tejty.gamediscs.smoke;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.phys.Vec2;
import net.tejty.gamediscs.games.gamediscs.*;
import net.tejty.gamediscs.games.util.*;

/**
 * Plays the games for the video. They only read the game and press its keys, nothing in the game is changed.
 */
final class GameBots {
    static volatile Consumer<String> log;
    static final int W = 87, S = 83, A = 65, D = 68, SPACE = 32, ENTER = 257;

    static Bot create(String name) {
        return switch (name) {
            case "flappy_bird" -> new Flappy();
            case "slime" -> new Slime();
            case "blocktris" -> new Blocktris();
            case "tnt_sweeper" -> new Sweeper();
            case "pong" -> new Pong();
            case "froggie" -> new Froggie();
            case "rabbit" -> new Rabbit();
            default -> throw new IllegalArgumentException(name);
        };
    }

    abstract static class Bot {
        private int held = 0;
        private int score = -1;

        /** After every client tick */
        final void tick(Game game) {
            if (game.score != score) {
                score = game.score;
                if (log != null) log.accept("score " + score);
            }
            int key = 0;
            if (game.stage != GameStage.PLAYING) {
                if (game.ticks > 25 && held == 0) key = SPACE;
                if (game.stage == GameStage.DIED && game.ticks == 2 && log != null) log.accept("DIED");
            } else {
                key = play(game, held);
            }
            if (key != held) {
                if (held != 0) VideoShoot.key(held, false);
                if (key != 0) VideoShoot.key(key, true);
                held = key;
            }
        }

        /** Returns the key to hold until the next tick, 0 for none. held is the key held now. */
        abstract int play(Game game, int held);

        /** Start of the recording */
        abstract boolean ready(Game game);

        double seconds() {
            return 10;
        }
    }

    @SuppressWarnings("unchecked")
    static <T> T get(Object object, String name) {
        try {
            Field field = object.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return (T) field.get(object);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /** Looks ahead: is there a series of jumps that survives? */
    abstract static class Jumper extends Bot {
        private Set<Long> dead;

        abstract boolean hits(int tick, float y);

        abstract float[] step(float y, float v);

        abstract boolean canJump(float y);

        abstract float jump();

        abstract int depth();

        private boolean survives(int tick, float y, float v, int sinceJump) {
            if (tick > depth()) return true;
            long id = ((long) tick << 48) ^ ((long) Math.round(y * 8) << 24) ^ ((long) (Math.round(v * 8) + 4000) << 3) ^ Math.min(sinceJump, 4);
            if (dead.contains(id)) return false;
            float[] next = step(y, v);
            if (!hits(tick, next[0]) && survives(tick + 1, next[0], next[1], sinceJump + 1)) return true;
            if (sinceJump >= 4 && canJump(y)) {
                next = step(y, jump());
                if (!hits(tick, next[0]) && survives(tick + 1, next[0], next[1], 1)) return true;
            }
            dead.add(id);
            return false;
        }

        final int decide(float y, float v, int held) {
            dead = new HashSet<>();
            if (held == SPACE) return 0;
            float[] next = step(y, v);
            if (!hits(1, next[0]) && survives(2, next[0], next[1], 4)) return 0;
            return canJump(y) ? SPACE : 0;
        }
    }

    static final class Flappy extends Jumper {
        private List<float[]> pipes;

        @Override
        int play(Game game, int held) {
            Sprite bird = get(game, "bird");
            pipes = new ArrayList<>();
            for (Sprite p : GameBots.<List<Sprite>>get(game, "pipes")) pipes.add(new float[]{p.getX(), p.getY(), p.getX() + p.getWidth(), p.getY() + p.getHeight()});
            return decide(bird.getY(), bird.getVelocity().y, held);
        }

        @Override
        boolean hits(int t, float y) {
            if (y < 1 || y + 8 > 83) return true;
            for (float[] p : pipes) if (20 < p[2] - 2.5f * t + 2.5f && 30 > p[0] - 2.5f * t && y < p[3] + 1 && y + 8 > p[1] - 1) return true;
            return false;
        }

        @Override
        float[] step(float y, float v) {
            return new float[]{y + v, (v + 0.75f) * 0.9f};
        }

        @Override
        boolean canJump(float y) {
            return true;
        }

        @Override
        float jump() {
            return -4.5f;
        }

        @Override
        int depth() {
            return 45;
        }

        @Override
        boolean ready(Game game) {
            return game.stage == GameStage.PLAYING && game.score >= 5;
        }
    }

    static final class Rabbit extends Jumper {
        private List<Float> cactus;
        private float speed;

        @Override
        int play(Game game, int held) {
            Sprite rabbit = get(game, "rabbit");
            speed = GameBots.<Float>get(game, "speed");
            cactus = new ArrayList<>();
            for (Sprite c : GameBots.<List<Sprite>>get(game, "cactus")) cactus.add(c.getX());
            return decide(rabbit.getY(), rabbit.getVelocity().y, held);
        }

        @Override
        boolean hits(int t, float y) {
            for (float x : cactus) if (10 < x + speed * (t - 1) + 9 && 26 > x + speed * t - 1 && y + 16 > 73.5f) return true;
            return false;
        }

        @Override
        float[] step(float y, float v) {
            y += v;
            return y >= 68 ? new float[]{68, 0} : new float[]{y, v + 1};
        }

        @Override
        boolean canJump(float y) {
            return y >= 68;
        }

        @Override
        float jump() {
            return -6;
        }

        @Override
        int depth() {
            return 40;
        }

        @Override
        boolean ready(Game game) {
            return game.stage == GameStage.PLAYING && game.score >= 12;
        }

        @Override
        double seconds() {
            return 5;
        }
    }

    static final class Slime extends Bot {
        private int decided = -1;

        @Override
        int play(Game game, int held) {
            // The slime moves every 5 ticks: press right after a move, release before the next one
            int phase = (game.ticks - 1) % 5;
            if (phase == 3) return 0;
            if (phase != 0 || decided == game.ticks) return held;
            decided = game.ticks;
            List<Vec2> slime = get(game, "slime");
            Vec2 apple = GameBots.<Sprite>get(game, "apple").getPos();
            int goal = cell(Math.round((apple.x - 6) / 8), Math.round((apple.y - 2) / 8));
            boolean[] blocked = new boolean[16 * 12];
            for (int i = 0; i < 7; i++) blocked[i] = true;
            for (Vec2 part : slime) blocked[cell((int) part.x, (int) part.y)] = true;
            Vec2 head = slime.getLast();
            int x = (int) head.x, y = (int) head.y, best = -1;
            double bestValue = -1e9;
            int[] keys = {W, S, A, D}, dx = {0, 0, -1, 1}, dy = {-1, 1, 0, 0};
            for (int k = 0; k < 4; k++) {
                int nx = x + dx[k], ny = y + dy[k];
                if (nx < 0 || ny < 0 || nx > 15 || ny > 11 || blocked[cell(nx, ny)]) continue;
                int[] distance = flood(cell(nx, ny), blocked);
                int room = 0;
                for (int d : distance) if (d >= 0) room++;
                double value = room < slime.size() + 3 ? room - 1000 : distance[goal] < 0 ? -500 : -distance[goal];
                if (value > bestValue) {
                    bestValue = value;
                    best = keys[k];
                }
            }
            if (best < 0) return 0;
            Vec2 direction = get(game, "direction");
            int now = direction.y < 0 ? W : direction.y > 0 ? S : direction.x < 0 ? A : D;
            return best == now ? 0 : best;
        }

        private static int cell(int x, int y) {
            return y * 16 + x;
        }

        private static int[] flood(int from, boolean[] blocked) {
            int[] distance = new int[blocked.length];
            Arrays.fill(distance, -1);
            distance[from] = 0;
            ArrayDeque<Integer> queue = new ArrayDeque<>(List.of(from));
            while (!queue.isEmpty()) {
                int c = queue.poll(), x = c % 16, y = c / 16;
                for (int[] d : new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}}) {
                    int nx = x + d[0], ny = y + d[1];
                    if (nx < 0 || ny < 0 || nx > 15 || ny > 11 || blocked[cell(nx, ny)] || distance[cell(nx, ny)] >= 0) continue;
                    distance[cell(nx, ny)] = distance[c] + 1;
                    queue.add(cell(nx, ny));
                }
            }
            return distance;
        }

        @Override
        boolean ready(Game game) {
            return game.stage == GameStage.PLAYING && game.score >= 14;
        }
    }

    static final class Blocktris extends Bot {
        private Object planned;
        private int turns, column;

        @Override
        int play(Game game, int held) {
            if (held != 0 || game.ticks < 8) return 0;
            BlocktrisPiece piece = get(game, "piece");
            Grid grid = ((BlocktrisGame) game).grid;
            List<List<Vec2>> variants = get(piece, "variants");
            int x = GameBots.<Integer>get(piece, "x"), y = GameBots.<Integer>get(piece, "y"), rotation = GameBots.<Integer>get(piece, "rotation");
            if (planned != piece) {
                planned = piece;
                double best = -1e9;
                for (int r = 0; r < variants.size(); r++) {
                    for (int column = -1; column < 11; column++) {
                        double value = value(grid, variants.get(r), column);
                        if (value > best) {
                            best = value;
                            turns = r;
                            this.column = column;
                        }
                    }
                }
                return 0; // Think for a tick
            }
            if (game.ticks % 3 != 0) return 0;
            if (rotation != turns) return W;
            if (x > column) return A;
            if (x < column) return D;
            int fall = 0;
            while (!touches(grid, variants.get(rotation), x, y + fall + 1)) fall++;
            return fall > 0 ? SPACE : 0;
        }

        private static boolean touches(Grid grid, List<Vec2> parts, int x, int y) {
            for (Vec2 p : parts) {
                int px = (int) p.x + x, py = (int) p.y + y;
                if (px < 0 || py < 0 || px >= grid.width() || py >= grid.height() || grid.get(px, py) != 0) return true;
            }
            return false;
        }

        private static double value(Grid grid, List<Vec2> parts, int x) {
            int y = 1;
            if (touches(grid, parts, x, y)) return -1e9;
            while (!touches(grid, parts, x, y + 1)) y++;
            boolean[][] full = new boolean[grid.width()][grid.height()];
            for (int i = 0; i < grid.width(); i++) for (int j = 0; j < grid.height(); j++) full[i][j] = grid.get(i, j) != 0;
            for (Vec2 p : parts) full[(int) p.x + x][(int) p.y + y] = true;
            int lines = 0, holes = 0, height = 0, bumps = 0, last = -1;
            for (int j = 0; j < grid.height(); j++) {
                boolean line = true;
                for (int i = 0; i < grid.width(); i++) line &= full[i][j];
                if (line) lines++;
            }
            for (int i = 0; i < grid.width(); i++) {
                int top = 0;
                for (int j = 0; j < grid.height(); j++) {
                    if (full[i][j] && top == 0) top = grid.height() - j;
                    if (!full[i][j] && top > 0) holes++;
                }
                height += top;
                if (last >= 0) bumps += Math.abs(top - last);
                last = top;
            }
            return lines * 0.76 - height * 0.51 - holes * 0.8 - bumps * 0.18;
        }

        @Override
        boolean ready(Game game) {
            return game.stage == GameStage.PLAYING && game.score >= 6;
        }

        @Override
        double seconds() {
            return 16;
        }
    }

    static final class Sweeper extends Bot {
        @Override
        int play(Game game, int held) {
            if (held != 0) return 0;
            Grid grid = get(game, "grid");
            List<Vec2> bombs = get(game, "bombs");
            Vec2 at = get(game, "selectionPos");
            int x = Math.round(at.x), y = Math.round(at.y), tx = -1, ty = -1;
            double best = 1e9;
            boolean bomb = false;
            for (int i = 0; i < grid.width(); i++) {
                for (int j = 0; j < grid.height(); j++) {
                    if (grid.get(i, j) != 0 || !known(grid, i, j)) continue;
                    double distance = Math.abs(i - x) + Math.abs(j - y);
                    if (distance >= best) continue;
                    best = distance;
                    tx = i;
                    ty = j;
                    bomb = false;
                    for (Vec2 b : bombs) if ((int) b.x == i && (int) b.y == j) bomb = true;
                }
            }
            if (tx < 0) return 0;
            if (x < tx) return D;
            if (x > tx) return A;
            if (y < ty) return S;
            if (y > ty) return W;
            return bomb ? ENTER : SPACE;
        }

        /** Next to an open field */
        private static boolean known(Grid grid, int x, int y) {
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    if (x + i < 0 || y + j < 0 || x + i >= grid.width() || y + j >= grid.height()) continue;
                    int tile = grid.get(x + i, y + j);
                    if (tile >= 2 && tile <= 10) return true;
                }
            }
            return false;
        }

        @Override
        boolean ready(Game game) {
            return game.stage == GameStage.PLAYING && game.score >= 60;
        }
    }

    static final class Pong extends Bot {
        private int side = 1, lastVx;

        @Override
        int play(Game game, int held) {
            Sprite player = get(game, "player"), ball = get(game, "ball"), other = get(game, "oponent");
            float x = ball.getX(), y = ball.getY(), vx = ball.getVelocity().x, vy = ball.getVelocity().y;
            float target = 50;
            if (vx < 0 && GameBots.<Integer>get(game, "ballTimer") < 10) {
                for (int i = 0; i < 200 && x > 15; i++) {
                    x += vx;
                    y += vy;
                    if (y < 0 || y > 96) {
                        y -= vy;
                        vy = -vy;
                    }
                }
                // Hit it with the edge of the paddle, away from the opponent
                side = other.getCenterPos().y > 50 ? 1 : -1;
                target = y + 2 + side * 8;
            }
            float center = player.getCenterPos().y;
            return center < target - 1.6f ? S : center > target + 1.6f ? W : 0;
        }

        @Override
        boolean ready(Game game) {
            return game.stage == GameStage.PLAYING && game.score >= 2 && GameBots.<Integer>get(game, "ballTimer") == 0;
        }

        @Override
        double seconds() {
            return 22;
        }
    }

    static final class Froggie extends Bot {
        private static final int DEPTH = 90;

        private record State(int t, float x, int row, int pause, State from, int key) {
        }

        /** Obstacles per game tick: x, width, row, speed */
        private static List<List<float[]>> simulate(List<Sprite> sprites) {
            List<List<float[]>> result = new ArrayList<>();
            List<float[]> now = new ArrayList<>();
            for (Sprite s : sprites) now.add(new float[]{s.getX(), s.getWidth(), Math.round(s.getY() / 7), s.getVelocity().x});
            result.add(now);
            for (int t = 1; t <= DEPTH; t++) {
                List<float[]> next = new ArrayList<>();
                for (float[] s : now) {
                    float old = s[0], x = old + s[3];
                    next.add(new float[]{x, s[1], s[2], s[3]});
                    if (old > 0 && x <= 0) next.add(new float[]{140, s[1], s[2], s[3]});
                    if (old + s[1] < 140 && x + s[1] >= 140) next.add(new float[]{-s[1], s[1], s[2], s[3]});
                }
                next.removeIf(s -> s[0] + s[1] < 0 || s[0] > 140);
                result.add(next);
                now = next;
            }
            return result;
        }

        @Override
        int play(Game game, int held) {
            if (held != 0) return 0;
            if (game.ticks % 2 != 1 || game.ticks < 8 || GameBots.<Integer>get(game, "moveCooldown") < 2) return 0;
            Sprite frog = get(game, "frog");
            var carts = simulate(get(game, "minecarts"));
            var logs = simulate(get(game, "logs"));
            List<Integer> holes = get(game, "holes");
            List<Boolean> full = get(game, "isHoleFull");
            ArrayDeque<State> queue = new ArrayDeque<>();
            Set<Long> seen = new HashSet<>();
            queue.add(new State(0, frog.getX(), Math.round(frog.getY() / 7), 0, null, 0));
            State farthest = null;
            while (!queue.isEmpty()) {
                State s = queue.poll();
                if (s.t >= DEPTH - 1) break;
                for (int key : s.pause > 0 ? new int[]{0} : new int[]{W, 0, A, D, S}) {
                    float x = s.x + (key == A ? -7 : key == D ? 7 : 0);
                    int row = s.row + (key == W ? -1 : key == S ? 1 : 0), t = s.t + 1;
                    if (row > 13 || x < 3 || x > 130) continue;
                    if (row == 1) {
                        int tile = Math.round(x / 7);
                        boolean home = false;
                        for (int j = 0; j < holes.size(); j++) if (tile > holes.get(j) - 2 && tile < holes.get(j) + 1 && !full.get(j)) home = true;
                        if (!home) continue;
                        State first = new State(t, x, row, 0, s, key);
                        while (first.from.from != null) first = first.from;
                        return first.key;
                    }
                    boolean dies = false;
                    for (float[] c : carts.get(t)) if (c[2] == row && x < c[0] + c[1] + 1 && x + 7 > c[0] - 1) dies = true;
                    if (row > 1 && row < 7) {
                        float speed = Float.NaN;
                        for (float[] l : logs.get(t)) if (l[2] == row && x + 3.5f > l[0] + 1.5f && x + 3.5f < l[0] + l[1] - 1.5f) speed = l[3];
                        if (Float.isNaN(speed)) dies = true;
                        else x += speed;
                    }
                    if (dies || x < 0 || x > 133) continue;
                    int wait = key != 0 ? 2 : Math.max(0, s.pause - 1);
                    if (!seen.add(((long) t << 40) | ((long) Math.round(x) << 16) | (row << 4) | wait)) continue;
                    queue.add(new State(t, x, row, wait, s, key));
                }
            }
            return 0;
        }

        @Override
        boolean ready(Game game) {
            return game.stage == GameStage.PLAYING && game.score >= 10 && game.ticks < 12;
        }

        @Override
        double seconds() {
            return 14;
        }
    }
}
