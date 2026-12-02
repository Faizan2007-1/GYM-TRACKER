package com.gymtracker.app

import com.gymtracker.app.utils.WeightValidator
import com.gymtracker.app.utils.WeightValidator.Error
import com.gymtracker.app.utils.WeightValidator.Result
import org.junit.Assert.assertEquals
import org.junit.Test

class WeightValidatorTest {

    @Test
    fun bodyWeight_validValue_isAccepted() {
        assertEquals(Result.Valid(72.5), WeightValidator.validateBodyWeight("72.5"))
    }

    @Test
    fun bodyWeight_commaDecimal_isAccepted() {
        assertEquals(Result.Valid(72.5), WeightValidator.validateBodyWeight("72,5"))
    }

    @Test
    fun bodyWeight_empty_isRejected() {
        assertEquals(Result.Invalid(Error.EMPTY), WeightValidator.validateBodyWeight("  "))
    }

    @Test
    fun bodyWeight_text_isRejected() {
        assertEquals(Result.Invalid(Error.NOT_A_NUMBER), WeightValidator.validateBodyWeight("abc"))
        assertEquals(Result.Invalid(Error.NOT_A_NUMBER), WeightValidator.validateBodyWeight("."))
    }

    @Test
    fun bodyWeight_outOfRange_isRejected() {
        assertEquals(Result.Invalid(Error.OUT_OF_RANGE), WeightValidator.validateBodyWeight("5"))
        assertEquals(Result.Invalid(Error.OUT_OF_RANGE), WeightValidator.validateBodyWeight("900"))
        assertEquals(Result.Invalid(Error.OUT_OF_RANGE), WeightValidator.validateBodyWeight("-70"))
    }

    @Test
    fun liftWeight_empty_isValidAndNull() {
        assertEquals(Result.Valid(null), WeightValidator.validateLiftWeight(""))
    }

    @Test
    fun liftWeight_negative_isRejected() {
        assertEquals(Result.Invalid(Error.OUT_OF_RANGE), WeightValidator.validateLiftWeight("-5"))
    }
}
