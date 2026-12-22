import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Quest 26: A Class of Your Own, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest26Test extends ClassCheck {
    static final List<String> GIVEN = List.of("Monster", "Hero", "Combat", "Hook26", "Chest");

    public static void run(Check c) {
        c.begin("Quest 26: A Class of Your Own");
        Class<?> yours = yourClass();
        if (!started("mine/Hook26")) { c.skip("all checks", 6, "not started"); } else {
            row(c, "your class has at least two private instance variables, and no public ones", 1, () -> {
                must(yours != null, "there is no class of your own in src/mine. Its file is src/mine/YourName.java, its first line package mine;");
                List<Field> fs = fields(yours, false);
                must(fs.size() >= 2, yours.getSimpleName() + " has " + fs.size() + " instance variable" + (fs.size() == 1 ? "" : "s") + ". It needs at least two.");
                for (Field f : fs) must(Modifier.isPrivate(f.getModifiers()), "the instance variable " + f.getName() + " is not private");
            });
            row(c, "it has a constructor with a parameter, and Hook26 makes one with new", 1, () -> {
                must(yours != null, "there is no class of your own in src/mine");
                boolean ok = false;
                for (Constructor<?> k : yours.getConstructors()) if (k.getParameterCount() >= 1) ok = true;
                must(ok, yours.getSimpleName() + " has no public constructor with a parameter");
                must(code("mine/Hook26").contains("new " + yours.getSimpleName() + "("), "Hook26 never makes a new " + yours.getSimpleName());
            });
            row(c, "a method that returns a value, and a void method that changes a field", 1, () -> {
                must(yours != null, "there is no class of your own in src/mine");
                boolean accessor = false;
                for (Method x : yours.getDeclaredMethods()) if (Modifier.isPublic(x.getModifiers()) && !Modifier.isStatic(x.getModifiers()) && x.getReturnType() != void.class) accessor = true;
                must(accessor, yours.getSimpleName() + " has no public method that returns a value");
                must(mutator(yours) != null, yours.getSimpleName() + " has no public void method that changes one of its fields when it is called");
            });
            row(c, "Hook26.onTurn gives at least two different lines over turns 1 to 20", 1, () -> {
                Set<String> lines = new HashSet<>();
                for (int t = 1; t <= 20; t++) { String s = strS(need("Hook26"), "onTurn", t, t % 2 == 0 ? 30 : 8); if (s != null && !s.isEmpty()) lines.add(s); }
                must(lines.size() >= 2, "Hook26.onTurn gave " + lines.size() + " different line" + (lines.size() == 1 ? "" : "s") + " over turns 1 to 20. Your object should change what it says.");
            });
            row(c, "Yours: my/design26.txt names your class, and every constructor and public method", 1, () -> {
                must(yours != null, "there is no class of your own in src/mine");
                String text = "";
                try { for (String l : Files.readAllLines(Path.of("my", "design26.txt"))) if (!l.trim().startsWith("//")) text += l + "\n"; } catch (Exception e) { throw new Fail("there is no my/design26.txt"); }
                must(word(text, yours.getSimpleName()), "my/design26.txt never names " + yours.getSimpleName());
                for (Method x : yours.getDeclaredMethods()) if (Modifier.isPublic(x.getModifiers())) must(word(text, x.getName()), "my/design26.txt never names the method " + x.getName());
            });
            row(c, "Yours: onTurn gives \"\" on some turn, and no line over 60 characters", 1, () -> {
                boolean empty = false;
                for (int t = 21; t <= 40; t++) {
                    String s = strS(need("Hook26"), "onTurn", t, 20);
                    if (s == null || s.isEmpty()) empty = true;
                    else must(s.length() <= 60 && !s.contains("\n"), "Hook26.onTurn(" + t + ", 20) is " + s.length() + " characters. At most 60, on one line.");
                }
                must(empty, "Hook26.onTurn gave a line on every turn from 21 to 40. Some turns should give \"\".");
            });
        }
        c.begin("Quest 26 challenge: Two Ways to Make One");
        if (yours == null || yours.getConstructors().length < 2) { c.skip("all checks", 0, "not started"); } else {
            row(c, "two constructors, one starting with this(...)", 0, () -> {
                String code = code("mine/" + yours.getSimpleName());
                java.util.regex.Matcher x = java.util.regex.Pattern.compile("public\\s+" + yours.getSimpleName() + "\\s*\\([^)]*\\)\\s*\\{\\s*this\\s*\\(").matcher(code);
                must(x.find(), "neither constructor starts with this(...)");
            });
        }
    }

    static boolean word(String text, String w) { return java.util.regex.Pattern.compile("\\b" + w + "\\b").matcher(text).find(); }

    /** The student's own class: a file in src/mine that is not one of the given names, made by Hook26 if more than one. */
    static Class<?> yourClass() {
        List<Class<?>> found = new ArrayList<>();
        try (var files = Files.list(Path.of("src", "mine"))) {
            for (Path p : files.toList()) {
                String n = p.getFileName().toString();
                if (!n.endsWith(".java")) continue;
                n = n.substring(0, n.length() - 5);
                if (GIVEN.contains(n)) continue;
                Class<?> k = find(n);
                if (k != null) found.add(k);
            }
        } catch (Exception e) { return null; }
        String hook = code("mine/Hook26");
        for (Class<?> k : found) if (hook.contains("new " + k.getSimpleName() + "(")) return k;
        return found.isEmpty() ? null : found.get(0);
    }

    /** A public void method that changes some field of a new object, called with simple arguments. */
    static Method mutator(Class<?> k) throws Fail {
        for (Method x : k.getDeclaredMethods()) {
            if (!Modifier.isPublic(x.getModifiers()) || Modifier.isStatic(x.getModifiers()) || x.getReturnType() != void.class) continue;
            Object[] args = sample(x.getParameterTypes());
            if (args == null) continue;
            for (Constructor<?> ctor : k.getConstructors()) {
                Object[] cargs = sample(ctor.getParameterTypes());
                if (cargs == null) continue;
                try {
                    Object o = ctor.newInstance(cargs);
                    List<Object> before = new ArrayList<>();
                    for (Field f : fields(k, false)) before.add(peek(o, f));
                    x.invoke(o, args);
                    int i = 0;
                    for (Field f : fields(k, false)) { Object now = peek(o, f); if (now == null ? before.get(i) != null : !now.equals(before.get(i))) return x; i++; }
                } catch (Throwable e) { /* try the next */ }
            }
        }
        return null;
    }

    static Object[] sample(Class<?>[] types) {
        Object[] a = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            if (types[i] == int.class) a[i] = 5;
            else if (types[i] == double.class) a[i] = 2.5;
            else if (types[i] == boolean.class) a[i] = true;
            else if (types[i] == String.class) a[i] = "test";
            else return null;
        }
        return a;
    }
}
