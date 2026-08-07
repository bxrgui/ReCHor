module ReCHor {
    requires javafx.controls;
    requires javafx.web;
    requires java.desktop;
    requires java.net.http;

    exports ch.epfl.rechor;
    exports ch.epfl.rechor.gui;
    exports ch.epfl.rechor.timetable;
    exports ch.epfl.rechor.journey;
    exports ch.epfl.rechor.timetable.mapped;
}