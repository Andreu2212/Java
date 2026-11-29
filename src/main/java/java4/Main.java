package java4;

import java4.practice1.Practice1;
import java4.practice2.Practice2;
import java4.practice3.Practice3;
import java4.practice4.Practice4;
import java4.practice5.Practice5;
import java4.practice6.Practice6;
import java4.practice7.Practice7;
import java4.practice8.Practice8;
import java4.practice9.Practice9;
import java4.practice10.Practice10;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            Practice1.run();
            Practice2.run();
            Practice3.run();
            Practice4.run();
            Practice5.run();
            Practice6.run();
            Practice7.run();
            Practice8.run();
            Practice9.run();
            Practice10.run();
            return;
        }

        switch (args[0]) {
            case "1" -> Practice1.run();
            case "2" -> Practice2.run();
            case "3" -> Practice3.run();
            case "4" -> Practice4.run();
            case "5" -> Practice5.run();
            case "6" -> Practice6.run();
            case "7" -> Practice7.run();
            case "8" -> Practice8.run();
            case "9" -> Practice9.run();
            case "10" -> Practice10.run();
            default -> System.out.println("Неизвестная практика: " + args[0]);
        }
    }
}
