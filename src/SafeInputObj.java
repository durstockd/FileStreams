import java.util.Scanner;

public class SafeInputObj {
    private Scanner pipe;

    public SafeInputObj() { this.pipe = new Scanner(System.in); }
    public SafeInputObj(Scanner scanner) { this.pipe = scanner; }

    public String getNonZeroLenString(String prompt) {
        String ret;
        do {
            System.out.print(prompt + ": ");
            ret = pipe.nextLine().trim();
        } while (ret.isEmpty());
        return ret;
    }

    public int getRangedInt(String prompt, int low, int high) {
        int ret;
        while (true) {
            System.out.print(prompt + " [" + low + "-" + high + "]: ");
            String s = pipe.nextLine().trim();
            try {
                ret = Integer.parseInt(s);
                if (ret < low || ret > high) continue;
                return ret;
            } catch (Exception e) { }
        }
    }

    public String getRegExString(String prompt, String regEx) {
        String ret;
        while (true) {
            System.out.print(prompt + ": ");
            ret = pipe.nextLine().trim();
            if (ret.matches(regEx)) return ret;
        }
    }

    public boolean getYNConfirm(String prompt) {
        String s;
        while (true) {
            System.out.print(prompt + " [Y/N]: ");
            s = pipe.nextLine().trim().toUpperCase();
            if (s.equals("Y")) return true;
            if (s.equals("N")) return false;
        }
    }
}