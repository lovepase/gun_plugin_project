package com.yonaka.gunplugin.utils;

import org.bukkit.util.Vector;

public class GunUtil {
    public static Vector getRandDir() {
        double ang = Math.random() * 2 * Math.PI;
        double x = Math.cos(ang);
        double y = Math.sin(ang);
        return new Vector(x,y,0);
    }

    public static Vector getRecoil(Vector dir, double speed, double amp) {
        double d = (Math.random() - 0.5d) * 2.0d * amp;
        Vector v = getRandDir().multiply(d);
        return getRecoil(dir, speed, v.getX(), v.getY());
    }

    public static Vector getRecoil(Vector dir, double speed, double amp_x, double amp_y) {
        Vector _dir = dir.normalize();
        Vector up;
        Vector right;
        if (_dir.equals(new Vector(0,1,0))) {
            up = _dir.getCrossProduct(new Vector(1,0,0)).normalize();
            right = _dir.getCrossProduct(up).normalize();
        } else {
            right = _dir.getCrossProduct(new Vector(0,1,0)).normalize();
            up = _dir.getCrossProduct(right).normalize();
        }
        return _dir.multiply(speed).add(right.multiply(amp_x)).add(up.multiply(amp_y));
    }

    public static double getDamagePer(double dis, double amp) {
        double d = dis/amp + 1;
        return d/(1+d*d)+0.5;
    }
}
