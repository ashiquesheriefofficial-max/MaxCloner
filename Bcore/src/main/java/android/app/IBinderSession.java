package android.app;

import android.os.IInterface;

/**
 * Signature stub for the hidden framework type used by IServiceConnection.
 * On session-aware platforms the boot class loader supplies the real interface.
 * The host only forwards this reference, including null, to the original connection.
 */
public interface IBinderSession extends IInterface {
}
