package cvrp;

import java.util.*;

/**
 * Klase, kas reprezentē pilnu CVRP risinājumu ar vairākiem maršrutiem.
 * 
 * Risinājums sastāv no:
 * - Maršrutu kopas (katrs maršruts - viens transportlīdzeklis)
 * - Saites uz CVRP instanci (depo, ietilpība)
 * 
 * Klase nodrošina:
 * - Kopējā attāluma aprēķināšanu
 * - Risinājuma validāciju (visu ierobežojumu pārbaudi)
 * - Detalizētu kļūdu ziņošanu
 * 
 * Validācija pārbauda:
 * - Ietilpības ierobežojumus katrā maršrutā
 * - Vai katrs klients apmeklēts tieši vienu reizi
 * - Vai visi klienti ir apkalpoti
 */
public class Solution {
    private List<Route> routes;
    private CVRPInstance instance;
    
    /**
     * Konstruktors tukša risinājuma izveidošanai.
     * 
     * @param instance CVRP uzdevuma instance
     */
    public Solution(CVRPInstance instance) {
        this.instance = instance;
        this.routes = new ArrayList<>();
    }
    
    /**
     * Kopijas konstruktors.
     * Izveido kopiju no esoša risinājuma.
     * 
     * @param other Risinājums, kuru kopēt
     */
    public Solution(Solution other) {
        this.instance = other.instance;
        this.routes = new ArrayList<>();
        for (Route route : other.routes) {
            this.routes.add(new Route(route));
        }
    }
    
    /**
     * Pievieno maršrutu risinājumam.
     * 
     * @param route Maršruts, kuru pievienot
     */
    public void addRoute(Route route) {
        routes.add(route);
    }
    
    /**
     * Izņem maršrutu no risinājuma.
     * 
     * @param route Maršruts, kuru izņemt
     */
    public void removeRoute(Route route) {
        routes.remove(route);
    }
    
    /**
     * Izņem visus tukšos maršrutus no risinājuma.
     * Noderīgi pēc klientu pārvietošanas starp maršrutiem.
     */
    public void removeEmptyRoutes() {
        routes.removeIf(Route::isEmpty);
    }
    
    /**
     * Aprēķina risinājuma kopējo attālumu.
     * 
     * @return Visu maršrutu attālumu summa
     */
    public double getTotalDistance() {
        return routes.stream().mapToDouble(Route::getTotalDistance).sum();
    }
    
    /**
     * Validē risinājumu - pārbauda visus ierobežojumus.
     * 
     * @return true, ja risinājums ir derīgs
     */
    public boolean isValid() {
        ValidationResult result = validateDetailed();
        return result.isValid;
    }
    
    /**
     * Veic detalizētu risinājuma validāciju ar kļūdu ziņošanu.
     * 
     * Pārbauda:
     * 1. Ietilpības ierobežojumus visos maršrutos
     * 2. Vai katrs klients apmeklēts tieši vienu reizi
     * 3. Vai visi klienti ir apkalpoti
     * 4. Vai ir tukši maršruti
     * 
     * @return ValidationResult objekts ar detalizētu informāciju
     */
    public ValidationResult validateDetailed() {
        ValidationResult result = new ValidationResult();
        
        // 1. Pārbauda, vai visi maršruti atbilst ietilpības ierobežojumam
        for (int i = 0; i < routes.size(); i++) {
            Route route = routes.get(i);
            if (!route.isValid()) {
                result.addError(String.format("Route %d exceeds capacity: %.2f > %.2f", 
                    i, route.getTotalDemand(), instance.getVehicleCapacity()));
            }
        }
        
        // 2. Pārbauda, vai katrs klients apmeklēts tieši vienu reizi
        Set<Integer> visitedCustomers = new HashSet<>();
        Map<Integer, Integer> customerRouteMap = new HashMap<>();
        
        for (int routeIdx = 0; routeIdx < routes.size(); routeIdx++) {
            Route route = routes.get(routeIdx);
            for (Customer customer : route.getCustomers()) {
                int customerId = customer.getId();
                if (!visitedCustomers.add(customerId)) {
                    result.addError(String.format("Customer %d visited multiple times (routes %d and %d)", 
                        customerId, customerRouteMap.get(customerId), routeIdx));
                } else {
                    customerRouteMap.put(customerId, routeIdx);
                }
            }
        }
        
        // 3. Pārbauda, vai visi klienti ir apmeklēti
        Set<Integer> expectedCustomers = new HashSet<>();
        for (Customer customer : instance.getCustomers()) {
            expectedCustomers.add(customer.getId());
        }
        
        for (int customerId : expectedCustomers) {
            if (!visitedCustomers.contains(customerId)) {
                result.addError(String.format("Customer %d not visited", customerId));
            }
        }
        
        // 4. Pārbauda tukšos maršrutus
        long emptyRoutes = routes.stream().filter(Route::isEmpty).count();
        if (emptyRoutes > 0) {
            result.addWarning(String.format("%d empty routes found", emptyRoutes));
        }
        
        // Piezīme: Attāluma aprēķins ir vienkārša summa, nav nepieciešams atkārtoti validēt
        
        result.isValid = result.errors.isEmpty();
        return result;
    }
    
    /**
     * Iekšējā klase validācijas rezultātu glabāšanai.
     * 
     * Satur:
     * - Validācijas statusu
     * - Kļūdu sarakstu
     * - Brīdinājumu sarakstu
     * - Metodi detalizēta ziņojuma izvadei
     */
    public static class ValidationResult {
        public boolean isValid = true;
        public List<String> errors = new ArrayList<>();
        public List<String> warnings = new ArrayList<>();
        
        /**
         * Pievieno kļūdu un atzīmē risinājumu kā nederīgu.
         * 
         * @param error Kļūdas apraksts
         */
        public void addError(String error) {
            errors.add(error);
            isValid = false;
        }
        
        /**
         * Pievieno brīdinājumu.
         * 
         * @param warning Brīdinājuma teksts
         */
        public void addWarning(String warning) {
            warnings.add(warning);
        }
        
        /**
         * Izdrukā detalizētu validācijas ziņojumu.
         */
        public void printReport() {
            System.out.println("=== Solution Validation Report ===");
            System.out.println("Status: " + (isValid ? "VALID" : "INVALID"));
            
            if (!errors.isEmpty()) {
                System.out.println("\nErrors:");
                for (String error : errors) {
                    System.out.println("  [ERROR] " + error);
                }
            }
            
            if (!warnings.isEmpty()) {
                System.out.println("\nWarnings:");
                for (String warning : warnings) {
                    System.out.println("  [WARNING] " + warning);
                }
            }
            
            if (isValid && errors.isEmpty() && warnings.isEmpty()) {
                System.out.println("[OK] Solution is completely valid!");
            }
        }
    }
    
    // Get metodes
    public List<Route> getRoutes() {
        return routes;
    }
    
    public int getVehicleCount() {
        return routes.size();
    }
    
    /**
     * Atgriež risinājuma tekstuālu reprezentāciju.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Solution with ").append(routes.size()).append(" routes:\n");
        for (int i = 0; i < routes.size(); i++) {
            sb.append("Route ").append(i + 1).append(": ").append(routes.get(i).toString()).append("\n");
        }
        sb.append("Total Distance: ").append(String.format("%.2f", getTotalDistance()));
        sb.append(", Total Vehicles: ").append(getVehicleCount());
        return sb.toString();
    }
}
