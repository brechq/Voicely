package com.brechq.voicely.ime

import android.text.InputType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitiveFieldDetectorTest {

    @Test
    fun detectsAllPasswordAndPinInputTypes() {
        assertTrue(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD))
        assertTrue(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
        assertTrue(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
        assertTrue(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD))
    }

    @Test
    fun allowsNormalTextEmailAndNumericFields() {
        assertFalse(SensitiveFieldDetector.isSensitiveInputType(0))
        assertFalse(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_TEXT))
        assertFalse(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS))
        assertFalse(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE))
        assertFalse(SensitiveFieldDetector.isSensitiveInputType(InputType.TYPE_CLASS_NUMBER))
    }
}
