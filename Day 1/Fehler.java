public class Fehler {
    
    public static void main(String[] args) {
        double baseprice = 100.0;
        double specialprice = 50.0;
        double extraprice = 5.0;
        int extras = 0;
        double discount = 2.0;
        double result = calculatePrice(baseprice, specialprice, extraprice, extras, discount);
        
        boolean result = test_calculate_price();
        
        System.out.println(result);
    }

    public static double calculatePrice(double baseprice, double specialprice, double extraprice, int extras, double discount) {
        double addon_discount;
        double result;
        
        if (extras >= 3) 
            addon_discount = 10;
        else if (extras >= 5)
            addon_discount = 15;
        else 
            addon_discount = 0;
        
        if (discount > addon_discount)
            addon_discount = discount;
        
        result = baseprice/100.0 * (100-discount) + specialprice
                + extraprice/100.0 * (100-addon_discount);
        
        return result;
    }
    
    public static boolean test_calculate_price(){
        double price;
        boolean test_ok = true;

        // < your code>
        // Each row: baseprice, specialprice, extraprice, extras, discount, expected
        double[][] testcases = {
            {100.0, 50.0, 5.0, 0,  0.0, 155.0 },  // no extras, no discount
            {100.0, 50.0, 5.0, 0,  2.0, 152.9 },  // dealer discount also applies to extras
            {100.0, 50.0, 5.0, 3,  2.0, 152.5 },  // 3 extras -> 10% on extras
            {100.0, 50.0, 5.0, 4,  2.0, 152.5 },  // 4 extras -> still 10%
            {100.0, 50.0, 5.0, 5,  2.0, 152.25},  // 5 extras -> 15% on extras
            {100.0, 50.0, 5.0, 3, 20.0, 134.0 },  // dealer discount > addon discount -> 20% on extras
            {100.0, 50.0, 5.0, 5, 20.0, 134.0 },  // dealer discount > 15% -> 20% on extras
        };

        for (int i = 0; i < testcases.length; i++) {
            double[] t = testcases[i];
            price = calculatePrice(t[0], t[1], t[2], (int) t[3], t[4]);
            double expected = t[5];

            if (Math.abs(price - expected) > 0.001) {
                System.out.println("Test " + (i + 1) + " FAILED: extras=" + (int) t[3]
                        + ", discount=" + t[4] + " -> expected " + expected + ", got " + price);
                test_ok = false;
            } else {
                System.out.println("Test " + (i + 1) + " passed");
            }
        }

        return test_ok;
    }
}
