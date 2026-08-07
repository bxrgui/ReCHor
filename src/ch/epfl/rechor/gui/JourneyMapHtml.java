package ch.epfl.rechor.gui;

import ch.epfl.rechor.journey.Journey;
import ch.epfl.rechor.journey.JourneyGeoJsonConverter;

/**
 * Génère le document HTML (Leaflet + tuiles OpenStreetMap) affiché dans la
 * carte intégrée de {@link DetailUI}, à partir du tracé GeoJSON d'un voyage.
 *
 * @author Anas Bergui
 */
final class JourneyMapHtml {

    private JourneyMapHtml() {
    }

    /**
     * Construit le document HTML représentant le tracé du voyage donné sur une
     * carte Leaflet. Le tracé passe par les coordonnées de toutes les gares
     * intermédiaires (et non uniquement le départ et l'arrivée), telles que
     * fournies par {@link JourneyGeoJsonConverter}.
     *
     * @param journey le voyage à représenter, ou {@code null} si aucun voyage n'est sélectionné
     * @return le document HTML complet à charger dans un {@code WebView}
     */
    static String build(Journey journey) {
        String lineGeoJson = journey == null ? "null" : JourneyGeoJsonConverter.toGeoJson(journey);

        return """
                <!DOCTYPE html>
                <html>
                <head>
                <meta charset="utf-8"/>
                <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
                <style>
                    html, body, #map { height: 100%%; margin: 0; padding: 0; background: #e8ecef; }
                    #placeholder {
                        display: flex; align-items: center; justify-content: center;
                        height: 100%%; font-family: sans-serif; color: #5B6670;
                    }
                    /* Le moteur WebKit embarqué de WebView positionne les tuiles avec des
                       coordonnées left/top arrondies au pixel près (nécessaire ici car les
                       transformations CSS3 de Leaflet sont désactivées, voir any3d plus bas),
                       ce qui laisse un interstice d'environ 1px entre tuiles adjacentes. On
                       agrandit très légèrement chaque tuile pour que les bords se chevauchent
                       plutôt que de laisser un espace vide visible. */
                    .leaflet-tile {
                        width: 257px !important;
                        height: 257px !important;
                    }
                </style>
                </head>
                <body>
                <div id="map"></div>
                <div id="placeholder" style="display:none;">Aucun voyage à afficher</div>
                <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                <script>
                    var lineGeom = %s;
                    if (!lineGeom || !lineGeom.coordinates || lineGeom.coordinates.length === 0) {
                        document.getElementById('map').style.display = 'none';
                        document.getElementById('placeholder').style.display = 'flex';
                    } else {
                        var mapDiv = document.getElementById('map');

                        // Le WebKit embarqué de WebView JavaFX ne recalcule pas toujours
                        // fiablement une hauteur/largeur en pourcentage : on fixe explicitement des
                        // dimensions en pixels sur #map d'après la fenêtre du moteur avant
                        // d'initialiser Leaflet, plutôt que de laisser le layout CSS déduire
                        // une taille qui peut valoir 0 ou être incohérente à cet instant.
                        mapDiv.style.width = window.innerWidth + 'px';
                        mapDiv.style.height = window.innerHeight + 'px';

                        // Le moteur WebKit de WebView ne supporte pas fiablement les
                        // transformations CSS3 (translate3d) que Leaflet utilise par défaut
                        // pour positionner les tuiles lors du panoramique/zoom : c'est la
                        // cause connue de tuiles visiblement décalées avec des espaces vides
                        // entre les blocs. On force Leaflet à utiliser un positionnement
                        // top/left classique à la place.
                        L.Browser.any3d = false;

                        var map = L.map('map');
                        var tileLayer = L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
                            maxZoom: 19,
                            attribution: '&copy; contributeurs OpenStreetMap'
                        }).addTo(map);
                        // Les échecs de chargement de tuile ne lèvent pas d'exception JS : Leaflet
                        // les expose via cet évènement dédié. On les relaie via alert() pour qu'ils
                        // apparaissent dans la console Java (WebEngine.setOnAlert).
                        tileLayer.on('tileerror', function (e) {
                            alert('tileerror: ' + (e.tile && e.tile.src));
                        });
                        window.onerror = function (msg, src, line, col) {
                            alert('window.onerror: ' + msg + ' (' + src + ':' + line + ')');
                        };

                        var layer = L.geoJSON(lineGeom, { style: { color: '#EB0000', weight: 4 } }).addTo(map);
                        var bounds = layer.getBounds();
                        map.fitBounds(bounds, { padding: [24, 24] });

                        var coords = lineGeom.coordinates;
                        var start = coords[0], end = coords[coords.length - 1];
                        L.circleMarker([start[1], start[0]], { radius: 6, color: '#06233D', fillColor: '#06233D', fillOpacity: 1 }).addTo(map);
                        L.circleMarker([end[1], end[0]], { radius: 6, color: '#EB0000', fillColor: '#EB0000', fillOpacity: 1 }).addTo(map);

                        // Le conteneur #map n'a pas forcément sa taille définitive au moment
                        // où Leaflet calcule le nombre de tuiles à charger (le WebView JavaFX
                        // peut encore être en cours de mise en page). On force donc un
                        // recalcul de la taille (dimensions en pixels + invalidateSize) puis
                        // un nouveau cadrage, une première fois après un court délai, puis à
                        // chaque changement de taille réel du conteneur détecté via
                        // ResizeObserver.
                        function refreshMap() {
                            mapDiv.style.width = window.innerWidth + 'px';
                            mapDiv.style.height = window.innerHeight + 'px';
                            map.invalidateSize();
                            map.fitBounds(bounds, { padding: [24, 24] });
                        }
                        setTimeout(refreshMap, 250);

                        if (window.ResizeObserver) {
                            new ResizeObserver(refreshMap).observe(document.body);
                        }
                    }
                </script>
                </body>
                </html>
                """.formatted(lineGeoJson);
    }
}
