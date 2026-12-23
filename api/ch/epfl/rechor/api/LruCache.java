package ch.epfl.rechor.api;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Table de taille bornée qui oublie l'entrée la moins récemment utilisée, pour que la mémoire
 * du serveur ne croisse pas avec le nombre de requêtes. N'est pas sûre en contexte concurrent :
 * à envelopper dans {@link java.util.Collections#synchronizedMap}.
 */
final class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int maxEntries;

    LruCache(int maxEntries) {
        super(16, 0.75f, true);
        this.maxEntries = maxEntries;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maxEntries;
    }
}
