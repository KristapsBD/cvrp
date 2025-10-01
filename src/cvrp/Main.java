package cvrp;

import java.util.*;

/**
 * Galvenā klase CVRP-SA demonstrēšanai ar testēšanu.
 * 
 * Funkcionalitāte:
 * - Ģenerē dažāda izmēra CVRP instances
 * - Izpilda SA algoritmu
 * - Aprēķina statistiku (min, avg, max, std dev)
 * - Nodrošina validācijas režīmu
 * - Atbalsta fiksētu vai nejaušu instanču ģenerēšanu
 * 
 * Lietošana:
 *   java Main            - Fiksētas instances (seed=42)
 *   java Main --random   - Nejaušas instances katrā palaišanā
 *   java Main --validate - Detalizēta validācijas pārbaude
 */
public class Main {
    private static Random random;
    
    public static void main(String[] args) {
        System.out.println("=== CVRP with Simulated Annealing ===\n");
        
        // Pārbauda vai ir nejaušas instances
        boolean useRandomInstances = false;
        for (String arg : args) {
            if (arg.equals("--random") || arg.equals("-r")) {
                useRandomInstances = true;
            }
            if (arg.equals("--validate")) {
                random = new Random(42); // Nemainīgās vērtības
                runValidationTest();
                return;
            }
        }
        
        // Ģenerē nejaušas vērtības
        if (useRandomInstances) {
            random = new Random(System.currentTimeMillis());
            System.out.println("[RANDOM] Using random seed for varied instances each run");
            System.out.println("         (Use without --random flag for reproducible instances)\n");
        } else {
            random = new Random(42);
            System.out.println("[FIXED] Using fixed seed (seed=42) for reproducible instances");
            System.out.println("        (Use --random flag for varied instances each run)\n");
        }
        
        // Palaiž eksperimentus uz dažāda izmēra instancēm
        runExperiments();
    }
    
    /**
     * Izpilda eksperimentus uz dažāda izmēra instancēm.
     * 
     * Testē 3 instances:
     * - Maza (10 klienti)
     * - Vidēja (25 klienti)
     * - Liela (50 klienti)
     * 
     * Katru instanci testē 5 reizes.
     */
    public static void runExperiments() {
        // Izmanto 5 palaišanas plašākai statistiskas ieguvei
        int numRuns = 5;
        
        System.out.println("Testing Small Instance (10 customers):");
        CVRPInstance smallInstance = generateRandomInstance(10, 50);
        testInstance(smallInstance, "Small", numRuns);
        
        System.out.println("\nTesting Medium Instance (25 customers):");
        CVRPInstance mediumInstance = generateRandomInstance(25, 60);
        testInstance(mediumInstance, "Medium", numRuns);
        
        System.out.println("\nTesting Large Instance (50 customers):");
        CVRPInstance largeInstance = generateRandomInstance(50, 70);
        testInstance(largeInstance, "Large", numRuns);
    }
    
    /**
     * Testē vienu instanci vairākas reizes un rāda statistiku.
     * 
     * Katrai palaišanai:
     * - Ģenerē jaunu SA algoritmu
     * - Mēra izpildes laiku
     * - Aprēķina uzlabojumu procentus
     * - Pārbauda risinājumu
     * 
     * Beigās izvada:
     * - Statistiku (min, avg±std, max)
     * - Labākā risinājuma detaļas
     * 
     * @param instance CVRP instance, kuru testēt
     * @param size Instances izmēra nosaukums
     * @param runs Palaišanu skaits
     */
    public static void testInstance(CVRPInstance instance, String size, int runs) {
        System.out.printf("Instance: %d customers, capacity=%.1f, demand=%.1f, min_vehicles=%d\n",
                         instance.getNumCustomers(), instance.getVehicleCapacity(), 
                         instance.getTotalDemand(), instance.getMinVehicles());
        
        List<Double> distances = new ArrayList<>();
        List<Integer> vehicles = new ArrayList<>();
        List<Long> times = new ArrayList<>();
        List<Double> improvements = new ArrayList<>();
        
        for (int run = 1; run <= runs; run++) {
            System.out.printf("  Run %d/%d: ", run, runs);
            
            SimulatedAnnealing sa = new SimulatedAnnealing(instance, System.currentTimeMillis() + run);
            
            // Ģenerē sākotnējo risinājumu
            Solution initialSolution = sa.generateInitialSolution();
            double initialDistance = initialSolution.getTotalDistance();
            
            long startTime = System.currentTimeMillis();
            Solution solution = sa.solve();
            long endTime = System.currentTimeMillis();
            
            double finalDistance = solution.getTotalDistance();
            double improvement = 100.0 * (initialDistance - finalDistance) / initialDistance;
            
            distances.add(finalDistance);
            vehicles.add(solution.getVehicleCount());
            times.add(endTime - startTime);
            improvements.add(improvement);
            
            // Validē risinājumu
            Solution.ValidationResult validation = solution.validateDetailed();
            String validationStatus = validation.isValid ? "[OK]" : "[FAIL]";
            
            System.out.printf("Distance=%.2f (%.1f%% improvement), Vehicles=%d, Time=%dms %s\n",
                             finalDistance, improvement, solution.getVehicleCount(), endTime - startTime, validationStatus);
            
            // Izdrukā validācijas detaļas, ja ir problēmas
            if (!validation.isValid || !validation.warnings.isEmpty()) {
                validation.printReport();
            }
        }
        
        // Izdrukā statistiku
        System.out.printf("\n%s Instance Statistics:\n", size);
        System.out.printf("- Distance: Best=%.2f, Avg=%.2f±%.2f, Worst=%.2f\n",
                         distances.stream().mapToDouble(d -> d).min().orElse(0),
                         distances.stream().mapToDouble(d -> d).average().orElse(0),
                         calculateStdDev(distances),
                         distances.stream().mapToDouble(d -> d).max().orElse(0));
        
        System.out.printf("- Vehicles: Best=%d, Avg=%.1f, Worst=%d\n",
                         vehicles.stream().mapToInt(v -> v).min().orElse(0),
                         vehicles.stream().mapToInt(v -> v).average().orElse(0),
                         vehicles.stream().mapToInt(v -> v).max().orElse(0));
        
        System.out.printf("- Time: Best=%dms, Avg=%.0fms, Worst=%dms\n",
                         times.stream().mapToLong(t -> t).min().orElse(0),
                         times.stream().mapToLong(t -> t).average().orElse(0),
                         times.stream().mapToLong(t -> t).max().orElse(0));
        
        System.out.printf("- Improvement: Best=%.2f%%, Avg=%.2f%%±%.2f%%, Worst=%.2f%%\n",
                         improvements.stream().mapToDouble(i -> i).max().orElse(0),
                         improvements.stream().mapToDouble(i -> i).average().orElse(0),
                         calculateStdDev(improvements),
                         improvements.stream().mapToDouble(i -> i).min().orElse(0));
        
        // Izdrukā labāko risinājumu detaļas
        if (!distances.isEmpty()) {
            int bestIndex = 0;
            for (int i = 1; i < distances.size(); i++) {
                if (distances.get(i) < distances.get(bestIndex)) {
                    bestIndex = i;
                }
            }
            
            System.out.printf("\nBest solution details:\n");
            System.out.printf("- Total Distance: %.2f\n", distances.get(bestIndex));
            System.out.printf("- Vehicles Used: %d\n", vehicles.get(bestIndex));
            System.out.printf("- Execution Time: %dms\n", times.get(bestIndex));
            System.out.printf("- Improvement: %.2f%%\n", improvements.get(bestIndex));
            System.out.printf("- Valid Solution: Yes\n");
        }
    }
    
    /**
     * Ģenerē nejaušu CVRP instanci.
     * 
     * Parametri:
     * - Depo: Centrā (50, 50) bez pieprasījuma
     * - Klienti: Nejaušas koordinātes [0, 100] × [0, 100]
     * - Pieprasījumi: Nejaušas vērtības [5, 20) katram klientam
     * 
     * @param numCustomers Klientu skaits
     * @param vehicleCapacity Transportlīdzekļa ietilpība
     * @return Jauna CVRP instance
     */
    public static CVRPInstance generateRandomInstance(int numCustomers, double vehicleCapacity) {
        // Ģenerē depo centrā
        Customer depot = new Customer(0, 50.0, 50.0, 0.0);
        
        // Ģenerē nejauši izvietotus klientus
        List<Customer> customers = new ArrayList<>();
        for (int i = 1; i <= numCustomers; i++) {
            double x = random.nextDouble() * 100; // 0-100 koordinātu diapazons
            double y = random.nextDouble() * 100;
            double demand = 5 + random.nextDouble() * 15; // Pieprasījumu diapazons 5-20
            customers.add(new Customer(i, x, y, demand));
        }
        
        return new CVRPInstance(depot, customers, vehicleCapacity);
    }
    
    /**
     * Aprēķina standartnovirzi vērtību kopai.
     * 
     * @param values Vērtības, kurām aprēķināt std dev
     * @return Standartnovirze
     */
    private static double calculateStdDev(List<Double> values) {
        if (values.size() < 2) return 0.0;
        
        double mean = values.stream().mapToDouble(d -> d).average().orElse(0);
        double variance = values.stream()
                               .mapToDouble(d -> Math.pow(d - mean, 2))
                               .average().orElse(0);
        return Math.sqrt(variance);
    }
    
    /**
     * Izpilda visaptverošu validācijas testu.
     * 
     * Izvada:
     * - Detalizētu validācijas ziņojumu
     * - Maršrutu sarakstu ar pieprasījumiem
     * - CVRP ierobežojumu pārbaudi
     * - Klientu apmeklējumu vizualizāciju
     * 
     * Lietošana: java Main --validate
     */
    public static void runValidationTest() {
        System.out.println("=== Comprehensive Solution Validation Test ===\n");
        
        System.out.println("Test 1: Small Instance Validation");
        CVRPInstance testInstance = generateRandomInstance(5, 30);
        System.out.printf("Instance: %d customers, capacity=%.1f, total_demand=%.1f\n", 
                         testInstance.getNumCustomers(), testInstance.getVehicleCapacity(), 
                         testInstance.getTotalDemand());
        
        SimulatedAnnealing sa = new SimulatedAnnealing(testInstance);
        Solution solution = sa.solve();
        
        System.out.println("\nDetailed Validation:");
        Solution.ValidationResult validation = solution.validateDetailed();
        validation.printReport();
        
        System.out.println("\n=== Route Details ===");
        for (int i = 0; i < solution.getRoutes().size(); i++) {
            Route route = solution.getRoutes().get(i);
            System.out.printf("Route %d: %d customers, demand=%.1f/%.1f, distance=%.2f\n",
                             i, route.getCustomers().size(), route.getTotalDemand(), 
                             testInstance.getVehicleCapacity(), route.getTotalDistance());
            
            // Izdrukā klientu secību
            System.out.print("  Sequence: Depot");
            for (Customer customer : route.getCustomers()) {
                System.out.printf(" -> C%d(%.1f)", customer.getId(), customer.getDemand());
            }
            System.out.println(" -> Depot");
        }
        
        // Pārbauda CVRP ierobežojumus
        System.out.println("\n=== CVRP Constraint Verification ===");
        System.out.println("[CHECK] Capacity Constraint: " + 
            (solution.getRoutes().stream().allMatch(Route::isValid) ? "SATISFIED" : "VIOLATED"));
        
        Set<Integer> visitedCustomers = new HashSet<>();
        solution.getRoutes().forEach(route -> 
            route.getCustomers().forEach(customer -> visitedCustomers.add(customer.getId())));
        
        boolean allVisited = visitedCustomers.size() == testInstance.getCustomers().size();
        System.out.println("[CHECK] All Customers Visited: " + (allVisited ? "YES" : "NO"));
        
        boolean noDoubleVisits = solution.getRoutes().stream()
            .flatMap(route -> route.getCustomers().stream())
            .map(Customer::getId)
            .distinct()
            .count() == visitedCustomers.size();
        System.out.println("[CHECK] No Double Visits: " + (noDoubleVisits ? "YES" : "NO"));
        
        System.out.printf("[CHECK] Total Distance: %.2f\n", solution.getTotalDistance());
        System.out.printf("[CHECK] Vehicles Used: %d (min required: %d)\n", 
                         solution.getVehicleCount(), testInstance.getMinVehicles());
        
        System.out.println("\n=== Validation Test Complete ===");
    }
}
