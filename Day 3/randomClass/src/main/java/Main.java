public class Main {
    public static void main(String[] args) {
        System.out.println("Umsatz: " + MillionDollarIdea.calculateMonthlyRevenue(10, 9.99, 10));
        System.out.println("Break-even (Monate): " + MillionDollarIdea.calculateBreakEvenMonths(10000, 3000, 1900));
        System.out.println("Bewertung: " + MillionDollarIdea.rateIdea(50_000_000, 49, 100));
        System.out.println("Wachstum: " + MillionDollarIdea.projectGrowth(1000, 10, 2));
    }
}
