package com.christmastown.postoffice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AuditTest {

    @TempDir
    Path run;

    @Test
    void an_empty_morning_scores_zero() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        assertEquals(1, postOffice.post("audit"));

        assertTrue(postOffice.out().contains("Score: 0/10"));
    }

    @Test
    void reports_whether_the_slip_tool_refuses_what_the_binder_forbids() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);

        postOffice.post("audit");

        assertTrue(postOffice.out().contains("Gate: "));
        assertTrue(Files.notExists(run.resolve("slips")));
    }

    @Test
    void a_slip_for_nobody_in_the_inbox_is_reported() {
        PostOfficeFixture postOffice = new PostOfficeFixture(run);
        postOffice.post("slip", "stamp", "--child", "Hugo Petit", "--town", "Frostby", "--gift", "kite", "--workshop", "toys-west");

        assertEquals(1, postOffice.post("audit"));

        assertTrue(postOffice.out().contains("1 slip(s) or pile entries match no letter at all."));
    }
}
