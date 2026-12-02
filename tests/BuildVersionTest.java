import me.RafaelAulerDeMeloAraujo.Listeners.BuildVersion;

public final class BuildVersionTest {
    public static void main(String[] args) {
        expect("BUILD-207", 207);
        expect("build-208", 208);
        expect(" 209 ", 209);
        expect("BUILD-0", 0);
        reject(null);
        reject("");
        reject("BUILD-");
        reject("BUILD--1");
        reject("BUILD-207.1");
        reject("release-207");
        reject("BUILD-2147483648");
        System.out.println("11 BuildVersion regression cases passed.");
    }

    private static void expect(String input, int expected) {
        if (BuildVersion.parse(input) != expected) {
            throw new AssertionError("Unexpected build version: " + input);
        }
    }

    private static void reject(String input) {
        try {
            BuildVersion.parse(input);
            throw new AssertionError("Accepted invalid version: " + input);
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }
}
