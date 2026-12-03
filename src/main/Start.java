package main;

import logika.Hra;
import uiText.TextoveRozhrani;

public class Start {
    public static void main(String[] args) {
        new TextoveRozhrani(new Hra()).hraj();
    }
}
