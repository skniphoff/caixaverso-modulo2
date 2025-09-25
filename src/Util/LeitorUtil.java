package Util;

import java.util.Scanner;

public class LeitorUtil {
    public static int readInt(Scanner sc) {
        while (true) {
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                System.out.print("⚠️ Digite um inteiro: ");
                continue;
            }
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.print("⚠️ Digite um inteiro válido: ");
            }
        }
    }

    public static double readDouble(Scanner sc) {
        while (true) {
            String s = sc.nextLine().trim().replace(",", ".");
            if (s.isEmpty()) {
                System.out.print("⚠️ Digite um número válido: ");
                continue;
            }
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.print("⚠️ Digite um número válido: ");
            }
        }
    }
}
