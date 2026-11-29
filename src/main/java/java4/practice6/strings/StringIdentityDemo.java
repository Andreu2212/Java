package java4.practice6.strings;

public final class StringIdentityDemo {
    private StringIdentityDemo() {
    }

    public static void run() {
        System.out.println("\n-- Строки: идентичность и равенство --");
        String first = "JAVA-101";
        String second = "JAVA-101";
        String created = new String("JAVA-101");
        int number = Integer.parseInt("101");
        String runtime = "JAVA-" + number;
        String compileTime = "JAVA-" + "101";
        String interned = runtime.intern();

        System.out.println("литералы: == " + (first == second) + ", equals " + first.equals(second));
        System.out.println("new String: == " + (first == created) + ", equals " + first.equals(created));
        System.out.println("runtime-конкатенация: == " + (first == runtime) + ", equals " + first.equals(runtime));
        System.out.println("compile-time конкатенация: == " + (first == compileTime) + ", equals " + first.equals(compileTime));
        System.out.println("intern: == " + (first == interned) + ", equals " + first.equals(interned));
    }
}
