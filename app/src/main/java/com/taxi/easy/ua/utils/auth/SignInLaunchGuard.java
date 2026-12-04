package com.taxi.easy.ua.utils.auth;

import androidx.lifecycle.Lifecycle;

/**
 * Google Sign-In можно открывать только у живого экрана.
 * Иначе Activity Result кидает IllegalStateException:
 * launcher ещё не зарегистрирован или активность уже уничтожена.
 */
public final class SignInLaunchGuard {

    private SignInLaunchGuard() {
    }

    public static boolean canLaunch(Lifecycle.State state, boolean finishing, boolean destroyed) {
        return canLaunch(state, finishing, destroyed, true);
    }

    public static boolean canLaunch(Lifecycle.State state,
                                    boolean finishing,
                                    boolean destroyed,
                                    boolean attached) {
        return attached
                && !finishing
                && !destroyed
                && state != null
                && state.isAtLeast(Lifecycle.State.STARTED);
    }
}
