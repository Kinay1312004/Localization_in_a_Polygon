import java.util.Scanner;

public class Localizare {
    private Punct[] a;
    private Punct M;
    private int numarPuncte;
    private double[][] m;

    public Localizare(Punct[] a, Punct M) {
        this.a = a;
        this.M = M;
        this.numarPuncte = a.length;
    }

    public void setPuncte(Punct[] a) {
        this.a = a;
    }

    public void setM(Punct M) {
        this.M = M;
    }

    public static double det3x3(double[][] m) {
        double a = m[0][0], b = m[0][1], c = m[0][2];
        double d = m[1][0], e = m[1][1], f = m[1][2];
        double g = m[2][0], h = m[2][1], i = m[2][2];

        return a*(e*i - f*h) - b*(d*i - f*g) + c*(d*h - e*g);
    }

    public void formDet(Punct A, Punct B, Punct M) {
        m = new double[3][3];
        m[0][0] = M.getX(); m[0][1] = M.getY(); m[0][2] = 1;
        m[1][0] = A.getX(); m[1][1] = A.getY(); m[1][2] = 1;
        m[2][0] = B.getX(); m[2][1] = B.getY(); m[2][2] = 1;
    }

    public String localizare() {
        double y = M.getY();
        double x = M.getX();
        int c = 0;

        for(int i = 0; i < numarPuncte; i++) {
            int next = (i + 1) % numarPuncte;
            double ya = a[i].getY(), y1 = a[next].getY();
            double xa = a[i].getX(), x1 = a[next].getX();

            if(ya == y1 && y1 == y && ((x - xa) * (x - x1) <= 0)) {
                return "Punctul M se afla pe frontiera";
            }

            Punct A, B;
            if(ya > y1) {
                A = a[i];
                B = a[next];
            } else {
                A = a[next];
                B = a[i];
            }

            if(ya != y1 && y >= B.getY() && y < A.getY()) {
                formDet(A, B, M);
                double det = det3x3(m);
                if(det > 0) {
                    c++;
                } else if(det == 0) {
                    return "Punctul M se afla pe frontiera";
                }
            } else if(ya != y1 && y == A.getY()) {
                if(x < A.getX()) {
                    c++;
                } else if(x == A.getX()) {
                    return "Punctul M se afla pe frontiera";
                }
            }
        }

        if(c % 2 == 0) {
            return "Punctul M se afla in exteriorul poligonului";
        } else {
            return "Punctul M se afla in interiorul poligonului";
        }
    }
}