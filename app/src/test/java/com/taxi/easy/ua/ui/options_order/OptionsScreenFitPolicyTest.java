package com.taxi.easy.ua.ui.options_order;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** На маленьком смартфоне время и дата подачи должны оставаться на экране. */
public class OptionsScreenFitPolicyTest {

    @Test
    public void oldWideFieldsOverflowSmallPhone() {
        assertFalse(OptionsScreenFitPolicy.oldFixedFieldsFit(OptionsScreenFitPolicy.SMALL_PHONE_WIDTH_DP));
        assertFalse(OptionsScreenFitPolicy.oldFixedFieldsFit(360));
    }

    @Test
    public void flexibleFieldsFitSmallPhone() {
        assertTrue(OptionsScreenFitPolicy.flexibleFieldsFit(OptionsScreenFitPolicy.SMALL_PHONE_WIDTH_DP));
        assertTrue(OptionsScreenFitPolicy.flexibleFieldsFit(360));
    }
}
