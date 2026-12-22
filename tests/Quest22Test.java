/** Quest 22: Hero Meets Monster, and its challenge. Written by hand (teacher/spring/tests). */
public class Quest22Test extends ClassCheck {

    public static void run(Check c) {
        c.begin("Quest 22: Hero Meets Monster");
        Class<?> k = find("Combat"), m = find("Monster"), h = find("Hero");
        if (!started("mine/Combat") || !(hasMethod(k, "attack") || hasMethod(k, "strongerOf"))) { c.skip("all checks", 7, "not started"); } else {
            row(c, "attack(rook, ogre): the Ogre goes from 10 to 6, it returns 4, and rook is unchanged", 1, () -> {
                Object r = make(need("Hero"), "Rook", 10, 4), o = make(need("Monster"), "Ogre", 10, 3, 1, 1);
                name(r, "rook"); name(o, "ogre");
                expect(numS(need("Combat"), "attack", r, o), 4, "Combat.attack(rook, ogre)");
                expect(num(o, "getHealth"), 6, "then ogre.getHealth()");
                expect(num(r, "getHealth"), 10, "and rook.getHealth()");
            });
            row(c, "attack on a monster with 3 health left: it ends at 0 and attack returns 3", 1, () -> {
                Object r = make(need("Hero"), "Rook", 10, 4), g = make(need("Monster"), "Grub", 3, 2, 3, 5);
                name(r, "rook"); name(g, "grub");
                expect(numS(need("Combat"), "attack", r, g), 3, "Combat.attack(rook, grub) with grub at 3 health");
                expect(num(g, "getHealth"), 0, "then grub.getHealth()");
            });
            row(c, "attack on a monster at 0 returns 0", 1, () -> {
                Object r = make(need("Hero"), "Rook", 10, 4), g = make(need("Monster"), "Grub", 3, 2, 3, 5);
                name(r, "rook"); name(g, "grub");
                call(g, "takeDamage", 3);
                expect(numS(need("Combat"), "attack", r, g), 0, "Combat.attack(rook, grub) with grub at 0");
            });
            row(c, "strongerOf returns the very monster with more health, in either order", 1, () -> {
                Object a = make(need("Monster"), "Ogre", 9, 3, 1, 1), b = make(need("Monster"), "Grub", 4, 2, 3, 5);
                name(a, "ogre"); name(b, "grub");
                must(objS(need("Combat"), "strongerOf", a, b) == a, "Combat.strongerOf(ogre, grub) did not return ogre itself");
                must(objS(need("Combat"), "strongerOf", b, a) == a, "Combat.strongerOf(grub, ogre) did not return ogre itself");
            });
            row(c, "strongerOf on a tie returns the first one", 1, () -> {
                Object a = make(need("Monster"), "Bat", 5, 3, 1, 1), b = make(need("Monster"), "Imp", 5, 1, 3, 5);
                name(a, "bat"); name(b, "imp");
                must(objS(need("Combat"), "strongerOf", a, b) == a, "Combat.strongerOf(bat, imp), both at 5 health, did not return bat");
                must(objS(need("Combat"), "strongerOf", b, a) == b, "Combat.strongerOf(imp, bat), both at 5 health, did not return imp");
            });
            row(c, "Yours: special(hero, monster) returns what the monster lost, never more than twice the attack", 1, () -> {
                for (int atk = 1; atk <= 5; atk++) for (int hp : new int[] { 1, 3, 6, 12, 20 }) for (int hurt : new int[] { 0, 1, 2 }) {
                    Object r = make(need("Hero"), "Rook", 10, atk), o = make(need("Monster"), "Ogre", hp, 3, 1, 1);
                    call(o, "takeDamage", hurt * hp / 3);
                    int before = num(o, "getHealth");
                    name(r, "a hero with attack " + atk); name(o, "a monster at " + before + " of " + hp);
                    int got = numS(need("Combat"), "special", r, o);
                    int lost = before - num(o, "getHealth");
                    must(got == lost, "Combat.special(" + label(r) + ", " + label(o) + ") returned " + got + " but the monster lost " + lost);
                    must(lost <= atk * 2 && lost >= 0, "Combat.special(" + label(r) + ", " + label(o) + ") took " + lost + ", more than twice the attack");
                }
            });
            row(c, "Yours: special does different damage in two different situations", 1, () -> {
                java.util.Set<Integer> seen = new java.util.HashSet<>();
                for (int atk = 1; atk <= 5; atk++) for (int hp : new int[] { 2, 6, 12, 20 }) for (int hurt : new int[] { 0, 1, 2 }) {
                    Object r = make(need("Hero"), "Rook", 10, atk), o = make(need("Monster"), "Ogre", hp, 3, 1, 1);
                    call(o, "takeDamage", hurt * hp / 3);
                    seen.add(numS(need("Combat"), "special", r, o));
                }
                must(seen.size() >= 2, "Combat.special always did " + seen + ". Your rule must depend on the hero, the monster, or both.");
            });
        }
        c.begin("Quest 22 challenge: The Weakest of Three");
        if (!hasMethod(k, "weakestOf")) { c.skip("all checks", 0, "not started"); } else {
            row(c, "the weakest is returned, wherever it is", 0, () -> {
                Object a = make(need("Monster"), "Ogre", 9, 3, 1, 1), b = make(need("Monster"), "Grub", 4, 2, 3, 5), d = make(need("Monster"), "Bat", 6, 3, 2, 2);
                name(a, "ogre"); name(b, "grub"); name(d, "bat");
                must(objS(need("Combat"), "weakestOf", a, b, d) == b, "Combat.weakestOf(ogre, grub, bat) did not return grub");
                must(objS(need("Combat"), "weakestOf", b, a, d) == b, "Combat.weakestOf(grub, ogre, bat) did not return grub");
                must(objS(need("Combat"), "weakestOf", a, d, b) == b, "Combat.weakestOf(ogre, bat, grub) did not return grub");
            });
            row(c, "a tie goes to the earliest", 0, () -> {
                Object a = make(need("Monster"), "Ogre", 4, 3, 1, 1), b = make(need("Monster"), "Grub", 4, 2, 3, 5), d = make(need("Monster"), "Bat", 6, 3, 2, 2);
                name(a, "ogre"); name(b, "grub"); name(d, "bat");
                must(objS(need("Combat"), "weakestOf", d, a, b) == a, "Combat.weakestOf(bat, ogre, grub), ogre and grub tied at 4, did not return ogre");
            });
        }
    }
}
