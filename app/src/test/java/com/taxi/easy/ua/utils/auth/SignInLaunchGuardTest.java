package com.taxi.easy.ua.utils.auth;

import androidx.lifecycle.Lifecycle;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SignInLaunchGuardTest {

    @Test
    public void startedActivity_canLaunch() {
        assertTrue(SignInLaunchGuard.canLaunch(Lifecycle.State.STARTED, false, false));
        assertTrue(SignInLaunchGuard.canLaunch(Lifecycle.State.RESUMED, false, false));
    }

    @Test
    public void notStartedOrDead_cannotLaunch() {
        assertFalse(SignInLaunchGuard.canLaunch(Lifecycle.State.INITIALIZED, false, false));
        assertFalse(SignInLaunchGuard.canLaunch(Lifecycle.State.CREATED, false, false));
        assertFalse(SignInLaunchGuard.canLaunch(Lifecycle.State.DESTROYED, false, false));
        assertFalse(SignInLaunchGuard.canLaunch(Lifecycle.State.STARTED, true, false));
        assertFalse(SignInLaunchGuard.canLaunch(Lifecycle.State.STARTED, false, true));
        assertFalse(SignInLaunchGuard.canLaunch(null, false, false));
        assertFalse(SignInLaunchGuard.canLaunch(Lifecycle.State.RESUMED, false, false, false));
    }
}
