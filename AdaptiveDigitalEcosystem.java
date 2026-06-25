import java.util.*;

class Gene {
    int speed;
    int vision;
    int efficiency;

    public Gene(Random rand) {
        speed = rand.nextInt(10) + 1;
        vision = rand.nextInt(10) + 1;
        efficiency = rand.nextInt(10) + 1;
    }

    public Gene(int speed, int vision, int efficiency) {
        this.speed = speed;
        this.vision = vision;
        this.efficiency = efficiency;
    }

    public Gene mutate(Random rand) {
        return new Gene(
                Math.max(1, speed + rand.nextInt(3) - 1),
                Math.max(1, vision + rand.nextInt(3) - 1),
                Math.max(1, efficiency + rand.nextInt(3) - 1)
        );
    }

    @Override
    public String toString() {
        return "[S:" + speed + ",V:" + vision + ",E:" + efficiency + "]";
    }
}

class Agent {
    private static int counter = 1;

    int id;
    Gene gene;
    int energy;
    int age;

    public Agent(Random rand) {
        id = counter++;
        gene = new Gene(rand);
        energy = 50;
        age = 0;
    }

    public Agent(Gene gene) {
        id = counter++;
        this.gene = gene;
        energy = 50;
        age = 0;
    }

    public void act(Environment env, Random rand) {
        age++;

        int resourceFound = env.collectResources(gene.vision);
        energy += resourceFound * gene.efficiency;

        energy -= gene.speed;

        if (energy > 120) {
            reproduce(env, rand);
            energy -= 40;
        }
    }

    private void reproduce(Environment env, Random rand) {
        Gene childGene = gene.mutate(rand);
        env.addAgent(new Agent(childGene));
    }

    public boolean isDead() {
        return energy <= 0 || age > 100;
    }

    public int fitness() {
        return energy + age;
    }

    @Override
    public String toString() {
        return "Agent#" + id +
                " Energy=" + energy +
                " Age=" + age +
                " Gene=" + gene;
    }
}

class Environment {
    private List<Agent> agents = new ArrayList<>();
    private int resources = 500;

    public void addAgent(Agent agent) {
        agents.add(agent);
    }

    public int collectResources(int vision) {
        int collected = Math.min(resources, vision * 2);
        resources -= collected;
        return collected;
    }

    public void regenerateResources() {
        resources += 100;
    }

    public void simulateGeneration(Random rand) {
        regenerateResources();

        List<Agent> newborns = new ArrayList<>();

        for (Agent agent : agents) {
            int beforeSize = agents.size();
            agent.act(this, rand);

            if (agents.size() > beforeSize) {
                newborns.add(agents.get(agents.size() - 1));
            }
        }

        agents.addAll(newborns);

        agents.removeIf(Agent::isDead);
    }

    public void printStatistics(int generation) {
        System.out.println("\n===== Generation " + generation + " =====");
        System.out.println("Population: " + agents.size());
        System.out.println("Resources: " + resources);

        Agent best = agents.stream()
                .max(Comparator.comparingInt(Agent::fitness))
                .orElse(null);

        if (best != null) {
            System.out.println("Best Agent:");
            System.out.println(best);
        }
    }

    public boolean extinct() {
        return agents.isEmpty();
    }
}

public class AdaptiveDigitalEcosystem {
    public static void main(String[] args) {
        Random rand = new Random();

        Environment env = new Environment();

        for (int i = 0; i < 20; i++) {
            env.addAgent(new Agent(rand));
        }

        for (int generation = 1; generation <= 100; generation++) {

            if (env.extinct()) {
                System.out.println("All agents became extinct.");
                break;
            }

            env.simulateGeneration(rand);
            env.printStatistics(generation);
        }

        System.out.println("\nSimulation Completed.");
    }
}