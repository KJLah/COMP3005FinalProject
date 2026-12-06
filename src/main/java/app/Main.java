package com.fitnessclub;

import app.AdminMenu;
import app.DataSeeder;
import app.HibernateUtil;
import app.MemberSchedulingMenu;
import app.SchedulingSeeder;
import app.TrainerMenu;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        HibernateUtil.getSessionFactory();
        HibernateUtil.applyAdvancedSqlFeatures();
        DataSeeder.seedAdminData();
        SchedulingSeeder.seedSchedulingData();

        Scanner scanner = new Scanner(System.in);

        // TEMPORARY role selection so each part can be tested.
        // Khadija's main menu (member login, registration, dashboard) replaces this.
        boolean running = true;
        while (running) {
            System.out.println("\n================ HEALTH & FITNESS CLUB ================");
            System.out.println("1. Member (scheduling)");
            System.out.println("2. Trainer");
            System.out.println("3. Admin");
            System.out.println("0. Exit");
            System.out.print("Select your role: ");

            String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            switch (choice) {
                case "1":
                    System.out.print("Enter your Member ID: ");
                    try {
                        int memberId = Integer.parseInt(scanner.nextLine().trim());
                        MemberSchedulingMenu.show(scanner, memberId);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ID.");
                    }
                    break;
                case "2":
                    TrainerMenu.show(scanner);
                    break;
                case "3":
                    AdminMenu.show(scanner);
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }

        scanner.close();
        HibernateUtil.shutdown();
    }
}
