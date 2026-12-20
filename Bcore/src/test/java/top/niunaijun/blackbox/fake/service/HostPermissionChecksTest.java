package top.niunaijun.blackbox.fake.service;

import org.junit.Test;

import static org.junit.Assert.*;

public class HostPermissionChecksTest {
    @Test public void packageManagerUsesPermissionFirst() {
        Object[] original = {"android.permission.CAMERA", "guest", 10};
        Object[] result = HostPermissionChecks.mapPackage(original, 1, "guest", "host", 0);
        assertArrayEquals(new Object[]{"android.permission.CAMERA", "host", 0}, result);
        assertArrayEquals(new Object[]{"android.permission.CAMERA", "guest", 10}, original);
    }

    @Test public void permissionManagerPreservesDeviceId() {
        Object[] original = {"guest", "android.permission.INTERNET", "display:2", 10};
        Object[] result = HostPermissionChecks.mapPackage(original, 0, "guest", "host", 0);
        assertArrayEquals(new Object[]{"host", "android.permission.INTERNET", "display:2", 0}, result);
    }

    @Test public void ignoreOtherPackagesAndMissingIdentity() {
        Object[] args = {"other", "android.permission.CAMERA", 10};
        assertSame(args, HostPermissionChecks.mapPackage(args, 0, "guest", "host", 0));
        assertSame(args, HostPermissionChecks.mapPackage(args, 0, null, "host", 0));
    }

    @Test public void checkForDevicePreservesPidAndDevice() {
        Object[] args = {"android.permission.INTERNET", 23, 10001, 7};
        assertArrayEquals(new Object[]{"android.permission.INTERNET", 23, 10002, 7},
                HostPermissionChecks.mapUid(args, 2, 10001, 10002));
        assertEquals(10001, args[2]);
        assertSame(args, HostPermissionChecks.mapUid(args, 2, 10003, 10002));
    }

    @Test public void uidFirstAndUnexpectedTypes() {
        Object[] args = {10001, "android.permission.CAMERA", "device"};
        assertArrayEquals(new Object[]{10002, "android.permission.CAMERA", "device"},
                HostPermissionChecks.mapUid(args, 0, 10001, 10002));
        assertSame(args, HostPermissionChecks.mapUid(args, 1, 10001, 10002));
    }

    @Test public void unrelatedPermissionsAndShortCallsAreUntouched() {
        Object[] unrelated = {"android.permission.RECORD_AUDIO", "guest", 10};
        assertSame(unrelated, HostPermissionChecks.byPackage(unrelated, 0, 1));
        Object[] incomplete = {"android.permission.CAMERA"};
        assertSame(incomplete, HostPermissionChecks.byUid(incomplete, 0, 2));
        assertTrue(HostPermissionChecks.applies("android.permission.ACCESS_NETWORK_STATE"));
        assertTrue(HostPermissionChecks.applies("android.permission.ACCESS_WIFI_STATE"));
        assertFalse(HostPermissionChecks.applies(null));
    }
}
