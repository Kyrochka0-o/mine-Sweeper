package com.company;

public class Main {
    public static void main(String[] args) {
        Controller controller = new Controller();
        View view = new View();
        view.setController(controller);
        controller.setView(view);
        controller.start();
    }
}
