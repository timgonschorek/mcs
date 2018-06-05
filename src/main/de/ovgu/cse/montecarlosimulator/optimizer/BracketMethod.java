package de.ovgu.cse.montecarlosimulator.optimizer;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public class BracketMethod {
    protected BigDecimal ax , bx , cx;
    private BigDecimal fa = new BigDecimal(0), fb = new BigDecimal(0), fc = new BigDecimal(0);

    private final BigDecimal GOLD = new BigDecimal(1.618034);
    private final BigDecimal GLIMIT = new BigDecimal(100);
    private final BigDecimal TINY = new BigDecimal("1e-20");

    public BigDecimal getAx() { return ax;    }

    public BigDecimal getBx() { return bx;    }

    public BigDecimal getCx() { return cx;    }

    public BigDecimal getFa() { return fa;    }

    public BigDecimal getFb() { return fb;    }

    public BigDecimal getFc() { return fc;    }


    /**
     * This function calculates a new 3-tuple (ax, bx, cx) that brackets the minimum of our variance function
     * @param a the left initial guess of the bracket interval
     * @param b the right initial guess of the bracket interval
     */
    void bracket(BigDecimal a, BigDecimal b,BigDecimal[] p, List<int[]> witnessPaths, Df1dim df1dim){
        this.ax = a;
        this.bx = b;
        this.fa = df1dim.funcd(a);
        this.fb = df1dim.funcd(b);
        BigDecimal fu;
        if(fb.compareTo(fa) > 0){
            swap(this.ax, this.bx);
            swap(this.fa, this.fb);
        }

        this.cx = bx.add(GOLD.multiply(bx.subtract(ax)));
        fc = df1dim.funcd(cx);

        while(fb.compareTo(fc) > 0){
//        while(fc.subtract(fb).compareTo(TINY) > 0){
            BigDecimal r = bx.subtract(ax).multiply(fb.subtract(fc));
            BigDecimal q = bx.subtract(cx).multiply(fb.subtract(fa));
            BigDecimal u = bx.subtract(bx.subtract(cx).multiply(q).subtract(bx.subtract(ax).multiply(r))
                            .divide(new BigDecimal(2).multiply(
                                    MathHelper.sign(q.subtract(r).abs().max(TINY), q.subtract(r))
                            ),MathContext.DECIMAL128));
            BigDecimal ulim = bx.add(GLIMIT.multiply(cx.subtract(bx)));

            if(bx.subtract(u).multiply(u.subtract(bx)).compareTo(BigDecimal.ZERO) > 0) {
                fu = df1dim.funcd(u);
                if (fu.compareTo(fc) < 0) {
                    ax = bx;
                    bx = u;
                    fa = fb;
                    fb = fu;
                    return;
                } else if (fu.compareTo(fb) > 0) {
                    cx=u;
                    fc=fu;
                    return;
                }
                u = cx.add(GOLD.multiply(cx.subtract(bx)));
                fu = df1dim.funcd(u);
            }else if(cx.subtract(u).multiply(u.subtract(ulim)).compareTo(BigDecimal.ZERO) > 0){
                fu = df1dim.funcd(u);
                if(fu.compareTo(fc) < 0){
//                    shft3(bx, cx, u, u.add(GOLD.multiply(u.subtract(cx))));
                    bx = cx;
                    cx = u;
                    u = u.add(GOLD.multiply(u.subtract(cx)));
      //              shft3(fb, fc, fu, df1dim.funcd(u));
                    fb = fc;
                    fc = fu;
                    fu = df1dim.funcd(u);
                }
            }else if (u.subtract(ulim).multiply(ulim.subtract(cx)).compareTo(BigDecimal.ZERO) >= 0){
                u = ulim;
                fu = df1dim.funcd(u);
            }else{
                u = cx.add(GOLD.multiply(cx.subtract(bx)));
                fu = df1dim.funcd(u);
            }
            //shft3(ax,bx,cx,u);
            ax = bx;
            bx = cx;
            cx = u;
            //shft3(fa,fb,fc,fu);
            fa = fb;
            fb = fc;
            fc = fu;
        }
    }

//    private void swap(BigDecimal[] a, BigDecimal[] b){
//        BigDecimal[] tmp = a.clone();
//        a = b.clone();
//        b = tmp.clone();
//    }

    private void swap(BigDecimal a, BigDecimal b){
        BigDecimal tmp = new BigDecimal(a.toString());
        a = new BigDecimal(b.toString());
        b = tmp;
    }

//    private BigDecimal[] add(BigDecimal[] sum1, BigDecimal[] sum2){
//        BigDecimal [] ret = new BigDecimal[sum1.length];
//
//        for (int i=0; i < sum2.length; i++){
//            ret[i] = sum1[i].subtract(sum2[i]);
//        }
//        return ret;
//    }
//
//    private BigDecimal[] subtract(BigDecimal[] minuend, BigDecimal[] subtrahend){
//        BigDecimal [] ret = new BigDecimal[minuend.length];
//
//        for (int i=0; i < subtrahend.length; i++){
//            ret[i] = minuend[i].subtract(subtrahend[i]);
//        }
//        return ret;
//    }
//    private BigDecimal[] multiply(BigDecimal[] factor1, BigDecimal[] factor2){
//        BigDecimal [] ret = new BigDecimal[factor1.length];
//
//        for (int i=0; i < factor2.length; i++){
//            ret[i] = factor1[i].multiply(factor2[i]);
//        }
//        return ret;
//    }
//
//    private BigDecimal[] multiply(BigDecimal[] factor, BigDecimal scalar){
//        BigDecimal [] ret = new BigDecimal[factor.length];
//
//        for (int i=0; i < factor.length; i++){
//            ret[i] = factor[i].multiply(scalar);
//        }
//        return ret;
//    }
//
//    private void shft2(BigDecimal[] a, BigDecimal[] b, BigDecimal[] c){
//        a=b;
//        b=c;
//    }
//
//    private void shft2(BigDecimal a, BigDecimal b, BigDecimal c){
//        a=b;
//        b=c;
//    }

    private void shft3(BigDecimal a, BigDecimal b, BigDecimal c, BigDecimal d){
        a=new BigDecimal(b.toString());
        b=new BigDecimal(c.toString());;
        c=new BigDecimal(d.toString());;
    }

    protected void mov3(BigDecimal a, BigDecimal b, BigDecimal c, BigDecimal d, BigDecimal e, BigDecimal f){
        a=new BigDecimal(d.toString());
        b=new BigDecimal(e.toString());;
        c=new BigDecimal(f.toString());;
    }
}
