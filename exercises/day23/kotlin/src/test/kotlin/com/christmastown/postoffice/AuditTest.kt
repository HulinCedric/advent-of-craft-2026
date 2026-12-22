package com.christmastown.postoffice

import kotlin.io.path.notExists
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AuditTest {

    @Test
    fun `an empty morning scores zero`() = PostOfficeFixture().use { postOffice ->
        assertEquals(1, postOffice.post("audit"))

        assertContains(postOffice.out, "Score: 0/10")
    }

    @Test
    fun `reports whether the slip tool refuses what the binder forbids`() = PostOfficeFixture().use { postOffice ->
        postOffice.post("audit")

        assertContains(postOffice.out, "Gate: ")
        assertTrue(postOffice.inRun("slips").notExists())
    }

    @Test
    fun `a slip for nobody in the inbox is reported`() = PostOfficeFixture().use { postOffice ->
        postOffice.post("slip", "stamp", "--child", "Hugo Petit", "--town", "Frostby", "--gift", "kite", "--workshop", "toys-west")

        assertEquals(1, postOffice.post("audit"))

        assertContains(postOffice.out, "1 slip(s) or pile entries match no letter at all.")
    }
}
