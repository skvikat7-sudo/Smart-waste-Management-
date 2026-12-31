package waste.controller;

import java.util.Scanner;
import waste.exception.InvalidWasteException;

public class WasteApp {
    public static void main(String[] args) {
        try {
            Scanner sc = new Scanner(System.in);
            int id = sc.nextInt();
            String category = sc.next();
            double weight = sc.nextDouble();
            System.out.println(WasteController.process(id, category, weight).format());
        } catch (InvalidWasteException e) {
            System.out.println("InvalidWasteException: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("InvalidWasteException: Enter a valid batch ID, category and weight.");
        }
    }
}
