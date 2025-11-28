package bookstats;

public class Main {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Run: java -jar app.jar <folder> <attribute>");
            return;
        }
        long start = System.currentTimeMillis();
        
        new StatisticsService().process(args[0], args[1], 4); // 4 потоки
        
        System.out.println("Done in " + (System.currentTimeMillis() - start) + "ms");
    }
}