package de.ovgu.cse.montecarlosimulator.res.optimizer;

import de.ovgu.cse.montecarlosimulator.res.optimizer.goalfunc.Df1dim;

import java.math.BigDecimal;
import java.math.MathContext;

public class DBrent extends BracketMethod {

    BigDecimal xmin, fmin;
    final BigDecimal tol = new BigDecimal(1e-9);

    public BigDecimal minimize(Df1dim df1dim){
        final int ITMAX = 100;
        BigDecimal ZEPS = new BigDecimal(1e-14); //MathContext.DECIMAL128.getPrecision() == 34
        boolean ok1, ok2;
        BigDecimal a,b, d = BigDecimal.ZERO, d1, d2, du, dv, dw, dx, e = BigDecimal.ZERO;
        BigDecimal fu, fv, fw, fx, olde, tol1 = BigDecimal.ZERO, tol2 = BigDecimal.ZERO, u, u1, u2, v, w, x, xm = BigDecimal.ZERO;

        // a gets smaller and b larger value of ax and cx
        a = ax.min(cx);
        b = ax.max(cx);

        x = w = v = bx;

        fw = fv = fx = df1dim.funcd(x);
        dw = dv = dx = df1dim.dfuncd(x);

        for(int iter=0; iter < ITMAX; iter++){
            xm = new BigDecimal(0.5).multiply(b.add(a));
            tol1 = tol.multiply(x.abs()).add(ZEPS);
            tol2 = new BigDecimal(2).multiply(tol1);

            BigDecimal t1 = x.subtract(xm).abs();
            BigDecimal t2 = tol2.subtract(new BigDecimal(0.5).multiply(b.subtract(a)));
            if(t1.compareTo(t2) < 1){
                fmin = fx;
                return xmin=x;
            }

            if(e.abs().compareTo(tol1) > 0){
                d1 = new BigDecimal(2.0).multiply(b.subtract(a));
                d2 = d1;
                if(dw.compareTo(dx) != 0){
                    d1 = w.subtract(x).multiply(dx).divide(dx.subtract(dw),MathContext.DECIMAL128);
                }
                if(dv.compareTo(dx) != 0){
                    d2 = v.subtract(x).multiply(dx).divide(dx.subtract(dv),MathContext.DECIMAL128);
                }

                u1 = x.add(d1);
                u2 = x.add(d2);
                ok1 = ((a.subtract(u1).multiply(u1.subtract(b)).compareTo(BigDecimal.ZERO) == 1) && (dx.multiply(d1).compareTo(BigDecimal.ZERO) < 0));
                ok2 = ((a.subtract(u2).multiply(u1.subtract(b)).compareTo(BigDecimal.ZERO) == 1) && (dx.multiply(d2).compareTo(BigDecimal.ZERO) < 0));

                olde = e;
                e=d;

                if(ok1 || ok2){
                    if(ok1 && ok2){
                        d = d1.abs().compareTo(d2.abs()) < 0 ? d1 : d2;
                    }else if (ok1){
                        d = d1;
                    }else{
                        d=d2;
                    }
                    if(d.abs().compareTo(new BigDecimal(0.5).multiply(olde).abs()) < 1){
                        u = x.add(d);
                        if(u.subtract(a).compareTo(tol2) < 0 || b.subtract(u).compareTo(tol2) < 0){
                            d=MathHelper.sign(tol1, xm.subtract(x));
                        }
                    }else{
                        e = dx.compareTo(BigDecimal.ZERO) > -1 ? a.subtract(x) : b.subtract(x);
                        d = new BigDecimal(0.5).multiply(e);
                    }
                }else{
                    e = dx.compareTo(BigDecimal.ZERO) > -1 ? a.subtract(x) : b.subtract(x);
                    d = new BigDecimal(0.5).multiply(e);
                }
            }else{
                e = dx.compareTo(BigDecimal.ZERO) > -1 ? a.subtract(x) : b.subtract(x);
                d = new BigDecimal(0.5).multiply(e);
            }
            if(d.abs().compareTo(tol1) > -1){
                u = x.add(d);
                fu = df1dim.funcd(u);
            }else{
                u=x.add(MathHelper.sign(tol1, d));
                fu = df1dim.funcd(u);
                if(fu.compareTo(fx) >0){
                    fmin = fx;
                    xmin = x;
                    return xmin;
                }
            }

            du = df1dim.dfuncd(u);
            if(fu.compareTo(fx) < 1){
                if (u.compareTo(x) > -1){
                    a = x;
                }else{
                    b = x;
                }
                //mov3(v, fv, dv, w, fw, dw);
                v = w;
                fv = fw;
                dv = dw;
                //mov3(w, fw, dw, x, fx, dx);
                w = x;
                fw = fx;
                dw = dx;
                //mov3(x,fx,dx,u,fu,du);
                x = u;
                fx = fu;
                dx = du;
            }else{
                if (u.compareTo(x) < 0) {
                    a = u;
                }else{
                    b = u;
                }
                if(fu.compareTo(fw) < 1 || w.compareTo(x) == 0){
                    //mov3(v, fv, dv, w, fw, dw);
                    v = w;
                    fv = fw;
                    dv = dw;
                    //mov3(w,fw,dw,u,fu,du);
                    w = u;
                    fw = fu;
                    dw = du;
                }else if (fu.compareTo(fv) < 0  || v.compareTo(w) == 0 || v.compareTo(x) == 0){
                    //mov3(v, fv, dv, u, fu, du);
                    v = u;
                    fv = fu;
                    dv = du;
                }
            }
        }
        System.out.println("Too many iterations! DBrent");
        fmin = fx;
        xmin = x;
        return xmin;
    }
}
