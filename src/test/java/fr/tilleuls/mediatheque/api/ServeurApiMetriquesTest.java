package fr.tilleuls.mediatheque.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServeurApiMetriquesTest {

    @Test
    void les_identifiants_de_documents_ne_creent_pas_de_routes_distinctes() {
        assertEquals("/api/documents/{code}",
                ServeurApi.routeMetrique("GET", "/api/documents/L-00001"));
        assertEquals("/api/documents/{code}",
                ServeurApi.routeMetrique("GET", "/api/documents/L-99999"));
    }

    @Test
    void les_identifiants_adherents_ne_creent_pas_de_routes_distinctes() {
        assertEquals("/api/adherents/{numero}/reservations",
                ServeurApi.routeMetrique("GET", "/api/adherents/A-0001/reservations"));
        assertEquals("/api/adherents/{numero}/reservations",
                ServeurApi.routeMetrique("GET", "/api/adherents/A-9999/reservations"));
    }

    @Test
    void les_routes_inconnues_et_methodes_non_gerees_ont_des_labels_bornes() {
        assertEquals("other", ServeurApi.routeMetrique("GET", "/unknown/path/1"));
        assertEquals("other", ServeurApi.routeMetrique("GET", "/unknown/path/2"));
        assertEquals("OTHER", ServeurApi.methodeMetrique("CUSTOM"));
    }
}
