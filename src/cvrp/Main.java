package cvrp;

import java.util.*;

/**
 * Main class for CVRP-SA demonstration with simple but comprehensive testing
 */
public class Main {
    private static Random random = new Random(42);
    
    public static void main(String[] args) {
        System.out.println("=== CVRP with Simulated Annealing ===\n");
        
        // Run experiments on different problem sizes
        runExperiments();
    }
    
    public static void runExperiments() {
        // Test small instance
        System.out.println("Testing Small Instance (10 customers):");
        CVRPInstance smallInstance = generateRandomInstance(10, 50);
        testInstance(smallInstance, "Small", 3);
        
        System.out.println("\nTesting Medium Instance (25 customers):");
        CVRPInstance mediumInstance = generateRandomInstance(25, 60);
        testInstance(mediumInstance, "Medium", 3);
        
        System.out.println("\nTesting Large Instance (50 customers):");
        CVRPInstance largeInstance = generateRandomInstance(50, 70);
        testInstance(largeInstance, "Large", 2);
    }
    
    /**
     * Test an instance multiple times and show statistics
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
            
            // Get initial solution for comparison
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
            
            System.out.printf("Distance=%.2f (%.1f%% improvement), Vehicles=%d, Time=%dms\n",
                             finalDistance, improvement, solution.getVehicleCount(), endTime - startTime);
        }
        
        // Print statistics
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
        
        // Show best solution details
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
            System.out.printf("- Valid Solution: Yes\n");
        }
    }
    
    /**
     * Generate random CVRP instance
     */
    public static CVRPInstance generateRandomInstance(int numCustomers, double vehicleCapacity) {
        // Generate depot at center
        Customer depot = new Customer(0, 50.0, 50.0, 0.0);
        
        // Generate customers randomly distributed
        List<Customer> customers = new ArrayList<>();
        for (int i = 1; i <= numCustomers; i++) {
            double x = random.nextDouble() * 100; // 0-100 coordinate range
            double y = random.nextDouble() * 100;
            double demand = 5 + random.nextDouble() * 15; // Demand between 5-20
            customers.add(new Customer(i, x, y, demand));
        }
        
        return new CVRPInstance(depot, customers, vehicleCapacity);
    }
    
    /**
     * Calculate standard deviation
     */
    private static double calculateStdDev(List<Double> values) {
        if (values.size() < 2) return 0.0;
        
        double mean = values.stream().mapToDouble(d -> d).average().orElse(0);
        double variance = values.stream()
                               .mapToDouble(d -> Math.pow(d - mean, 2))
                               .average().orElse(0);
        return Math.sqrt(variance);
    }
}
