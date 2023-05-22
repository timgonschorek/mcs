package de.ovgu.cse.montecarlosimulator.res.optimizer;

import de.ovgu.cse.montecarlosimulator.res.sampling.models.compiler.translated.EightStateModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;


public class ZeroVarianceApproach {

    public BigDecimal[] ProbailitiyQ;

    public ZeroVarianceApproach(){
        this.ProbailitiyQ = addProbability();
    }



    public static BigDecimal[] addProbability(){
        ArrayList<BigDecimal> rddtm = new ArrayList<>();
        
        rddtm.add(new BigDecimal("9.98104799e-8"));
        rddtm.add(new BigDecimal("9.98104799e-8"));
        rddtm.add(new BigDecimal("0.0009970069"));
        //1
        rddtm.add(new BigDecimal("0.0009970069"));
        rddtm.add(new BigDecimal("0.0000997007"));
        rddtm.add(new BigDecimal("0.0000997007"));
        //2
        rddtm.add(new BigDecimal("9.98104799e-10"));
        rddtm.add(new BigDecimal("0.000098004"));
        rddtm.add(new BigDecimal("0.000098004"));
        //3
        rddtm.add(new BigDecimal("9.98104799e-10"));
        rddtm.add(new BigDecimal("9.97005885e-7"));
        rddtm.add(new BigDecimal("9.98104799e-8"));
        rddtm.add(new BigDecimal("0.000998004"));
        //4
        rddtm.add(new BigDecimal("9.97005885e-7"));
        rddtm.add(new BigDecimal("0.000098004"));
        rddtm.add(new BigDecimal("0.998002992"));
        //5
        rddtm.add(new BigDecimal("9.98104799e-13"));
        rddtm.add(new BigDecimal("0.000009981"));
        //6
        rddtm.add(new BigDecimal("9.98094818e-7"));
        rddtm.add(new BigDecimal("0.000009981"));
        //7
        rddtm.add(new BigDecimal("0.000009981"));
        rddtm.add(new BigDecimal("0.9980948176"));


        BigDecimal[] probabilityarraynew = new BigDecimal[rddtm.size()];

        for (int i = 0; i < rddtm.size(); i++) {
            probabilityarraynew[i] = rddtm.get(i);
        }


//        BigDecimal[] probabiliyQArray = {BigDecimal.valueOf(0.0009970069),BigDecimal.valueOf(0.000998004),BigDecimal.valueOf(0.998002992),BigDecimal.valueOf(0.000009981),BigDecimal.valueOf(0.000009981),
//                BigDecimal.valueOf(0.0000000998104799),BigDecimal.valueOf(0.0000000998104799),BigDecimal.valueOf(0.0000997007),BigDecimal.valueOf(0.0000997007),BigDecimal.valueOf(0.000098004),BigDecimal.valueOf(0.000098004),
//                BigDecimal.valueOf(0.0000000998104799),BigDecimal.valueOf(0.000098004),BigDecimal.valueOf(0.0009970069),BigDecimal.valueOf(0.0000997007),BigDecimal.valueOf(0.000000000998104799),BigDecimal.valueOf(0.000000997005885),
//                BigDecimal.valueOf(0.000000997005885),BigDecimal.valueOf(0.000000000000998104799),BigDecimal.valueOf(0.000000998094818),BigDecimal.valueOf(0.000009981),BigDecimal.valueOf(0.9980948176)};

        return probabilityarraynew;
    }




}

