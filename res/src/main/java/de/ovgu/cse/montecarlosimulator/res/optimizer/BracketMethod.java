package de.ovgu.cse.montecarlosimulator.res.optimizer;

import de.ovgu.cse.montecarlosimulator.res.optimizer.goalfunc.Df1dim;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

public class BracketMethod {
    protected BigDecimal ax , bx , cx;
    private BigDecimal fa = new BigDecimal(0), fb = new BigDecimal(0), fc = new BigDecimal(0);

    private final BigDecimal GOLD = new BigDecimal(1.618034);
    private final BigDecimal GLIMIT = new BigDecimal(2);
    private final BigDecimal TINY = new BigDecimal("1e-12");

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
    void bracket(BigDecimal a, BigDecimal b, List<int[]> witnessPaths, Df1dim df1dim){
//        System.out.println("Call Bracket Method");
        this.ax = a;
        this.bx = b;
        this.fa = df1dim.funcd(a);
        this.fb = df1dim.funcd(b);
        BigDecimal fu;
        if(fb.compareTo(fa) > 0){
            swap(this.ax, this.bx);
            swap(this.fa, this.fb);
        }
//        System.out.println(ax.toString());
//        System.out.println(bx.toString());
        this.cx = bx.add(GOLD.multiply(bx.subtract(ax)));
        fc = df1dim.funcd(cx);

//        while(fb.compareTo(fc) > 0){
        while(fb.compareTo(fc) < 0 && (fc.subtract(fb).abs()).compareTo(TINY) >= 0){
//            System.out.println(bx.toString());
//            System.out.println(cx.toString());
//            System.out.println(fc.subtract(fb).abs().compareTo(TINY));
//            System.out.println(fc.subtract(fb).abs().setScale(25, RoundingMode.HALF_DOWN));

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
                    System.out.println("Return");
                    return;
                } else if (fu.compareTo(fb) > 0) {
                    cx=u;
                    fc=fu;
                    System.out.println("Return");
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


    private void swap(BigDecimal a, BigDecimal b){
        BigDecimal tmp = new BigDecimal(a.toString());
        a = new BigDecimal(b.toString());
        b = tmp;
    }

//
//    private void shft3(BigDecimal a, BigDecimal b, BigDecimal c, BigDecimal d){
//        a=new BigDecimal(b.toString());
//        b=new BigDecimal(c.toString());;
//        c=new BigDecimal(d.toString());;
//    }
//
//    protected void mov3(BigDecimal a, BigDecimal b, BigDecimal c, BigDecimal d, BigDecimal e, BigDecimal f){
//        a=new BigDecimal(d.toString());
//        b=new BigDecimal(e.toString());;
//        c=new BigDecimal(f.toString());;
//    }
}