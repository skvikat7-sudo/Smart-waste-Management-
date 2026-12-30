package waste.controller;

import java.awt.GraphicsEnvironment;
import java.util.Locale;
import java.util.Scanner;
import java.util.NoSuchElementException;
import javax.swing.SwingUtilities;
import waste.exception.InvalidWasteException;
import waste.ui.WasteDashboard;

public class WasteApp {
    public static void main(String[] args) {
        boolean console = args.length > 0 && "--console".equals(args[0]);
        if (console || GraphicsEnvironment.isHeadless()) {
            runConsole();
        } else {
            SwingUtilities.invokeLater(WasteDashboard::showWindow);
        }
    }

    public static void runConsole() {
        try (Scanner sc = new Scanner(System.in)) {
            sc.useLocale(Locale.ROOT);
            int id = sc.nextInt();
            String category = sc.next();
            double weight = sc.nextDouble();
            System.out.println(WasteController.process(id, category, weight).format());
        } catch (InvalidWasteException e) {
            System.out.println("InvalidWasteException: " + e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("InvalidWasteException: Enter a valid batch ID, category and weight.");
        }
    }
}
