import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Checks for the classes you write from January (Quests 18 to 26), in src/mine.
 *
 * The fall checker ran your main and read what it printed. A class has no main, so these checks make your
 * objects and call your methods, the way an AP free response question's scorer reads them: new Monster(...),
 * then getHealth(), and so on. They find your class and its methods by name while the checker runs, so a
 * class you have not finished yet never stops the rest of the checker from compiling.
 *
 * A FAIL line shows the call that was made, what came back, and what should have.
 */
public class ClassCheck {

    /** One row did not hold. The message is for you. */
    public static class Fail extends Exception {
        public Fail(String m) { super(m); }
    }

    /** One row: the body throws Fail when something is wrong. */
    public interface Body { void run() throws Exception; }

    private static final int SECONDS = java.lang.management.ManagementFactory.getRuntimeMXBean()
            .getInputArguments().stream().anyMatch(a -> a.contains("jdwp")) ? 24 * 60 * 60 : 5;
    private static final Map<Object, String> LABELS = new IdentityHashMap<>();

    // ------------------------------------------------------------------ rows

    public static void row(Check c, String item, int points, Body body) {
        try {
            body.run();
            c.pass(item, points);
        } catch (Fail f) {
            c.fail(item, points, f.getMessage().replace("\n", "\n              "));
        } catch (Throwable t) {
            c.fail(item, points, "the check could not finish: " + t);
        }
    }

    public static void expect(Object got, Object want, String what) throws Fail {
        if (want == null ? got != null : !want.equals(got)) throw new Fail(what + " gave " + show(got) + ", expected " + show(want));
    }

    public static void must(boolean ok, String why) throws Fail { if (!ok) throw new Fail(why); }

    public static String show(Object o) {
        if (o == null) return "null";
        if (o instanceof String) return "\"" + o + "\"";
        if (o instanceof int[]) return braces(java.util.Arrays.toString((int[]) o));
        if (o instanceof double[]) return braces(java.util.Arrays.toString((double[]) o));
        if (o instanceof Object[]) {
            String s = "";
            for (Object x : (Object[]) o) s += (s.isEmpty() ? "" : ", ") + show(x);
            return "{" + s + "}";
        }
        return String.valueOf(o);
    }

    private static String braces(String s) { return "{" + s.substring(1, s.length() - 1) + "}"; }

    /** One argument that is an array, so Java does not spread it out as several. */
    public static Object[] arg(Object array) { return new Object[] { array }; }

    // ------------------------------------------------------------------ finding things

    /** The file in src, such as "mine/Monster". */
    public static Path file(String name) { return Path.of("src", name + ".java"); }

    public static boolean exists(String name) { return Files.exists(file(name)); }

    /** True when the file is there and no longer says NOT STARTED YET. */
    public static boolean started(String name) {
        try { return Files.exists(file(name)) && !Files.readString(file(name)).contains("NOT STARTED YET"); } catch (Exception e) { return false; }
    }

    public static String source(String name) {
        try { return Files.readString(file(name)); } catch (Exception e) { return ""; }
    }

    /** Your source with comments and the insides of String literals blanked out, so a word in a comment never counts as code. */
    public static String code(String name) {
        String s = source(name);
        s = s.replaceAll("(?s)/\\*.*?\\*/", " ");
        s = s.replaceAll("//[^\\n]*", "");
        s = s.replaceAll("\"([^\"\\\\\\n]|\\\\.)*\"", "\"\"");
        return s;
    }

    /** mine.Name, or null when it is not compiled. */
    public static Class<?> find(String name) {
        try { return Class.forName("mine." + name); } catch (Throwable e) { return null; }
    }

    public static Class<?> need(String name) throws Fail {
        Class<?> c = find(name);
        if (c == null) throw new Fail("there is no class " + name + " in src/mine. Its first line must be  package mine;");
        return c;
    }

    public static Constructor<?> ctor(Class<?> c, Class<?>... types) {
        try { return c.getConstructor(types); } catch (Throwable e) { return null; }
    }

    public static Method method(Class<?> c, String name, Class<?>... types) {
        try { return c.getMethod(name, types); } catch (Throwable e) { return null; }
    }

    public static boolean hasMethod(Class<?> c, String name) {
        if (c == null) return false;
        for (Method m : c.getDeclaredMethods()) if (m.getName().equals(name)) return true;
        return false;
    }

    public static String sig(String name, Class<?>... types) {
        String s = name + "(";
        for (int i = 0; i < types.length; i++) s += (i > 0 ? ", " : "") + types[i].getSimpleName();
        return s + ")";
    }

    /** Fields the class declares, not counting static ones unless asked. */
    public static List<Field> fields(Class<?> c, boolean statics) {
        List<Field> out = new ArrayList<>();
        for (Field f : c.getDeclaredFields()) if (statics == Modifier.isStatic(f.getModifiers()) && !f.isSynthetic()) out.add(f);
        return out;
    }

    /** The value of a field, private or not. The checker may look inside your object. Your other classes may not. */
    public static Object peek(Object o, Field f) {
        try { f.setAccessible(true); return f.get(o); } catch (Throwable e) { return null; }
    }

    // ------------------------------------------------------------------ making objects and calling methods

    private static Class<?>[] types(Object[] args) {
        Class<?>[] t = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            Object a = args[i];
            t[i] = a instanceof Integer ? int.class : a instanceof Boolean ? boolean.class : a instanceof Double ? double.class : a.getClass();
        }
        return t;
    }

    private static String argList(Object[] args) {
        String s = "";
        for (int i = 0; i < args.length; i++) s += (i > 0 ? ", " : "") + (LABELS.containsKey(args[i]) ? LABELS.get(args[i]) : show(args[i]));
        return s;
    }

    /** What to call an object in a message: the expression that made it. */
    public static String label(Object o) { return LABELS.getOrDefault(o, "the object"); }

    public static void name(Object o, String label) { LABELS.put(o, label); }

    /** new Name(args), or a Fail that says why not. */
    public static Object make(Class<?> c, Object... args) throws Fail {
        String expr = "new " + c.getSimpleName() + "(" + argList(args) + ")";
        Constructor<?> k = ctor(c, types(args));
        if (k == null) throw new Fail(c.getSimpleName() + " has no public constructor " + sig(c.getSimpleName(), types(args)));
        Object o = timed(expr, () -> k.newInstance(args));
        LABELS.put(o, expr);
        return o;
    }

    /** target.name(args) for an object, or Name.name(args) for a static method (target null, class given). */
    public static Object call(Object target, Class<?> c, String name, Object... args) throws Fail {
        Class<?> on = target != null ? target.getClass() : c;
        Method m = method(on, name, types(args));
        String who = target != null ? label(target) : on.getSimpleName();
        if (m == null) throw new Fail(on.getSimpleName() + " has no public method " + sig(name, types(args)));
        if (target == null && !Modifier.isStatic(m.getModifiers())) throw new Fail(on.getSimpleName() + "." + name + " must be static, so it can be called on the class name");
        if (target != null && Modifier.isStatic(m.getModifiers())) throw new Fail(on.getSimpleName() + "." + name + " is static, so it cannot read one object's values. Take out the word static.");
        return timed(who + "." + name + "(" + argList(args) + ")", () -> m.invoke(target, args));
    }

    public static Object call(Object target, String name, Object... args) throws Fail { return call(target, null, name, args); }

    public static int num(Object target, String name, Object... args) throws Fail { return (Integer) cast(call(target, name, args), Integer.class, target, name); }
    public static boolean bool(Object target, String name, Object... args) throws Fail { return (Boolean) cast(call(target, name, args), Boolean.class, target, name); }
    public static String str(Object target, String name, Object... args) throws Fail { return (String) cast(call(target, name, args), String.class, target, name); }

    /** Name.name(args) for a static method. */
    public static int numS(Class<?> c, String name, Object... args) throws Fail { return (Integer) cast(call(null, c, name, args), Integer.class, null, name); }
    public static String strS(Class<?> c, String name, Object... args) throws Fail { return (String) cast(call(null, c, name, args), String.class, null, name); }
    public static Object objS(Class<?> c, String name, Object... args) throws Fail { return call(null, c, name, args); }

    private static Object cast(Object v, Class<?> want, Object target, String name) throws Fail {
        if (v != null && !want.isInstance(v)) throw new Fail(name + " returns the wrong type: " + v.getClass().getSimpleName());
        if (v == null && want != String.class) throw new Fail(name + " returned nothing");
        return v;
    }

    interface Action { Object run() throws Exception; }

    /** Runs your code on its own thread, so a loop that never ends cannot stop the checker. */
    private static Object timed(String what, Action a) throws Fail {
        final Object[] out = new Object[1];
        final Throwable[] thrown = new Throwable[1];
        Thread t = new Thread(() -> {
            try { out[0] = a.run(); }
            catch (InvocationTargetException e) { thrown[0] = e.getCause(); }
            catch (Throwable e) { thrown[0] = e; }
        });
        t.setDaemon(true);
        t.start();
        try { t.join(SECONDS * 1000L); } catch (InterruptedException e) { throw new Fail(what + " was interrupted"); }
        if (t.isAlive()) throw new Fail(what + " was still running after " + SECONDS + " seconds. A loop never ends.");
        if (thrown[0] != null) throw new Fail(what + " crashed: " + where(thrown[0]));
        return out[0];
    }

    /** The exception and the line of your file it came from. */
    public static String where(Throwable e) {
        for (StackTraceElement s : e.getStackTrace())
            if (s.getClassName().startsWith("mine.") || s.getClassName().equals("DungeonInOneMain"))
                return e.getClass().getSimpleName() + " at " + s.getFileName() + " line " + s.getLineNumber();
        return e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
    }

    // ------------------------------------------------------------------ reading source, for the rows about how the class is written

    /** The text of a constructor or method body, found by its header in your code. "" when there is none. */
    public static String body(String code, String headerRegex) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(headerRegex).matcher(code);
        if (!m.find()) return "";
        int open = code.indexOf('{', m.end() - 1);
        if (open < 0) return "";
        int depth = 0;
        for (int i = open; i < code.length(); i++) {
            if (code.charAt(i) == '{') depth++;
            if (code.charAt(i) == '}') { depth--; if (depth == 0) return code.substring(open + 1, i); }
        }
        return "";
    }

    /** Non-blank lines in a piece of code. */
    public static int lines(String text) {
        int n = 0;
        for (String l : text.split("\n")) if (!l.isBlank()) n++;
        return n;
    }
}
