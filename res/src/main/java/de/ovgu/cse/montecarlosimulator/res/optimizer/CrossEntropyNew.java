package de.ovgu.cse.montecarlosimulator.res.optimizer;

import de.ovgu.cse.montecarlosimulator.MCS;
import org.eclipse.xtext.service.DispatchingProvider;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

public class CrossEntropyNew extends MCS implements IOptimizer  {

    private int[][] m_paths;
    private BigDecimal[] meu;
    private BigDecimal[] lambdaJ ;
    private final BigDecimal z = BigDecimal.ONE;
    private final double threshold = 0.001d;


    private final double Smoothing_Alpha = 0.5d;

    //    static {
//        System.loadLibrary("mcsopti");
//    }

    public CrossEntropyNew(List<int[]> _paths, BigDecimal[] orig_probality) {
        this.lambdaJ= new BigDecimal[orig_probality.length];
        this.meu = orig_probality;
        Arrays.fill(this.lambdaJ,BigDecimal.ONE);
        m_paths = new int[_paths.size()][_paths.get(0).length];
        for (int i = 0; i < _paths.size(); i++) {
            for (int j = 0; j < _paths.get(0).length; j++) {
                m_paths[i][j] = _paths.get(i)[j];
            }
        }
    }
    public BigDecimal calculateLi(BigDecimal[] meu,BigDecimal[] lambda,int UkW){
        BigDecimal etaXs = BigDecimal.ZERO;
        BigDecimal scalarProduct = BigDecimal.ONE;
        BigDecimal Li = BigDecimal.ONE;
        for (int i = 0; i < UkW ; i++) {
            etaXs = calculateEtaXs(lambda[i],meu[i]);
            for (int j = 0; j < lambda.length ; j++) {
                scalarProduct = scalarProduct.multiply(etaXs.max(lambda[j])).divide((etaXs.max(meu[j])),RoundingMode.HALF_DOWN);
            }
        }
        for (int i = 0; i < UkW ; i++) {
                if (i % 2 != 0) {
                    BigDecimal temp = (lambda[i - 1].multiply(lambda[i]).divide(meu[i - 1].multiply(meu[i]),RoundingMode.HALF_DOWN));
                    Li = scalarProduct.multiply(temp).multiply(Li);
                }

            }

//        for (int i = 0; i < UkW ; i++) {
//            etaXs = calculateEtaXs(lambda[i],meu[i]);
//            for (int j = 0; j < lambda.length ; j++) {
////                scalarProduct = scalarProduct.multiply(etaXs.max(lambda[j]).divide(etaXs.max(meu[j]),RoundingMode.HALF_DOWN));
//                if(i%2 != 0) {
//                    scalarProduct = scalarProduct.multiply(etaXs.max(lambda[j]).multiply(meu[i - 1].multiply(meu[i])));
//                }
//            }
//        }
//        for (int i = 0; i < UkW ; i++) {
//        for (int j = 1; j < lambda.length ; j++) {
//            if (i % 2 != 0) {
//                Li = Li.multiply(etaXs.max(lambda[j]).multiply(lambda[i - 1].multiply(lambda[i])));
//            }
//        }
//        }
//        Li = scalarProduct.divide(Li,RoundingMode.HALF_DOWN);
        return Li;
    }
    public BigDecimal calculateEtaXs(BigDecimal lambada,BigDecimal meu){
        BigDecimal numerator =  meu.multiply(lambada);
        BigDecimal denominator = BigDecimal.ZERO;

        for (BigDecimal lambdaElement : this.lambdaJ) {
            denominator = denominator.add(lambdaElement.multiply(meu));
        }

        return numerator.divide(denominator, RoundingMode.HALF_DOWN);
    }
    public BigDecimal calculateNumerator(BigDecimal Li,int N,int[] U){
        BigDecimal numerator = BigDecimal.ONE;
        BigDecimal numeratorSummation = BigDecimal.ZERO;

//        i < N initially

        for (int i = 0; i < U.length ; i++) {

            numeratorSummation = numeratorSummation.add(numerator.multiply(z).multiply(Li).multiply(BigDecimal.valueOf(U[i])));
        }

        return numeratorSummation;
    }
    public BigDecimal calculateDenominatorLeft(BigDecimal Li,int N){

        Li = Li.multiply(z).multiply(BigDecimal.valueOf(N));

        return Li;
    }
    public BigDecimal calculateDenominatorRight(BigDecimal[] lambdaJ,int pathLengthW){

        BigDecimal etaXs = BigDecimal.ZERO;
        BigDecimal etaKs = BigDecimal.ZERO;
        BigDecimal addingElement = BigDecimal.ZERO;
        for (int i = 0; i <pathLengthW; i++) {
            etaXs = calculateEtaXs(lambdaJ[i],this.meu[i]);
            etaXs = etaXs.max(lambdaJ[i]);

            etaKs = calculateEtaXs(lambdaJ[i],this.meu[i]);
            etaKs = etaKs.divide(etaXs,RoundingMode.HALF_DOWN);


            addingElement = addingElement.add(etaKs);
        }



        return addingElement;
    }
    public boolean thresholdComapre(BigDecimal[] Array1 , BigDecimal[] Array2){
        int count = 0;

        for (int i = 0; i <Array1.length ; i++) {

            BigDecimal difference = Array1[i].subtract(Array2[i]).abs();
            if(difference.doubleValue() < threshold){
                count++;
                if(count == Array1.length-1){
                    return true;
                }
            }

        }

        return false;
    }
    public static BigDecimal[] normalise(BigDecimal[] probablities){

        BigDecimal[] normalisedProbalities = new BigDecimal[probablities.length];

        for(int i=0; i<probablities.length; i++){
            if(i%2 == 0){
                normalisedProbalities[i] = probablities[i].divide(probablities[i].add(probablities[i+1]), RoundingMode.HALF_DOWN);
            }else{
                normalisedProbalities[i] = probablities[i].divide(probablities[i].add(probablities[i-1]), RoundingMode.HALF_DOWN);
            }
        }
        return normalisedProbalities;
    }

    public BigDecimal[] convertToBigdecimalArray(int[] Uik){
        BigDecimal[] UIk_Bigdecimal = new BigDecimal[Uik.length];
        for (int i = 0; i <Uik.length ; i++) {
            UIk_Bigdecimal[i] = BigDecimal.valueOf(Uik[i]);
        }
        return UIk_Bigdecimal;
    }




    @Override
    public BigDecimal optimize(BigDecimal[] _pNew, int _maxItCnt) {
        int J = 0;
        int N = m_paths.length;
        BigDecimal Li = BigDecimal.ONE;
        BigDecimal numerator = BigDecimal.ZERO;
        BigDecimal denominatorLeft = BigDecimal.ZERO;
        BigDecimal denominatorRight = BigDecimal.ZERO;
        BigDecimal iterlambdaj = BigDecimal.ZERO;
        BigDecimal[] lambdajArray = new BigDecimal[this.lambdaJ.length];
        double Smoothing_Alpha_const = (1 - Smoothing_Alpha);
        BigDecimal[] lambdaarrayOriginal = new BigDecimal[this.lambdaJ.length];



        while (J <= _maxItCnt){
            int UkW = m_paths[0].length;
            Li = calculateLi(this.meu, this.lambdaJ, UkW);


            for (int j = 0; j <m_paths[0].length; j++) {
//                Li = calculateLi(this.meu, this.lambdaJ, UkW);

                for (int i = 0; i <m_paths.length ; i++) {
                        int[] UiK = m_paths[i];
//                        BigDecimal[] Uik_BigDecimal = convertToBigdecimalArray(UiK); because int array is used and converted
//                        Li = calculateLi(this.meu,this.lambdaJ, UkW);
                        numerator = numerator.add(calculateNumerator(Li, N, UiK));
                        denominatorLeft = denominatorLeft.add(calculateDenominatorLeft(Li, N));
                        denominatorRight = denominatorRight.add(calculateDenominatorRight(this.lambdaJ, UkW));

                    }
                iterlambdaj = numerator.divide((denominatorLeft.multiply(denominatorRight)), RoundingMode.HALF_EVEN);
                iterlambdaj = iterlambdaj.multiply(BigDecimal.valueOf(Smoothing_Alpha_const));
                iterlambdaj = (lambdaJ[j].multiply(BigDecimal.valueOf(Smoothing_Alpha))).add(iterlambdaj);
                lambdaarrayOriginal[j] =iterlambdaj;
                iterlambdaj = iterlambdaj.round(MathContext.DECIMAL128);

                lambdajArray[j] = iterlambdaj;
                numerator = BigDecimal.ZERO;
                denominatorLeft = BigDecimal.ZERO;
                denominatorRight = BigDecimal.ZERO;
//                System.out.println("calculated lambda"+ LocalTime.now());


                }

                if(thresholdComapre(this.lambdaJ,lambdajArray)){
                    System.out.println("lambda values: "+ Arrays.toString(lambdajArray));
//                    System.out.println("lambda original values: "+ Arrays.toString(lambdaarrayOriginal));
                    lambdajArray =normalise(lambdajArray);
                    System.arraycopy(lambdajArray, 0, _pNew, 0, _pNew.length);
                    return _pNew[0];
                };

            this.lambdaJ = lambdajArray;
//            System.out.println("first iteration completed");



            J++;
        }


        return _pNew[0];
    }
}
