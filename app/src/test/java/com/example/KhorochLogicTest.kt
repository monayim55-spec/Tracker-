package com.example

import com.example.data.AppSettings
import com.example.data.BuiltInData
import com.example.data.KhorochDao
import com.example.data.KhorochRepository
import com.example.data.TransactionItem
import com.example.data.TxType
import com.example.data.todayIso
import com.example.data.walletBalance
import com.example.ui.i18n.amountInWords
import com.example.ui.i18n.computeFinancialScore
import com.example.ui.i18n.computeStreak
import com.example.ui.i18n.fmtMoney
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KhorochLogicTest {

    @Test
    fun smartPaymentDetection_detectsAllMethods() {
        val accounts = BuiltInData.ACCOUNTS
        assertEquals("bkash", BuiltInData.detectAccountId("বাজার bkash দিয়ে", accounts))
        assertEquals("bkash", BuiltInData.detectAccountId("Paid with বিকাশ", accounts))
        assertEquals("nagad", BuiltInData.detectAccountId("electricity bill nagad", accounts))
        assertEquals("rocket", BuiltInData.detectAccountId("tuition fee via rocket", accounts))
        assertEquals("upay", BuiltInData.detectAccountId("recharge upay", accounts))
        assertEquals("bank", BuiltInData.detectAccountId("Salary received in bank", accounts))
        assertEquals("cash", BuiltInData.detectAccountId("tea cash", accounts))
    }

    @Test
    fun walletBalance_handlesIncomeExpenseAndTransfer() {
        val txs = listOf(
            TransactionItem(id = "1", type = TxType.INCOME, amount = 1000.0, account = "bank"),
            TransactionItem(id = "2", type = TxType.TRANSFER, amount = 400.0, account = "bank", toAccount = "bkash"),
            TransactionItem(id = "3", type = TxType.EXPENSE, amount = 150.0, account = "bkash")
        )
        val opening = mapOf("bank" to 500.0)
        assertEquals(1100.0, walletBalance("bank", txs, opening), 0.001)
        assertEquals(250.0, walletBalance("bkash", txs, opening), 0.001)
    }

    @Test
    fun formatting_supportsBengaliDigitsAndHideBalance() {
        val bn = AppSettings(lang = "bn", bnDigits = true, currency = "৳")
        assertTrue(fmtMoney(1250.0, bn).contains("১,২৫০"))
        val hidden = bn.copy(hideBalance = true)
        assertEquals("৳••••", fmtMoney(1250.0, hidden))
        assertTrue(amountInWords(1500, "en").contains("One Thousand Five Hundred"))
        assertTrue(amountInWords(1500, "bn").contains("এক হাজার পাঁচ শ"))
    }

    @Test
    fun scoreAndStreak_computeCorrectly() {
        val today = todayIso()
        val txs = listOf(
            TransactionItem(id = "1", type = TxType.INCOME, amount = 10000.0, date = today),
            TransactionItem(id = "2", type = TxType.EXPENSE, amount = 3000.0, date = today)
        )
        val (score, _) = computeFinancialScore(txs, AppSettings(budget = 5000.0))
        assertTrue(score >= 70)
        assertEquals(1, computeStreak(txs))
    }
}
