package cvrp;

import java.util.*;

/**
 * Simplified but effective Simulated Annealing algorithm for CVRP
 * Focuses on the most important improvements while keeping code understandable
 */
public class SimulatedAnnealing {
    private CVRPInstance instance;
    private Random random;
    
    // SA parameters - good fixed values that work well
    private double initialTemperature = 1000.0;
    private double finalTemperature = 0.1;
    private double coolingRate = 0.995;
    private int maxIterations = 50000;
    
    public SimulatedAnnealing(CVRPInstance instance) {
        this.instance = instance;
        this.random = new Random(42); // Fixed seed for reproducibility
    }
    
    public SimulatedAnnealing(CVRPInstance instance, long seed) {
        this.instance = instance;
        this.random = new Random(seed);
    }
    
    /**
     * Main solving method
     */
    public Solution solve() {
        // Generate good initial solution using Clarke-Wright Savings
        Solution currentSolution = generateInitialSolution();
        double currentCost = evaluateSolution(currentSolution);
        
        Solution bestSolution = new Solution(currentSolution);
        double bestCost = currentCost;
        
        double temperature = initialTemperature;
        int iteration = 0;
        
        System.out.printf("Initial solution: Distance=%.2f, Vehicles=%d\n", 
                         currentCost, currentSolution.getVehicleCount());
        
        while (temperature > finalTemperature && iteration < maxIterations) {
            // Generate neighbor solution using best neighborhood operations
            Solution neighbor = generateNeighbor(currentSolution);
            if (neighbor == null) {
                iteration++;
                continue;
            }
            
            double neighborCost = evaluateSolution(neighbor);
            
            // Acceptance criteria
            boolean accept = false;
            if (neighborCost < currentCost) {
                accept = true; // Better solution
            } else {
                double delta = neighborCost - currentCost;
                double acceptanceProbability = Math.exp(-delta / temperature);
                accept = random.nextDouble() < acceptanceProbability;
            }
            
            if (accept) {
                currentSolution = neighbor;
                currentCost = neighborCost;
                
                if (currentCost < bestCost) {
                    bestSolution = new Solution(currentSolution);
                    bestCost = currentCost;
                    System.out.printf("New best: Distance=%.2f, Vehicles=%d (iter %d)\n", 
                                     bestCost, bestSolution.getVehicleCount(), iteration);
                }
            }
            
            temperature *= coolingRate;
            iteration++;
            
            // Progress update
            if (iteration % 10000 == 0) {
                System.out.printf("Iteration %d: Temp=%.3f, Current=%.2f, Best=%.2f\n", 
                                 iteration, temperature, currentCost, bestCost);
            }
        }
        
        System.out.printf("Final solution: Distance=%.2f, Vehicles=%d (Total iterations: %d)\n", 
                         bestCost, bestSolution.getVehicleCount(), iteration);
        
        return bestSolution;
    }
    
    /**
     * Generate initial solution using simplified Clarke-Wright Savings Algorithm
     */
    public Solution generateInitialSolution() {
        List<Customer> customers = instance.getCustomers();
        Customer depot = instance.getDepot();
        
        // Step 1: Create individual routes for each customer
        Solution solution = new Solution(instance);
        Map<Customer, Route> customerToRoute = new HashMap<>();
        
        for (Customer customer : customers) {
            Route route = new Route(instance);
            route.addCustomer(customer);
            solution.addRoute(route);
            customerToRoute.put(customer, route);
        }
        
        // Step 2: Calculate savings and merge routes
        List<Saving> savings = new ArrayList<>();
        for (int i = 0; i < customers.size(); i++) {
            for (int j = i + 1; j < customers.size(); j++) {
                Customer ci = customers.get(i);
                Customer cj = customers.get(j);
                double saving = depot.distanceTo(ci) + depot.distanceTo(cj) - ci.distanceTo(cj);
                savings.add(new Saving(ci, cj, saving));
            }
        }
        
        // Sort savings in descending order
        savings.sort((a, b) -> Double.compare(b.saving, a.saving));
        
        // Merge routes based on savings
        for (Saving saving : savings) {
            Customer ci = saving.customer1;
            Customer cj = saving.customer2;
            
            Route routeI = customerToRoute.get(ci);
            Route routeJ = customerToRoute.get(cj);
            
            if (routeI == routeJ) continue; // Already in same route
            
            // Check if merge is feasible (capacity constraint)
            if (routeI.getTotalDemand() + routeJ.getTotalDemand() <= instance.getVehicleCapacity()) {
                // Simple merge: add all customers from routeJ to routeI
                Route mergedRoute = new Route(instance);
                for (Customer customer : routeI.getCustomers()) {
                    mergedRoute.addCustomer(customer);
                }
                for (Customer customer : routeJ.getCustomers()) {
                    mergedRoute.addCustomer(customer);
                }
                
                // Update solution
                solution.removeRoute(routeI);
                solution.removeRoute(routeJ);
                solution.addRoute(mergedRoute);
                
                // Update mapping
                for (Customer customer : mergedRoute.getCustomers()) {
                    customerToRoute.put(customer, mergedRoute);
                }
            }
        }
        
        return solution;
    }
    
    /**
     * Evaluate solution quality - minimize distance primarily
     */
    private double evaluateSolution(Solution solution) {
        if (!solution.isValid()) {
            return Double.MAX_VALUE; // Invalid solutions get maximum penalty
        }
        
        double totalDistance = solution.getTotalDistance();
        int vehicleCount = solution.getVehicleCount();
        
        // Primary objective: minimize distance, secondary: minimize vehicles
        return totalDistance + vehicleCount * 0.1;
    }
    
    /**
     * Generate neighbor solution using the 3 most effective operations
     */
    private Solution generateNeighbor(Solution current) {
        Solution neighbor = new Solution(current);
        
        // Weighted selection of the 3 most effective neighborhood operations
        double rand = random.nextDouble();
        
        if (rand < 0.5) {
            return relocateInterRoute(neighbor);  // Most effective for CVRP
        } else if (rand < 0.8) {
            return twoOptIntraRoute(neighbor);    // Good for route optimization
        } else {
            return exchangeCustomers(neighbor);   // Good for load balancing
        }
    }
    
    /**
     * Move customer from one route to another
     */
    private Solution relocateInterRoute(Solution solution) {
        if (solution.getRoutes().size() < 2) return solution;
        
        Route fromRoute = solution.getRoutes().get(random.nextInt(solution.getRoutes().size()));
        Route toRoute = solution.getRoutes().get(random.nextInt(solution.getRoutes().size()));
        
        if (fromRoute == toRoute || fromRoute.isEmpty()) return solution;
        
        int customerIndex = random.nextInt(fromRoute.size());
        Customer customer = fromRoute.getCustomer(customerIndex);
        
        // Check if customer fits in destination route
        if (toRoute.getTotalDemand() + customer.getDemand() <= instance.getVehicleCapacity()) {
            fromRoute.removeCustomer(customerIndex);
            
            int insertIndex = toRoute.isEmpty() ? 0 : random.nextInt(toRoute.size() + 1);
            toRoute.addCustomer(insertIndex, customer);
            
            solution.removeEmptyRoutes();
        }
        
        return solution;
    }
    
    /**
     * 2-opt improvement within a route
     */
    private Solution twoOptIntraRoute(Solution solution) {
        if (solution.getRoutes().isEmpty()) return solution;
        
        Route route = solution.getRoutes().get(random.nextInt(solution.getRoutes().size()));
        if (route.size() < 4) return solution;
        
        List<Customer> customers = new ArrayList<>(route.getCustomers());
        
        int i = random.nextInt(customers.size() - 2);
        int j = i + 2 + random.nextInt(customers.size() - i - 2);
        
        // Reverse the segment between i+1 and j (inclusive)
        Collections.reverse(customers.subList(i + 1, j + 1));
        
        // Create new route with reversed segment
        Route newRoute = new Route(instance);
        for (Customer customer : customers) {
            newRoute.addCustomer(customer);
        }
        
        solution.getRoutes().set(solution.getRoutes().indexOf(route), newRoute);
        
        return solution;
    }
    
    /**
     * Exchange customers between two routes
     */
    private Solution exchangeCustomers(Solution solution) {
        if (solution.getRoutes().size() < 2) return solution;
        
        Route route1 = solution.getRoutes().get(random.nextInt(solution.getRoutes().size()));
        Route route2 = solution.getRoutes().get(random.nextInt(solution.getRoutes().size()));
        
        if (route1 == route2 || route1.isEmpty() || route2.isEmpty()) return solution;
        
        int index1 = random.nextInt(route1.size());
        int index2 = random.nextInt(route2.size());
        
        Customer customer1 = route1.getCustomer(index1);
        Customer customer2 = route2.getCustomer(index2);
        
        // Check capacity constraints after exchange
        double route1NewDemand = route1.getTotalDemand() - customer1.getDemand() + customer2.getDemand();
        double route2NewDemand = route2.getTotalDemand() - customer2.getDemand() + customer1.getDemand();
        
        if (route1NewDemand <= instance.getVehicleCapacity() && 
            route2NewDemand <= instance.getVehicleCapacity()) {
            
            route1.removeCustomer(index1);
            route2.removeCustomer(index2);
            
            route1.addCustomer(index1, customer2);
            route2.addCustomer(index2, customer1);
        }
        
        return solution;
    }
    
    /**
     * Helper class for savings algorithm
     */
    private static class Saving {
        Customer customer1, customer2;
        double saving;
        
        Saving(Customer c1, Customer c2, double s) {
            customer1 = c1;
            customer2 = c2;
            saving = s;
        }
    }
    
    // Setters for parameter tuning
    public void setInitialTemperature(double temperature) { this.initialTemperature = temperature; }
    public void setCoolingRate(double rate) { this.coolingRate = rate; }
    public void setMaxIterations(int iterations) { this.maxIterations = iterations; }
}
