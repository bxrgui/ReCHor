package ch.epfl.rechor.gui;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.ListView;

public record SummaryUI(Node rootNode, ObservableValue<Journey> selectedJourneyO) {

    public static SummaryUI create(ObservableValue<List<Journey>> journeysO, ObservableValue<LocalTime> desiredTimeO) {
        
        ListView<String> listView = new ListView<>();
        listView.getStylesheets().add("summary.css");
        
        // TODO Remplacer ListView<String> par ListView<Journey>
        // TODO implémenter les cellules personalité
    

        // convertion des voyage en string
        journeysO.addListener((obs, oldVal, newVal) -> {
            listView.getItems().setAll(
                newVal.stream()
                    .map(j -> "Départ: " + j.departureTime())
                    .toList()
            );

            // TODO  suprimer la converstion et utilisé les journey 
        });
        
        // selection de journey
        ObservableValue<Journey> selectedJourney = 
            Bindings.createObjectBinding(() -> {
                int index = listView.getSelectionModel().getSelectedIndex();
                 // TODO simplifier le binding quand on aura  ListView<Journey>
                return index >= 0 ? journeysO.getValue().get(index) : null;
            }, listView.getSelectionModel().selectedItemProperty());
        
        // TODO implémenter la logqiue de sélection automatique
     

        return new SummaryUI(listView, selectedJourney);
    }
    
}
