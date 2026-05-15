package com.pfe.carbontracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pfe.carbontracker.model.*;
import com.pfe.carbontracker.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Données initiales :
 *
 *  AÉRONAUTIQUE
 *    ├── Militaire     → Rafale F3-R  |  F-16C Fighting Falcon
 *    ├── Commercial    → A320neo      |  A350-900
 *    └── Affaires      → Gulfstream G700  |  Cessna Citation XLS+
 *
 *  TRANSPORT
 *    ├── Poids Lourd   → Mercedes Actros 2600  |  Volvo FH Electric
 *    ├── Utilitaire    → Renault Kangoo E-Tech  |  Ford Transit Custom PHEV
 *    └── Ferroviaire   → TGV Duplex  |  Fret SNCF Class BB 27000
 *
 *  SANTÉ
 *    ├── Hôpital       → CHU 800 lits  |  Hôpital général 300 lits
 *    ├── Clinique      → Clinique SSR 80 lits  |  Clinique privée 150 lits
 *    └── EHPAD         → EHPAD 80 résidents  |  EHPAD médicalisé 120 résidents
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository   userRepo;
    private final SectorRepository sectorRepo;
    private final PasswordEncoder  encoder;
    private final ObjectMapper     mapper = new ObjectMapper();

    public DataInitializer(UserRepository ur, SectorRepository sr, PasswordEncoder enc) {
        this.userRepo = ur; this.sectorRepo = sr; this.encoder = enc;
    }

    @Override
    public void run(String... args) {
        try {
            seedAdmin();
        } catch (Exception e) {
            System.err.println("⚠️ seedAdmin skipped: " + e.getMessage());
        }
        try {
            if (sectorRepo.count() == 0) {
                sectorRepo.save(buildAeronautique());
                sectorRepo.save(buildTransport());
                sectorRepo.save(buildSante());
                System.out.println("✅ 3 secteurs créés : Aéronautique / Transport / Santé");
            } else {
                System.out.println("ℹ️ Secteurs déjà présents (" + sectorRepo.count() + ") — seed ignoré");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Seed secteurs échoué (non bloquant): " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // ADMIN
    // ──────────────────────────────────────────────────────────────────────
    private void seedAdmin() {
        if (userRepo.findByEmailContact("admin@carbontracker.com").isEmpty()) {
            User a = new User();
            a.setName("Administrateur"); a.setEmailContact("admin@carbontracker.com");
            a.setPassword(encoder.encode("Admin2024!")); a.setRole("ADMIN");
            a.setCompanyName("CarbonTracker"); userRepo.save(a);
            System.out.println("✅ ADMIN: admin@carbontracker.com / Admin2024!");
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // AÉRONAUTIQUE
    // ══════════════════════════════════════════════════════════════════════
    private Sector buildAeronautique() {
        Sector s = sector("Aéronautique",
            "Calcul d'empreinte carbone pour la flotte aéronautique (militaire, commercial, affaires). " +
            "Formules basées sur GHG Protocol Aviation Guidance, CORSIA (OACI), ADEME 2024. " +
            "⚠️ Valeurs approximatives — à titre pédagogique uniquement.",
            "✈️", "#E6F1FB", "appareil/an");

        // ── 3 Scopes communs au secteur aéronautique ──────────────────────
        s.getScopes().add(scope(s, 1, "Scope 1", "Combustion kérosène (émissions directes)",
            "Émissions CO₂ directes liées à la combustion du kérosène (Jet-A1 ou JP-8). " +
            "Le RFI (Radiative Forcing Index) multiplié par le facteur d'émission tient compte des effets " +
            "non-CO₂ à haute altitude (traînées de condensation, cirrus induits). Source: ADEME 2024 + CORSIA.",
            "nb_appareils * heures_vol * conso_horaire_kg * facteur_emission_kero * rfi_factor / 1000",
            "tCO₂e",
            "GHG Protocol Aviation Guidance 2022 + CORSIA OACI",
            vars(
                v("heures_vol",              "Heures de vol annuelles par appareil (h/an)"),
                v("conso_horaire_kg",        "Consommation kérosène en kg/h — varie selon type et mission"),
                v("facteur_emission_kero",   "Facteur d'émission kérosène kg CO₂/kg (Jet-A1 = 2.54, ADEME)"),
                v("rfi_factor",              "Forçage radiatif : 1.0 = CO₂ seul / 1.9-2.2 = avec effets altitude")
            )));

        s.getScopes().add(scope(s, 2, "Scope 2", "Énergie sol (infrastructures)",
            "Électricité des hangars, bases militaires, terminaux aéroportuaires, " +
            "FBO (Fixed-Base Operator) et systèmes de dégivrage. Facteur réseau France 2024 (RTE): 0.0567 tCO₂/MWh.",
            "nb_appareils * elec_sol_MWh * facteur_reseau",
            "tCO₂e",
            "ADEME — Facteur réseau électrique France 2024 (RTE)",
            vars(
                v("elec_sol_MWh",    "Électricité consommée au sol par an et par appareil (MWh)"),
                v("facteur_reseau",  "Facteur d'émission réseau électrique tCO₂/MWh (France 2024 = 0.0567)")
            )));

        s.getScopes().add(scope(s, 3, "Scope 3", "Chaîne de valeur (amont & aval)",
            "Well-to-Tank du kérosène (production + raffinage + transport ≈ +20% du Scope 1), " +
            "fret sous-traité (0.096 tCO₂ par tonne.km, ADEME), " +
            "et services liés (maintenance, catering, handling). Mettre prod_carburant=0 pour militaire si non applicable.",
            "nb_appareils * ((prod_carburant_kg * 0.0005) + (fret_tkm * 0.096 / 1000))",
            "tCO₂e",
            "ADEME ACV kérosène + IPCC AR6 — Transport aérien fret",
            vars(
                v("prod_carburant_kg", "Kérosène acheté/an par appareil en kg (= heures_vol × conso_horaire_kg)"),
                v("fret_tkm",          "Fret transporté en tonne.km/an (0 pour avions militaires)")
            )));

        // ── CATÉGORIE : Militaire ─────────────────────────────────────────
        // Type 1 : Rafale F3-R
        s.getEquipments().add(equipment(s,
            "Dassault Rafale F3-R",
            "Dassault Aviation",
            "Chasseur polyvalent — Armée de l'Air et de l'Espace française",
            "Militaire",
            "Chasse polyvalente",
            "Données partiellement issues de sources publiques Dassault / ministère des Armées. Les heures de vol opérationnelles réelles sont classifiées.",
            null, // changedParams null = c'est le premier de sa catégorie
            Map.of(
                "heures_vol",            200.0,
                "conso_horaire_kg",      3200.0,
                "facteur_emission_kero", 2.54,
                "rfi_factor",            1.9,
                "elec_sol_MWh",          45.0,
                "facteur_reseau",        0.0567,
                "prod_carburant_kg",     640000.0,
                "fret_tkm",              0.0
            ),
            specs(
                sp("Moteurs",           "2× SNECMA M88-2, 50 kN (75 kN postcombustion)","⚙️"),
                sp("Vitesse max",       "Mach 1.8 (≈ 1 912 km/h) — source Dassault","💨"),
                sp("Rayon d'action",    "1 852 km mission Hi-Hi-Hi sans ravitaillement","📍"),
                sp("Conso horaire ≈",   "3 200 kg/h kérosène JP-8 en mission tactique","⛽"),
                sp("Heures/an ≈",       "200 h/an (Armée de l'Air française, estimé)","🗓️"),
                sp("Fret",              "0 — avion de combat pur","📦"),
                sp("↺ Paramètre clé",  "conso_horaire_kg varie : mission air-sol vs interception","🔄"),
                sp("Source ≈",          "Dassault Aviation / Min. Armées / données publiques","ℹ️")
            )));

        // Type 2 : F-16C
        s.getEquipments().add(equipment(s,
            "Lockheed F-16C Fighting Falcon",
            "Lockheed Martin",
            "Chasseur léger monomoteur — Forces de l'OTAN",
            "Militaire",
            "Chasse légère",
            "Données issues des publications publiques de l'US Air Force. Consommation variable selon configuration d'emports.",
            List.of("conso_horaire_kg","elec_sol_MWh","prod_carburant_kg"), // params qui changent vs Rafale
            Map.of(
                "heures_vol",            200.0,
                "conso_horaire_kg",      2600.0,   // ↺ change vs Rafale
                "facteur_emission_kero", 2.54,
                "rfi_factor",            1.9,
                "elec_sol_MWh",          38.0,     // ↺ change
                "facteur_reseau",        0.0567,
                "prod_carburant_kg",     520000.0, // ↺ change
                "fret_tkm",              0.0
            ),
            specs(
                sp("Moteur",            "1× General Electric F110-GE-129, 131 kN","⚙️"),
                sp("Vitesse max",       "Mach 2.05 (≈ 2 173 km/h) — source USAF","💨"),
                sp("Rayon d'action",    "550 km mission combat Hi-Lo-Hi","📍"),
                sp("Conso horaire ≈",   "2 600 kg/h JP-8 (↺ -600 kg/h vs Rafale)","⛽"),
                sp("Heures/an ≈",       "200 h/an (forces OTAN, estimé)","🗓️"),
                sp("Fret",              "0 — avion de combat pur","📦"),
                sp("↺ Différence clé", "Monomoteur : conso 2 600 vs 3 200 kg/h pour le Rafale","🔄"),
                sp("Source ≈",          "USAF / données publiques congrès américain","ℹ️")
            )));

        // Type 3 : Mirage 2000D (plage conso : 2500–3000 kg/h)
        s.getEquipments().add(equipment(s,
            "Dassault Mirage 2000D",
            "Dassault Aviation",
            "Bombardier polyvalent — frappe dans la profondeur",
            "Militaire",
            "Bombardier basse altitude",
            "⚠️ Consommation kérosène spécifique à la mission. En vol basse altitude (frappe) : 2 700–3 000 kg/h. En croisière haute altitude (transit) : 2 500–2 700 kg/h. Plage recommandée : 2 500–3 000 kg/h.",
            List.of("conso_horaire_kg","elec_sol_MWh","prod_carburant_kg"),
            Map.of(
                "heures_vol",            220.0,
                "conso_horaire_kg",      2750.0,   // ↺ plage 2500–3000 selon mission
                "facteur_emission_kero", 2.54,
                "rfi_factor",            1.9,
                "elec_sol_MWh",          40.0,     // ↺
                "facteur_reseau",        0.0567,
                "prod_carburant_kg",     605000.0, // ↺ 220h × 2750 kg/h
                "fret_tkm",              0.0
            ),
            specs(
                sp("Moteur",            "1× SNECMA M53-P2, 64.3 kN (90 kN PC)","⚙️"),
                sp("Vitesse max",       "Mach 2.2 (≈ 2 336 km/h) — source Dassault","💨"),
                sp("Rayon d'action",    "1 550 km mission Hi-Lo-Hi avec emports","📍"),
                sp("Conso horaire ≈",   "2 500–3 000 kg/h JP-8 selon profil de mission","⛽"),
                sp("Valeur par défaut", "2 750 kg/h (moyenne de la plage 2 500–3 000)","🎯"),
                sp("Heures/an ≈",       "220 h/an (Armée de l'Air française, estimé)","🗓️"),
                sp("Fret",              "0 — bombardier de combat pur","📦"),
                sp("↺ Paramètre clé",  "conso_horaire_kg : basse altitude (frappe) → 3 000 | transit → 2 500","🔄"),
                sp("Source ≈",          "Dassault Aviation / Min. Armées / données publiques","ℹ️")
            )));

        // ── CATÉGORIE : Commercial ────────────────────────────────────────
        // Type 1 : A320neo
        s.getEquipments().add(equipment(s,
            "Airbus A320neo",
            "Airbus",
            "Court/moyen-courrier monocouloir — compagnies régulières et low-cost",
            "Commercial",
            "Court-moyen courrier",
            "Données certifiées ICAO CAEP. Facteur d'émission conforme CORSIA. Taux de remplissage IATA 2024 (86%).",
            null,
            Map.of(
                "heures_vol",            3500.0,
                "conso_horaire_kg",      2200.0,
                "facteur_emission_kero", 2.54,
                "rfi_factor",            2.0,
                "elec_sol_MWh",          180.0,
                "facteur_reseau",        0.0567,
                "prod_carburant_kg",     7700000.0,
                "fret_tkm",              8500.0
            ),
            specs(
                sp("Moteurs",           "2× CFM LEAP-1A ou Pratt & Whitney PW1100G","⚙️"),
                sp("Capacité",          "165–194 sièges selon configuration","🪑"),
                sp("Rayon d'action",    "6 300 km (version NEO, MTOW max)","📍"),
                sp("Conso horaire ≈",   "2 200 kg/h Jet-A1 — source ICAO CAEP","⛽"),
                sp("Heures/an ≈",       "3 500 h/an (low-cost court-courrier intensif)","🗓️"),
                sp("Fret ≈",            "8 500 tonne.km/an (soutes passagers)","📦"),
                sp("↺ Paramètre clé",  "heures_vol : varie de 2 500 (charter) à 4 200 (low-cost)","🔄"),
                sp("Source ≈",          "ICAO CAEP / ADEME 2024 / ATAG 2023","ℹ️")
            )));

        // Type 2 : A350-900
        s.getEquipments().add(equipment(s,
            "Airbus A350-900",
            "Airbus",
            "Long-courrier bimoteur — liaisons intercontinentales",
            "Commercial",
            "Long courrier",
            "Données certifiées ICAO CAEP. Altitude croisière FL380-430 → RFI=2.0 recommandé CORSIA.",
            List.of("conso_horaire_kg","heures_vol","elec_sol_MWh","fret_tkm","prod_carburant_kg"),
            Map.of(
                "heures_vol",            5200.0,   // ↺
                "conso_horaire_kg",      5800.0,   // ↺
                "facteur_emission_kero", 2.54,
                "rfi_factor",            2.0,
                "elec_sol_MWh",          420.0,    // ↺
                "facteur_reseau",        0.0567,
                "prod_carburant_kg",     30160000.0, // ↺
                "fret_tkm",              24000.0    // ↺
            ),
            specs(
                sp("Moteurs",           "2× Rolls-Royce Trent XWB-84 (374 kN total)","⚙️"),
                sp("Capacité",          "300–369 sièges (2-classe / 3-classe)","🪑"),
                sp("Rayon d'action",    "15 000 km sans escale","📍"),
                sp("Conso horaire ≈",   "5 800 kg/h Jet-A1 (↺ +2.6× vs A320neo)","⛽"),
                sp("Heures/an ≈",       "5 200 h/an (long-courrier intercontinental)","🗓️"),
                sp("Fret ≈",            "24 000 tonne.km/an (soutes + cargo)","📦"),
                sp("↺ Différence clé", "Long-courrier : 5× plus de conso + 2.6× plus d'heures vs A320neo","🔄"),
                sp("Source ≈",          "ICAO CAEP / ADEME 2024 / Airbus","ℹ️")
            )));

        // ── CATÉGORIE : Affaires ──────────────────────────────────────────
        // Type 1 : Gulfstream G700
        s.getEquipments().add(equipment(s,
            "Gulfstream G700",
            "Gulfstream Aerospace (Textron)",
            "Jet d'affaires ultra-long courrier — VIP et corporate premium",
            "Affaires",
            "Jet ultra-long courrier",
            "Données issues du Performance Guide Gulfstream et de la base NBAA NBAA-BACE 2023.",
            null,
            Map.of(
                "heures_vol",            600.0,
                "conso_horaire_kg",      1850.0,
                "facteur_emission_kero", 2.54,
                "rfi_factor",            2.2,
                "elec_sol_MWh",          22.0,
                "facteur_reseau",        0.0567,
                "prod_carburant_kg",     1110000.0,
                "fret_tkm",              4200.0
            ),
            specs(
                sp("Moteurs",           "2× Rolls-Royce Pearl 700 (34 kN chacun)","⚙️"),
                sp("Capacité",          "13–19 passagers VIP maximum","🪑"),
                sp("Rayon d'action",    "13 890 km — New York–Tokyo sans escale","📍"),
                sp("Conso horaire ≈",   "1 850 kg/h Jet-A1 — source NBAA 2023","⛽"),
                sp("Heures/an ≈",       "600 h/an (corporate premium estimé)","🗓️"),
                sp("Altitude croisière","FL450 → RFI majoré 2.2 vs 2.0","⬆️"),
                sp("↺ Paramètre clé",  "heures_vol : de 200 (usage occasionnel) à 800 h/an (charter)","🔄"),
                sp("Source ≈",          "Gulfstream Perf. Guide / NBAA / ADEME","ℹ️")
            )));

        // Type 2 : Citation XLS+
        s.getEquipments().add(equipment(s,
            "Cessna Citation XLS+",
            "Textron Aviation",
            "Jet d'affaires léger — PME et charter régional",
            "Affaires",
            "Jet léger",
            "Données Textron Aviation / Cessna Performance Guide. Conso plus basse grâce aux turboréacteurs PW545C.",
            List.of("conso_horaire_kg","heures_vol","elec_sol_MWh","prod_carburant_kg","fret_tkm"),
            Map.of(
                "heures_vol",            400.0,     // ↺
                "conso_horaire_kg",      680.0,     // ↺
                "facteur_emission_kero", 2.54,
                "rfi_factor",            2.0,
                "elec_sol_MWh",          10.0,      // ↺
                "facteur_reseau",        0.0567,
                "prod_carburant_kg",     272000.0,  // ↺
                "fret_tkm",              1800.0     // ↺
            ),
            specs(
                sp("Moteurs",           "2× Pratt & Whitney Canada PW545C (18.9 kN)","⚙️"),
                sp("Capacité",          "8–9 passagers maximum","🪑"),
                sp("Rayon d'action",    "3 722 km sans escale","📍"),
                sp("Conso horaire ≈",   "680 kg/h Jet-A1 (↺ -73% vs G700)","⛽"),
                sp("Heures/an ≈",       "400 h/an (PME / charter régional estimé)","🗓️"),
                sp("↺ Différence clé", "Jet léger : 2.7× moins de conso, 1.5× moins d'heures vs G700","🔄"),
                sp("Source ≈",          "Cessna Perf. Guide / NBAA / ADEME","ℹ️")
            )));

        return s;
    }

    // ══════════════════════════════════════════════════════════════════════
    // TRANSPORT
    // ══════════════════════════════════════════════════════════════════════
    private Sector buildTransport() {
        Sector s = sector("Transport",
            "Calcul d'empreinte carbone flottes transport terrestre et ferroviaire. " +
            "Normes EN 16258 (Europe), GHG Protocol Corporate Standard, ADEME 2024. " +
            "⚠️ Valeurs approximatives.",
            "🚚", "#E1F5EE", "véhicule/an");

        s.getScopes().add(scope(s, 1, "Scope 1", "Carburant consommé en roulage",
            "Émissions directes de la combustion de diesel, GNV ou essence lors des déplacements. " +
            "Facteur diesel ≈ 2.65 kg CO₂/litre (ADEME 2024). Mettre consommation=0 pour véhicules 100% électriques.",
            "nb_appareils * km_annuels * consommation_100km / 100 * facteur_carburant / 1000",
            "tCO₂e",
            "ADEME 2024 — Facteur diesel/GNV + EN 16258",
            vars(
                v("km_annuels",         "Kilomètres parcourus par an et par véhicule"),
                v("consommation_100km", "Consommation carburant en litres/100 km (0 si électrique)"),
                v("facteur_carburant",  "Facteur émission kg CO₂/litre : diesel=2.65, GNV=2.04, essence=2.31")
            )));

        s.getScopes().add(scope(s, 2, "Scope 2", "Électricité (véhicules électriques et ferroviaire)",
            "Consommation électrique des véhicules électriques, hybrides rechargeables ou du réseau ferroviaire. " +
            "Facteur réseau France 2024 (RTE): 0.0567 tCO₂/MWh.",
            "nb_appareils * elec_kwh * facteur_reseau / 1000",
            "tCO₂e",
            "ADEME 2024 — Facteur réseau France RTE + EN 16258",
            vars(
                v("elec_kwh",       "Énergie électrique consommée par an et par véhicule (kWh)"),
                v("facteur_reseau", "Facteur émission réseau tCO₂/MWh (France 2024 = 0.0567)")
            )));

        s.getScopes().add(scope(s, 3, "Scope 3", "Amont carburant + fret + maintenance",
            "Well-to-Tank du carburant (~17% scope 1 pour diesel), " +
            "émissions du fret transporté (0.062 kg CO₂/tonne.km poids lourd, ADEME), " +
            "et fabrication/maintenance du véhicule (amortissement sur durée de vie).",
            "nb_appareils * (km_annuels * consommation_100km / 100 * 0.45 + tonnes_fret * km_annuels * 0.000062)",
            "tCO₂e",
            "ADEME 2024 — ACV véhicule + GHG Protocol Scope 3 Cat.11",
            vars(
                v("km_annuels",         "Kilomètres annuels (même valeur que Scope 1)"),
                v("consommation_100km", "Consommation L/100km (même valeur que Scope 1)"),
                v("tonnes_fret",        "Charge utile en tonnes (0 si véhicule à vide)")
            )));

        // CATÉGORIE : Poids Lourd
        s.getEquipments().add(equipment(s,
            "Mercedes-Benz Actros 2600 LS 4×2",
            "Mercedes-Benz Trucks",
            "Semi-remorque longue distance Euro 6d",
            "Poids Lourd",
            "Diesel longue distance",
            "Données constructeur Mercedes + mesures IRU 2023. Consommation variable selon charge et profil route.",
            null,
            Map.of("km_annuels",120000.0,"consommation_100km",28.0,"facteur_carburant",2.65,"elec_kwh",0.0,"facteur_reseau",0.0567,"tonnes_fret",24.0),
            specs(
                sp("Moteur",            "OM 471, 6 cyl. 460 ch, Euro 6d — boîte PowerShift","⚙️"),
                sp("Charge utile max",  "24 t (PTAC 40 t avec semi-remorque)","⚖️"),
                sp("Conso typique ≈",   "28 L/100km chargé sur autoroute (IRU 2023)","⛽"),
                sp("Heures/an ≈",       "≈ 120 000 km/an longue distance EU","🗓️"),
                sp("↺ Paramètre clé",  "consommation_100km : 22 à vide, 32 en montagne","🔄"),
                sp("Source ≈",          "Mercedes-Benz Trucks / IRU 2023 / ADEME","ℹ️")
            )));

        s.getEquipments().add(equipment(s,
            "Volvo FH Electric 6×2",
            "Volvo Trucks",
            "Poids lourd électrique BEV longue distance",
            "Poids Lourd",
            "Électrique longue distance",
            "Données Volvo Trucks 2023. Autonomie réelle ≈ 300 km par charge. Scope 1 = 0.",
            List.of("consommation_100km","elec_kwh","facteur_carburant"),
            Map.of("km_annuels",80000.0,"consommation_100km",0.0,"facteur_carburant",2.65,"elec_kwh",204000.0,"facteur_reseau",0.0567,"tonnes_fret",22.0),
            specs(
                sp("Moteur",            "Électrique 490 kW — batteries 540 kWh","⚙️"),
                sp("Charge utile max",  "22 t (PTAC 40 t avec semi-remorque)","⚖️"),
                sp("Conso typique ≈",   "255 kWh/100km → 204 000 kWh/an à 80 000 km","⛽"),
                sp("Scope 1",           "0 — 100% électrique, pas de combustion directe","⚡"),
                sp("↺ Différence clé", "Scope1=0 / Scope2 prédomine — facteur réseau crucial","🔄"),
                sp("Source ≈",          "Volvo Trucks / ADEME 2024","ℹ️")
            )));

        // CATÉGORIE : Utilitaire
        s.getEquipments().add(equipment(s,
            "Renault Kangoo E-Tech Electric",
            "Renault",
            "Utilitaire électrique urbain et périurbain",
            "Utilitaire",
            "Électrique urbain",
            "Données homologation WLTP. Conso réelle variable selon usage et température.",
            null,
            Map.of("km_annuels",20000.0,"consommation_100km",0.0,"facteur_carburant",2.65,"elec_kwh",4200.0,"facteur_reseau",0.0567,"tonnes_fret",0.5),
            specs(
                sp("Moteur",            "Électrique 90 kW — batterie 45 kWh — 300 km WLTP","⚙️"),
                sp("Charge utile",      "800 kg / volume 3.9 m³","⚖️"),
                sp("Conso ≈",           "21 kWh/100km = 4 200 kWh à 20 000 km/an","⛽"),
                sp("Scope 1",           "0 — électrique pur","⚡"),
                sp("↺ Paramètre clé",  "facteur_reseau : si énergie 100% renouvelable → 0","🔄"),
                sp("Source ≈",          "Renault / ADEME 2024 / WLTP","ℹ️")
            )));

        s.getEquipments().add(equipment(s,
            "Ford Transit Custom PHEV",
            "Ford Motor Company",
            "Utilitaire hybride rechargeable moyen volume",
            "Utilitaire",
            "Hybride rechargeable",
            "Hybride rechargeable : mode électrique en ville, thermique sur autoroute. Conso réelle dépend du taux de recharge.",
            List.of("consommation_100km","elec_kwh"),
            Map.of("km_annuels",30000.0,"consommation_100km",4.5,"facteur_carburant",2.65,"elec_kwh",2400.0,"facteur_reseau",0.0567,"tonnes_fret",1.0),
            specs(
                sp("Groupe motopropulseur","1.0L EcoBoost + moteur 92 kW PHEV — 1 t charge","⚙️"),
                sp("Charge utile",      "1 000 kg (PTAC 2 800 kg)","⚖️"),
                sp("Mode électrique",   "≈ 55 km WLTP — 2 400 kWh/an si recharge régulière","⚡"),
                sp("Mode thermique",    "4.5 L/100km (autoroute chargé)","⛽"),
                sp("↺ Différence clé", "Part élec/thermique variable : réduire consommation_100km si plus recharge","🔄"),
                sp("Source ≈",          "Ford Motor / ADEME 2024 / WLTP","ℹ️")
            )));

        // CATÉGORIE : Ferroviaire
        s.getEquipments().add(equipment(s,
            "TGV Duplex (Alstom)",
            "Alstom",
            "Train grande vitesse bi-niveau — liaisons intercités",
            "Ferroviaire",
            "Train grande vitesse",
            "Données SNCF / RFF. Consommation en kWh par km selon charge. Scope 1 = 0 (traction électrique).",
            null,
            Map.of("km_annuels",400000.0,"consommation_100km",0.0,"facteur_carburant",2.65,"elec_kwh",1680000.0,"facteur_reseau",0.0567,"tonnes_fret",0.0),
            specs(
                sp("Traction",          "Électrique 25 kV AC — 8 800 kW (2 motrices)","⚙️"),
                sp("Capacité",          "508 passagers (bi-niveau)","🪑"),
                sp("Vitesse",           "320 km/h commerciale — 574.8 km/h record","💨"),
                sp("Conso ≈",           "420 kWh/100km = 1 680 MWh/an à 400 000 km","⛽"),
                sp("Empreinte/pax",     "≈ 2 g CO₂/km (électrique réseau France)","🌿"),
                sp("↺ Paramètre clé",  "facteur_reseau : si mix renouvelable → empreinte quasi nulle","🔄"),
                sp("Source ≈",          "SNCF / ADEME 2024 / RFF","ℹ️")
            )));

        s.getEquipments().add(equipment(s,
            "Locomotive BB 27000 Fret (Bombardier)",
            "Bombardier Transportation",
            "Locomotive électrique fret longue distance",
            "Ferroviaire",
            "Fret ferroviaire",
            "Données SNCF Fret. Consommation variable selon charge et profil. Mode régénératif en descente.",
            List.of("km_annuels","elec_kwh","tonnes_fret"),
            Map.of("km_annuels",120000.0,"consommation_100km",0.0,"facteur_carburant",2.65,"elec_kwh",240000.0,"facteur_reseau",0.0567,"tonnes_fret",1200.0),
            specs(
                sp("Traction",          "Électrique 25 kV AC — 5 600 kW","⚙️"),
                sp("Charge tractée max","4 000 t (trains de fret chargés)","⚖️"),
                sp("Conso ≈",           "200 kWh/100km = 240 MWh/an à 120 000 km","⛽"),
                sp("Empreinte fret ≈",  "≈ 0.005 g CO₂/tonne.km (électrique France)","🌿"),
                sp("↺ Différence clé", "Fret ferroviaire : 10× moins d'émissions que camion diesel","🔄"),
                sp("Source ≈",          "SNCF Fret / ADEME 2024 / Bombardier","ℹ️")
            )));

        return s;
    }

    // ══════════════════════════════════════════════════════════════════════
    // SANTÉ
    // ══════════════════════════════════════════════════════════════════════
    private Sector buildSante() {
        Sector s = sector("Santé",
            "Calcul d'empreinte carbone pour les établissements de santé (hôpitaux, cliniques, EHPAD). " +
            "Référentiels HAS et ADEME « Bilan carbone en établissements de santé » 2023. " +
            "⚠️ Valeurs approximatives.",
            "🏥", "#FAE8ED", "établissement/an");

        s.getScopes().add(scope(s, 1, "Scope 1", "Gaz naturel & fioul (chauffage et process)",
            "Combustion de gaz naturel (chaudières, autoclaves de stérilisation) et fioul lourd " +
            "(groupes électrogènes de secours). Gaz: 0.202 kg CO₂/kWh PCI. Fioul: 2.68 kg CO₂/litre (ADEME 2024).",
            "nb_appareils * (gaz_MWh * 0.202 + fioul_litres * 2.68 / 1000)",
            "tCO₂e",
            "ADEME 2024 — Gaz naturel (0.202 kgCO₂/kWh PCI) + Fioul lourd (2.68 kgCO₂/L)",
            vars(
                v("gaz_MWh",        "Consommation annuelle gaz naturel en MWh PCI"),
                v("fioul_litres",   "Consommation annuelle fioul en litres (groupes électrogènes)")
            )));

        s.getScopes().add(scope(s, 2, "Scope 2", "Électricité achetée (équipements médicaux)",
            "Consommation électrique totale : éclairage, équipements médicaux (IRM, scanner, radio), " +
            "blocs opératoires, HVAC, stérilisation électrique. Facteur réseau France 2024 (RTE): 0.0567 tCO₂/MWh.",
            "nb_appareils * elec_MWh * facteur_reseau",
            "tCO₂e",
            "ADEME 2024 — Facteur réseau France RTE + HAS Bilan Carbone Santé",
            vars(
                v("elec_MWh",       "Consommation électrique annuelle totale de l'établissement (MWh)"),
                v("facteur_reseau", "Facteur émission réseau tCO₂/MWh (France 2024 = 0.0567)")
            )));

        s.getScopes().add(scope(s, 3, "Scope 3", "Achats médicaux, déchets DASRI, déplacements",
            "Les achats de consommables médicaux et pharmaceutiques représentent ≈ 40% de l'empreinte totale. " +
            "Traitement des DASRI (Déchets d'Activités de Soins à Risques Infectieux) ≈ 1.2 kg CO₂/kg. " +
            "Déplacements domicile-travail du personnel ≈ 200 kg CO₂/ETP/an.",
            "nb_appareils * (achats_ke * 0.18 + dasri_tonnes * 1.2 + employes_etp * 0.2)",
            "tCO₂e",
            "ADEME 2024 — Bilan carbone établissements santé + HAS / FHF 2023",
            vars(
                v("achats_ke",      "Budget achats médicaux et pharmaceutiques annuel en k€"),
                v("dasri_tonnes",   "Masse de déchets DASRI produits par an en tonnes"),
                v("employes_etp",   "Nombre total d'employés en équivalent temps plein (ETP)")
            )));

        // CATÉGORIE : Hôpital
        s.getEquipments().add(equipment(s,
            "CHU — Centre Hospitalier Universitaire (800 lits)",
            "Modèle type CHU",
            "Centre hospitalo-universitaire avec plateau technique complet (IRM, scanner, bloc, urgences 24/7)",
            "Hôpital",
            "Centre hospitalo-universitaire",
            "Basé sur les benchmarks ADEME 2023 pour CHU français. Forte consommation liée aux équipements lourds (IRM 7T, accélérateurs de particules).",
            null,
            Map.of("gaz_MWh",25000.0,"fioul_litres",35000.0,"elec_MWh",28000.0,"facteur_reseau",0.0567,"achats_ke",18000.0,"dasri_tonnes",180.0,"employes_etp",3500.0),
            specs(
                sp("Capacité",          "800 lits MCO + SSR + psychiatrie","🛏️"),
                sp("Surface",           "≈ 120 000 m² bâti (campus hospitalier)","📐"),
                sp("Conso élec ≈",      "28 000 MWh/an — 233 kWh/m² (ADEME HAS 2023)","⚡"),
                sp("Conso gaz ≈",       "25 000 MWh/an chauffage + stérilisation","🔥"),
                sp("DASRI ≈",           "180 t/an (225 kg/lit/an — dont bloc opératoire)","🗑️"),
                sp("↺ Paramètre clé",  "elec_MWh varie selon équipements IRM / cyclotron / radiothérapie","🔄"),
                sp("Source ≈",          "ADEME / FHF / HAS Bilan Carbone Santé 2023","ℹ️")
            )));

        s.getEquipments().add(equipment(s,
            "Hôpital général (300 lits)",
            "Modèle type MCO",
            "Centre hospitalier général : médecine, chirurgie, maternité",
            "Hôpital",
            "Hôpital général MCO",
            "Benchmark national ADEME pour CH de taille moyenne (100–500 lits). Intensité énergétique inférieure au CHU faute d'équipements lourds.",
            List.of("gaz_MWh","fioul_litres","elec_MWh","achats_ke","dasri_tonnes","employes_etp"),
            Map.of("gaz_MWh",8500.0,"fioul_litres",12000.0,"elec_MWh",6500.0,"facteur_reseau",0.0567,"achats_ke",4500.0,"dasri_tonnes",45.0,"employes_etp",800.0),
            specs(
                sp("Capacité",          "300 lits MCO (médecine-chirurgie-obstétrique)","🛏️"),
                sp("Surface",           "≈ 30 000 m² bâti (hôpital + annexes)","📐"),
                sp("Conso élec ≈",      "6 500 MWh/an — 217 kWh/m² (ADEME HAS 2023)","⚡"),
                sp("Conso gaz ≈",       "8 500 MWh/an chauffage + stérilisation","🔥"),
                sp("DASRI ≈",           "45 t/an (150 kg/lit/an)","🗑️"),
                sp("↺ Différence clé", "3× moins d'énergie et de déchets vs CHU 800 lits","🔄"),
                sp("Source ≈",          "ADEME / FHF / HAS Bilan Carbone Santé 2023","ℹ️")
            )));

        // CATÉGORIE : Clinique
        s.getEquipments().add(equipment(s,
            "Clinique privée SSR (80 lits)",
            "Modèle type FHP",
            "Établissement privé de soins de suite et rééducation",
            "Clinique",
            "SSR — Soins de Suite et Rééducation",
            "Basé sur les données FHP (Fédération de l'Hospitalisation Privée) 2023. Intensité énergétique plus élevée/m² car chauffage continu résidents.",
            null,
            Map.of("gaz_MWh",2200.0,"fioul_litres",3000.0,"elec_MWh",1800.0,"facteur_reseau",0.0567,"achats_ke",950.0,"dasri_tonnes",10.0,"employes_etp",180.0),
            specs(
                sp("Capacité",          "80 lits SSR (rééducation neurologique, cardiaque, orthopédique)","🛏️"),
                sp("Surface",           "≈ 7 000 m² bâti","📐"),
                sp("Conso élec ≈",      "1 800 MWh/an — 257 kWh/m²","⚡"),
                sp("Conso gaz ≈",       "2 200 MWh/an (chauffage + eau chaude sanitaire)","🔥"),
                sp("DASRI ≈",           "10 t/an (125 kg/lit/an)","🗑️"),
                sp("↺ Paramètre clé",  "achats_ke change selon spécialité (neurologie > orthopédie)","🔄"),
                sp("Source ≈",          "FHP / ADEME 2023","ℹ️")
            )));

        s.getEquipments().add(equipment(s,
            "Clinique privée MCO (150 lits)",
            "Modèle type FHP",
            "Clinique privée chirurgicale avec bloc opératoire et soins intensifs",
            "Clinique",
            "Chirurgicale MCO",
            "Clinique privée à orientation chirurgicale. Consommation électrique plus élevée due aux blocs opératoires et équipements d'imagerie.",
            List.of("gaz_MWh","elec_MWh","achats_ke","dasri_tonnes","employes_etp"),
            Map.of("gaz_MWh",3800.0,"fioul_litres",5000.0,"elec_MWh",4200.0,"facteur_reseau",0.0567,"achats_ke",3200.0,"dasri_tonnes",28.0,"employes_etp",380.0),
            specs(
                sp("Capacité",          "150 lits MCO privé (chirurgie + SI + maternité)","🛏️"),
                sp("Surface",           "≈ 14 000 m² bâti","📐"),
                sp("Conso élec ≈",      "4 200 MWh/an — 300 kWh/m² (blocs + imagerie)","⚡"),
                sp("Conso gaz ≈",       "3 800 MWh/an (chauffage + stérilisation blocs)","🔥"),
                sp("DASRI ≈",           "28 t/an (187 kg/lit/an — chirurgie)","🗑️"),
                sp("↺ Différence clé", "Blocs opératoires : +133% conso élec vs SSR 80 lits","🔄"),
                sp("Source ≈",          "FHP / ADEME 2023","ℹ️")
            )));

        // CATÉGORIE : Bloc spécialisé
        s.getEquipments().add(equipment(s,
            "Bloc de cardiologie interventionnelle (20 lits)",
            "Modèle type FHF / ANAP",
            "Unité de soins intensifs de cardiologie avec salle de cathétérisme",
            "Bloc spécialisé",
            "Cardio — USC + cathétérisme",
            "⚠️ Consommation électrique élevée liée aux équipements de cathétérisme, défibrillateurs, moniteurs multiparamétriques 24/7 et climatisation haute précision du bloc. Source : ANAP Bilan Carbone® Santé 2023.",
            null,
            Map.of("gaz_MWh",900.0,"fioul_litres",800.0,"elec_MWh",2800.0,"facteur_reseau",0.0567,"achats_ke",2100.0,"dasri_tonnes",12.0,"employes_etp",95.0),
            specs(
                sp("Capacité",          "20 lits USC cardiologie + 2 salles cathétérisme","🛏️"),
                sp("Équipements lourds","IRM cardiaque 1.5T, scanner cardiaque, angio","🔬"),
                sp("Conso élec ≈",      "2 800 MWh/an — 24h/24, 7j/7 (monitoring continu)","⚡"),
                sp("Conso gaz ≈",       "900 MWh/an chauffage + stérilisation","🔥"),
                sp("DASRI ≈",           "12 t/an — déchets bloc cath + consommables","🗑️"),
                sp("Achats ≈",          "2 100 k€/an (stents, catheters, produits contraste)","💊"),
                sp("↺ Paramètre clé",  "elec_MWh : varie de 2 000 (sans cath) à 3 500 MWh (cath + IRM cardiaque)","🔄"),
                sp("Source ≈",          "ANAP / FHF / ADEME Bilan Carbone Santé 2023","ℹ️")
            )));

        s.getEquipments().add(equipment(s,
            "Service de dermatologie (15 lits + consultations)",
            "Modèle type FHF / ANAP",
            "Unité de dermatologie avec plateau technique laser et photothérapie",
            "Bloc spécialisé",
            "Dermato — HDJ + plateau laser",
            "⚠️ Consommation électrique liée aux équipements laser médicaux (CO₂, Nd:YAG, PDL), cabines de photothérapie UVA/UVB et dermatoscopes connectés. Moins énergivore que la cardiologie interventionnelle.",
            List.of("gaz_MWh","elec_MWh","achats_ke","dasri_tonnes","employes_etp"),
            Map.of("gaz_MWh",280.0,"fioul_litres",200.0,"elec_MWh",620.0,"facteur_reseau",0.0567,"achats_ke",380.0,"dasri_tonnes",2.8,"employes_etp",42.0),
            specs(
                sp("Capacité",          "15 lits HDJ + 8 salles de consultation","🛏️"),
                sp("Équipements laser", "CO₂ fractionnel, Nd:YAG, PDL, IPL + photothérapie UVA/UVB","🔬"),
                sp("Conso élec ≈",      "620 MWh/an — lasers + éclairage DIN + climatisation","⚡"),
                sp("Conso gaz ≈",       "280 MWh/an chauffage + eau chaude sanitaire","🔥"),
                sp("DASRI ≈",           "2.8 t/an — aiguilles, pansements, consommables","🗑️"),
                sp("Achats ≈",          "380 k€/an (produits biologiques, consommables laser)","💊"),
                sp("↺ Différence clé", "4,5× moins d'élec et 4× moins de DASRI vs bloc cardio","🔄"),
                sp("Source ≈",          "ANAP / FHF / ADEME Bilan Carbone Santé 2023","ℹ️")
            )));

        // CATÉGORIE : EHPAD
        s.getEquipments().add(equipment(s,
            "EHPAD public — 80 résidents",
            "Modèle type FEHAP",
            "Établissement d'hébergement personnes âgées dépendantes public",
            "EHPAD",
            "EHPAD public",
            "Données FEHAP / ADEME 2023. Consommation dominée par le chauffage (résidents âgés, T°>22°C) et l'eau chaude sanitaire.",
            null,
            Map.of("gaz_MWh",1200.0,"fioul_litres",1500.0,"elec_MWh",620.0,"facteur_reseau",0.0567,"achats_ke",280.0,"dasri_tonnes",3.2,"employes_etp",90.0),
            specs(
                sp("Capacité",          "80 résidents (EHPAD médicalisé — GMP moyen)","🛏️"),
                sp("Surface",           "≈ 4 000 m² bâti (chambres + espaces communs)","📐"),
                sp("Conso élec ≈",      "620 MWh/an — 155 kWh/m²","⚡"),
                sp("Conso gaz ≈",       "1 200 MWh/an chauffage (>22°C) + ECS","🔥"),
                sp("DASRI ≈",           "3.2 t/an (40 kg/résident/an)","🗑️"),
                sp("↺ Paramètre clé",  "gaz_MWh domine : le chauffage représente 60% de l'empreinte","🔄"),
                sp("Source ≈",          "FEHAP / ADEME 2023 / HAS","ℹ️")
            )));

        s.getEquipments().add(equipment(s,
            "EHPAD médicalisé USLD — 120 résidents",
            "Modèle type USLD",
            "Unité de soins longue durée avec soins techniques intensifs",
            "EHPAD",
            "USLD médicalisé",
            "USLD (Unité de Soins Longue Durée) : plus médicalisé qu'un EHPAD standard. Présence d'équipements médicaux (oxygénothérapie, lits médicalisés motorisés).",
            List.of("gaz_MWh","elec_MWh","achats_ke","dasri_tonnes","employes_etp"),
            Map.of("gaz_MWh",2100.0,"fioul_litres",2200.0,"elec_MWh",1450.0,"facteur_reseau",0.0567,"achats_ke",820.0,"dasri_tonnes",9.6,"employes_etp",190.0),
            specs(
                sp("Capacité",          "120 résidents USLD (soins techniques intensifs)","🛏️"),
                sp("Surface",           "≈ 7 500 m² bâti","📐"),
                sp("Conso élec ≈",      "1 450 MWh/an — 193 kWh/m² (équip. médical)","⚡"),
                sp("Conso gaz ≈",       "2 100 MWh/an (chauffage + ECS + cuisine)","🔥"),
                sp("DASRI ≈",           "9.6 t/an (80 kg/résident/an — plus médicalisé)","🗑️"),
                sp("↺ Différence clé", "USLD : 2× plus d'élec et de DASRI qu'EHPAD standard","🔄"),
                sp("Source ≈",          "HAS / ADEME 2023 / FEHAP","ℹ️")
            )));

        return s;
    }

    // ──────────────────────────────────────────────────────────────────────
    // HELPERS
    // ──────────────────────────────────────────────────────────────────────

    private Sector sector(String name, String desc, String icon, String color, String unit) {
        Sector s = new Sector(); s.setName(name); s.setDescription(desc);
        s.setIcon(icon); s.setColor(color); s.setUnitLabel(unit); return s;
    }

    private ScopeDefinition scope(Sector sector, int num, String label, String title,
                                   String desc, String formula, String unit,
                                   String norm, List<Map<String,String>> vars) {
        ScopeDefinition sc = new ScopeDefinition();
        sc.setSector(sector); sc.setScopeNumber(num); sc.setLabel(label);
        sc.setTitle(title); sc.setDescription(desc);
        sc.setFormula(formula); sc.setUnit(unit);
        sc.setVariablesJson(toJson(vars)); return sc;
    }

    private EquipmentPreset equipment(Sector sector, String name, String manufacturer,
                                       String family, String category, String subcategory,
                                       String approxNote, List<String> changedParams,
                                       Map<String,Double> presets, List<EquipmentSpec> specs) {
        EquipmentPreset eq = new EquipmentPreset();
        eq.setSector(sector); eq.setName(name); eq.setManufacturer(manufacturer);
        eq.setFamily(family); eq.setCategory(category); eq.setSubcategory(subcategory);
        eq.setApproxNote(approxNote);
        eq.setChangedParamsJson(toJson(changedParams != null ? changedParams : List.of()));
        eq.setPresetValuesJson(toJson(presets));
        for (int i = 0; i < specs.size(); i++) { specs.get(i).setEquipment(eq); specs.get(i).setSortOrder(i); }
        eq.setSpecs(new ArrayList<>(specs)); return eq;
    }

    private EquipmentSpec sp(String lbl, String val, String icon) {
        EquipmentSpec s = new EquipmentSpec(); s.setLabel(lbl); s.setValue(val); s.setIcon(icon); return s;
    }
    private List<EquipmentSpec> specs(EquipmentSpec... ss) { return new ArrayList<>(Arrays.asList(ss)); }
    private Map<String,String> v(String key, String desc) { return Map.of("key",key,"description",desc); }
    @SafeVarargs private List<Map<String,String>> vars(Map<String,String>... vs) { return List.of(vs); }
    private String toJson(Object o) { try { return mapper.writeValueAsString(o); } catch(Exception e) { return "[]"; } }
}
