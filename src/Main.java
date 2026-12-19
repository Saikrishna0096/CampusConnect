//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.


import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== PLACEMENT ELIGIBILITY CHECKER =====");

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        System.out.print("Enter CGPA: ");
        double cgpa = sc.nextDouble();

        System.out.println("\n===== ELIGIBILITY RESULT =====");
        System.out.println("Student Name: " + name);
        System.out.println("CGPA: " + cgpa);

        if (cgpa >= 8.0) {
            System.out.println("Status: Eligible for placement!");
        } else {
            System.out.println("Status: Not eligible for this company.");
        }

        sc.close();
    }
}
