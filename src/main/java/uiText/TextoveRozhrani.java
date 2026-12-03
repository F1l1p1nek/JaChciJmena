package uiText;

import java.util.Scanner;
import logika.IHra;

public class TextoveRozhrani {
    private final IHra hra;
    public TextoveRozhrani(IHra hra) { this.hra = hra; }
    public void hraj() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println(hra.vratUvitani());
            while (!hra.konecHry()) {
                System.out.print("\n> ");
                if (!scanner.hasNextLine()) break;
                String odpoved = hra.zpracujPrikaz(scanner.nextLine());
                System.out.println(odpoved);
            }
            System.out.println(hra.vratEpilog());
        }
    }
}
