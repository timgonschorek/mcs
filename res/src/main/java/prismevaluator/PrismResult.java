package prismevaluator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PrismResult {
    String name;
    BigDecimal result;
    int iteration;
    List<BigDecimal> lambdaValues = new ArrayList<>();

    public static BigDecimal convertStringExponentialToBigDecimal(String s) {
        return new BigDecimal(s.trim());

    }
}
