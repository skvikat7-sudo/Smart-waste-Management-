package waste.controller;

import java.util.Scanner;
import javax.swing.SwingUtilities;
import waste.exception.InvalidWasteException;
import waste.ui.WasteDashboard;

public class WasteApp {
    public static void main(String[] args) {
        if (args.length == 0) {
            SwingUtilities.invokeLater(WasteDashboard::showWindow);
            return;
        }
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
