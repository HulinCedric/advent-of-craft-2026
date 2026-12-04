import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Frost Golem: Alberon's simulation of the frost map. One move = one refactoring, played from this folder:
 *
 * <pre>
 *   java Golem.java look         look at the golem's size, between two moves
 *   java Golem.java play 30      play your move, with your call (the size it will leave, here 30)
 *   java Golem.java play 30 what you did    the same, saying what you did (optional, for git log)
 *   java Golem.java restart      new game: the starting code, three lives
 * </pre>
 *
 * The golem's size is the total cognitive complexity of the code in src/main, measured by detekt
 * (CognitiveComplexMethod). A function at 6 or more is a frost shard. The golem is back to its normal size when no shard is left.
 * Playing a move runs the tests. Green: the move is kept (committed, with what it does in the message). Red, or code
 * that does not compile: the simulated Great Frost cracks, the move is undone and you lose a life (the crack is kept in
 * .golem, not in git). Nothing real is touched: a maintenance crew takes the moves on site afterwards.
 *
 * Written in Java on purpose: a Kotlin project always has a JDK (java Golem.java), rarely the kotlin command.
 */
public class Golem {

    private static final int SHARD = 6;
    private static final int LIVES = 3;
    private static final int BAR_WIDTH = 25;

    private static final Path STATE = Path.of(".golem");
    private static final String CRACK = "crack.";
    private static final Path REPORT = Path.of("build", "reports", "detekt", "detekt.xml");
    private static final String SRC = "src";
    private static final String SIZE_RULESET = "-Pgolem.rules=size";

    private static final Pattern VIOLATION =
        Pattern.compile("<error\\b([^>]*)/>");
    private static final Pattern SCORE = Pattern.compile("function (\\S+) appears .*?complexity: (\\d+)");

    private static boolean fancy;

    public static void main(String[] args) throws Exception {
        fancy = System.out.charset().name().toUpperCase().startsWith("UTF");
        if (args.length == 0) {
            usage();
            return;
        }
        if (!Files.exists(Path.of("build.gradle.kts")) || !Files.isDirectory(Path.of(SRC))) {
            say("Run me from the exercise folder (the one with build.gradle.kts): java Golem.java " + String.join(" ", args));
            return;
        }
        if (!gitIsReady()) {
            return;
        }
        Properties state = loadState();
        if (args.length == 1 && args[0].equals("look")) {
            look(state);
        } else if (args.length == 1 && args[0].equals("restart")) {
            restart(state);
        } else if (args.length >= 2 && args[0].equals("play") && parseCall(args[1]) != null) {
            play(state, parseCall(args[1]), describe(Arrays.copyOfRange(args, 2, args.length)));
        } else {
            usage();
        }
    }

    // ---------------------------------------------------------------- the three commands

    private static void look(Properties state) throws Exception {
        if (moveInProgress()) {
            say("You have a move in progress: the golem only shows its size between two moves.");
            say("Make your call and play it (java Golem.java play <size>), or undo it (git restore src).");
            return;
        }
        say("Alberon's simulation. You look at the golem...");
        Files.deleteIfExists(REPORT);
        Run run = gradle("classes", "detekt", SIZE_RULESET);
        if (run.toolFailed()) {
            explainToolFailure(run);
            return;
        }
        if (!run.ok()) {
            say("The code does not compile. Check your clone, or start a new game: java Golem.java restart");
            printErrors(run);
            return;
        }
        Field field = readField();
        remember(state, field);
        show(field, state, null);
        if (field.normal()) {
            say("     The golem is back to its normal size: no function is at " + SHARD + " or more.");
        }
        saveState(state);
    }

    private static void play(Properties state, int call, String what) throws Exception {
        int lives = intOf(state, "lives");
        if (lives == 0) {
            say("Game over: the simulated Great Frost is broken. 'java Golem.java restart' starts a new game.");
            return;
        }
        if (!moveInProgress()) {
            say("Nothing has changed in src/ since your last move. Make a move first.");
            return;
        }
        int moves = intOf(state, "moves") + 1;
        state.setProperty("moves", String.valueOf(moves));
        say("Move " + moves + ", your call: " + call + "...");

        Files.deleteIfExists(REPORT);
        Run run = gradle("test", "detekt", SIZE_RULESET);
        if (run.toolFailed()) {
            state.setProperty("moves", String.valueOf(moves - 1));
            explainToolFailure(run);
            return;
        }
        if (!run.ok()) {
            revert();
            lives--;
            state.setProperty("lives", String.valueOf(lives));
            state.setProperty(CRACK + moves, what.isEmpty() ? "(not described)" : what);
            say("CRACK! The tests are red: the simulated Great Frost cracked. Your move is undone. You lose a life.");
            printErrors(run);
            showLast(state);
            if (lives == 0) {
                say("");
                say("GAME OVER. The simulated Great Frost is broken. Good thing it was a simulation.");
                say("Your moves are in 'git log' if you want to look back.");
                showCracks(state);
                say("'java Golem.java restart' starts a new game: the starting code, three lives.");
            }
            saveState(state);
            return;
        }

        commit("frost golem: move " + moves + " (call " + call + ")" + (what.isEmpty() ? "" : ": " + what));
        Field field = readField();
        Integer before = state.containsKey("lastSize") ? intOf(state, "lastSize") : null;
        remember(state, field);
        show(field, state, before);
        judgeCall(state, call, before, field.size());
        if (field.normal()) {
            celebrate(state);
        }
        saveState(state);
    }

    private static void restart(Properties state) throws Exception {
        String start = state.getProperty("start");
        git("reset", "-q", "--", SRC);
        git("checkout", "-q", "HEAD", "--", SRC);
        git("clean", "-fdq", "--", SRC);
        for (String added : git("diff", "--name-only", "--diff-filter=A", start, "HEAD", "--", SRC).lines()) {
            Files.deleteIfExists(Path.of(gitRoot(), added));
        }
        git("checkout", "-q", start, "--", SRC);
        if (moveInProgress()) {
            commit("frost golem: new game");
        }
        state.setProperty("lives", String.valueOf(LIVES));
        state.setProperty("moves", "0");
        state.setProperty("perfect", "0");
        state.remove("lastSize");
        state.stringPropertyNames().stream().filter(key -> key.startsWith(CRACK)).forEach(state::remove);
        saveState(state);
        say("New game: the starting code is back, and so are your three lives.");
        look(state);
    }

    // ---------------------------------------------------------------- the field

    private record MethodSize(String method, int size) {
        boolean isShard() {
            return size >= SHARD;
        }
    }

    // Every method above 0, the biggest first (a method at 0 is not reported).
    private record Field(int size, List<MethodSize> methods) {
        boolean normal() {
            return methods.stream().noneMatch(MethodSize::isShard);
        }
    }

    private static Field readField() throws IOException {
        int size = 0;
        List<MethodSize> methods = new ArrayList<>();
        if (Files.exists(REPORT)) {
            Matcher violation = VIOLATION.matcher(Files.readString(REPORT));
            while (violation.find()) {
                String attributes = violation.group(1);
                Matcher score = SCORE.matcher(attribute(attributes, "message"));
                if (!attributes.contains("source=\"detekt.CognitiveComplexMethod\"") || !score.find()) {
                    continue;
                }
                int value = Integer.parseInt(score.group(2));
                size += value;
                methods.add(new MethodSize(score.group(1), value));
            }
        }
        methods.sort(Comparator.comparingInt(MethodSize::size).reversed());
        return new Field(size, methods);
    }

    private static void show(Field field, Properties state, Integer before) {
        say(sizeLine(field.size(), state, before));
        int width = field.methods().stream().mapToInt(method -> method.method().length()).max().orElse(0) + 2;
        for (MethodSize method : field.methods()) {
            String mark = method.isShard() ? (fancy ? "     ✶ " : "     + ") : "       ";
            say(mark + String.format("%-" + width + "s  %3d", method.method() + "()", method.size())
                + (method.isShard() ? "   frost shard" : ""));
        }
    }

    private static String sizeLine(int size, Properties state, Integer before) {
        int max = Math.max(1, intOf(state, "maxSize"));
        int filled = (int) Math.round((double) size * BAR_WIDTH / max);
        StringBuilder line = new StringBuilder();
        line.append(fancy ? "  ❄  " : "  *  ").append("FROST GOLEM   size ")
            .append(repeat(fancy ? "█" : "#", filled))
            .append(repeat(fancy ? "░" : ".", BAR_WIDTH - filled))
            .append(String.format("  %3d", size));
        if (before != null) {
            int change = size - before;
            line.append(change == 0 ? "      " : String.format("  %+4d", change));
        }
        line.append("   lives ").append(lives(intOf(state, "lives")));
        return line.toString();
    }

    private static void judgeCall(Properties state, int call, Integer before, int size) {
        if (call != size) {
            say("     Your call: " + call + ". The size is " + size + ".");
        } else if (before == null) {
            say("     Right call, but nobody saw the size before this move: look first, next time.");
        } else if (before == size) {
            say("     Right call, but the size did not change: no perfect call.");
        } else {
            state.setProperty("perfect", String.valueOf(intOf(state, "perfect") + 1));
            say((fancy ? "     ❄ " : "     ! ") + "PERFECT CALL!");
        }
    }

    private static void celebrate(Properties state) {
        int perfect = intOf(state, "perfect");
        say("");
        say("IN THE SIMULATION, THE GOLEM IS BACK TO ITS NORMAL SIZE.");
        say("Your moves are ready for the maintenance crew, who will take them on site, to the golem and the pumps.");
        say("You made it with " + lives(intOf(state, "lives")) + " and " + perfect + " perfect call"
            + (perfect == 1 ? "" : "s") + ".");
        say("Check it: './gradlew detekt' is green. Then look back with 'git log': which move counted most, and why?");
        showCracks(state);
    }

    private static void showCracks(Properties state) {
        List<String> cracks = state.stringPropertyNames().stream()
            .filter(key -> key.startsWith(CRACK))
            .sorted(Comparator.comparingInt(key -> Integer.parseInt(key.substring(CRACK.length()))))
            .map(key -> "     move " + key.substring(CRACK.length()) + ": " + state.getProperty(key))
            .toList();
        if (cracks.isEmpty()) {
            return;
        }
        say("The moves that cracked the Great Frost (undone, so not in 'git log'):");
        cracks.forEach(Golem::say);
    }

    private static void showLast(Properties state) {
        if (state.containsKey("lastSize")) {
            say(sizeLine(intOf(state, "lastSize"), state, null));
        } else {
            say("     lives " + lives(intOf(state, "lives")));
        }
    }

    private static String lives(int left) {
        String full = fancy ? "♥" : "<3 ";
        String lost = fancy ? "♡" : "-- ";
        return (repeat(full, left) + repeat(lost, LIVES - left)).trim();
    }

    private static void remember(Properties state, Field field) {
        state.setProperty("lastSize", String.valueOf(field.size()));
        state.setProperty("maxSize", String.valueOf(Math.max(intOf(state, "maxSize"), field.size())));
    }

    // ---------------------------------------------------------------- git, the referee

    private static boolean gitIsReady() throws Exception {
        if (!git("rev-parse", "--is-inside-work-tree").ok()) {
            say("The golem needs git to keep score. In this folder: git init, git add ., git commit -m start");
            return false;
        }
        if (!git("rev-parse", "--verify", "-q", "HEAD").ok()) {
            say("Commit the starting code first: git add . && git commit -m start");
            return false;
        }
        return true;
    }

    private static boolean moveInProgress() throws Exception {
        return !git("status", "--porcelain", "--", SRC).out().isBlank();
    }

    private static void revert() throws Exception {
        git("reset", "-q", "--", SRC);
        git("checkout", "-q", "HEAD", "--", SRC);
        git("clean", "-fdq", "--", SRC);
    }

    private static void commit(String message) throws Exception {
        git("add", "-A", "--", SRC);
        List<String> command = new ArrayList<>(List.of("git"));
        if (git("config", "user.email").out().isBlank()) {
            command.addAll(List.of("-c", "user.name=Frost Golem", "-c", "user.email=golem@xmas.town"));
        }
        command.addAll(List.of("commit", "-q", "--no-verify", "-m", message, "--", SRC));
        Run run = exec(command);
        if (!run.ok()) {
            say("git could not commit the move:");
            say(run.out());
        }
    }

    private static String gitRoot() throws Exception {
        return git("rev-parse", "--show-toplevel").out().trim();
    }

    private static Run git(String... args) throws Exception {
        List<String> command = new ArrayList<>(List.of("git"));
        command.addAll(List.of(args));
        return exec(command);
    }

    // ---------------------------------------------------------------- gradle

    private static Run gradle(String... args) throws Exception {
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        List<String> command = new ArrayList<>(List.of(windows ? Path.of("gradlew.bat").toAbsolutePath().toString() : "./gradlew", "--console=plain"));
        command.addAll(List.of(args));
        return exec(command);
    }

    private static void explainToolFailure(Run run) {
        say("Gradle could not run (a download or a tool problem, not your move). Nothing was undone,");
        say("no life was lost. Run './gradlew test' once to see what is wrong, then play again.");
        printErrors(run);
    }

    // The compiler's errors (e: ...), and each failing test with the line under it (its exception).
    private static void printErrors(Run run) {
        List<String> lines = run.lines();
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            if (line.startsWith("e: file:")) {
                errors.add("e: " + line.replaceFirst("^e: file:\\S*/", ""));
            } else if (line.endsWith(" FAILED") && line.contains(" > ")) {
                errors.add(line);
                if (i + 1 < lines.size()) {
                    errors.add("  " + lines.get(i + 1).strip());
                }
            }
        }
        errors.stream().distinct().limit(6).forEach(line -> say("     " + line));
    }

    // ---------------------------------------------------------------- plumbing

    private record Run(int exit, String out) {
        boolean ok() {
            return exit == 0;
        }

        boolean toolFailed() {
            return out.contains("Could not resolve") || out.contains("Could not GET")
                || out.contains("Could not download") || out.contains("Cannot run program");
        }

        List<String> lines() {
            return out.lines().filter(line -> !line.isBlank()).toList();
        }
    }

    private static Run exec(List<String> command) throws Exception {
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            process.getOutputStream().close();
            String out;
            try (InputStream in = process.getInputStream()) {
                out = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            return new Run(process.waitFor(), out);
        } catch (IOException e) {
            return new Run(127, "Cannot run program " + command.get(0) + ": " + e.getMessage());
        }
    }

    private static Properties loadState() throws Exception {
        Properties state = new Properties();
        if (Files.exists(STATE)) {
            try (InputStream in = Files.newInputStream(STATE)) {
                state.load(in);
            }
        }
        state.putIfAbsent("lives", String.valueOf(LIVES));
        state.putIfAbsent("moves", "0");
        state.putIfAbsent("perfect", "0");
        state.putIfAbsent("maxSize", "0");
        if (!state.containsKey("start")) {
            state.setProperty("start", git("rev-parse", "HEAD").out().trim());
        }
        return state;
    }

    private static void saveState(Properties state) throws IOException {
        try (OutputStream out = Files.newOutputStream(STATE)) {
            state.store(out, "The Frost Golem: your game, on this machine only");
        }
    }

    private static int intOf(Properties state, String key) {
        return Integer.parseInt(state.getProperty(key, "0"));
    }

    private static Integer parseCall(String arg) {
        try {
            int call = Integer.parseInt(arg);
            return call >= 0 ? call : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // What the move does, in the player's words: one line, for the commit message and the .golem file.
    private static String describe(String[] words) {
        return String.join(" ", words).replaceAll("\\s+", " ").strip();
    }

    private static String attribute(String attributes, String name) {
        Matcher matcher = Pattern.compile("\\b" + name + "=\"([^\"]*)\"").matcher(attributes);
        return matcher.find() ? matcher.group(1) : "";
    }

    private static String repeat(String text, int times) {
        return text.repeat(Math.max(0, times));
    }

    private static void usage() {
        say("The Frost Golem");
        say("  java Golem.java look        look at the golem's size, between two moves");
        say("  java Golem.java play <n> [what you did]");
        say("                              play your move, with your call: the size it will leave");
        say("                              (what you did is optional: it goes in the move's commit)");
        say("  java Golem.java restart     new game: the starting code, three lives");
    }

    private static void say(String line) {
        System.out.println(line);
    }
}
