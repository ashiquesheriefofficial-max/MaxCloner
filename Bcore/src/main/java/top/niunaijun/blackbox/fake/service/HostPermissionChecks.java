package top.niunaijun.blackbox.fake.service;

import android.Manifest;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.app.BActivityThread;

/** Forward self-checks to Android with the process identity that actually holds the grant. */
final class HostPermissionChecks {
    private HostPermissionChecks() {}

    static boolean applies(Object permission) {
        return Manifest.permission.CAMERA.equals(permission)
                || Manifest.permission.INTERNET.equals(permission)
                || Manifest.permission.ACCESS_NETWORK_STATE.equals(permission)
                || Manifest.permission.ACCESS_WIFI_STATE.equals(permission);
    }

    static boolean isSelf(Object pkg) {
        return pkg instanceof String && pkg.equals(BActivityThread.getAppPackageName());
    }

    // IPackageManager and IPermissionManager use different argument orders.
    // In IPermissionManager the optional device ID precedes the user ID.
    static Object[] byPackage(Object[] args, int permission, int pkg) {
        if (args == null || args.length < 2 || !applies(args[permission])) {
            return args;
        }
        return mapPackage(args, pkg, BActivityThread.getAppPackageName(),
                BlackBoxCore.getHostPkg(), BlackBoxCore.getHostUserId());
    }

    static Object[] mapPackage(Object[] args, int pkg, String guest, String host, int userId) {
        if (guest == null || !guest.equals(args[pkg]) || host == null) {
            return args;
        }
        Object[] forwarded = args.clone();
        forwarded[pkg] = host;
        int last = forwarded.length - 1;
        if (last > 1 && forwarded[last] instanceof Integer) {
            forwarded[last] = userId;
        }
        return forwarded;
    }

    static Object[] byUid(Object[] args, int permission, int uid) {
        if (args == null || args.length <= Math.max(permission, uid)
                || !applies(args[permission]) || BActivityThread.getAppConfig() == null) {
            return args;
        }
        return mapUid(args, uid, BActivityThread.getBUid(), BlackBoxCore.getHostUid());
    }

    static Object[] mapUid(Object[] args, int uid, int guestUid, int hostUid) {
        if (!(args[uid] instanceof Integer) || (int) args[uid] != guestUid) {
            return args;
        }
        Object[] forwarded = args.clone();
        forwarded[uid] = hostUid;
        return forwarded;
    }
}
