package com.fitnessclub;

import app.AdminMenu;
import app.DataSeeder;
import app.HibernateUtil;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        HibernateUtil.getSessionFactory();
        HibernateUtil.applyAdvancedSqlFeatures();
        DataSeeder.seedAdminData();

        Scanner scanner = new Scanner(System.in);
        AdminMenu.show(scanner);

        scanner.close();
        HibernateUtil.shutdown();
    }
}