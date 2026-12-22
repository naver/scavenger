package com.navercorp.scavenger.javaagent.scheduling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ShutdownHook class")
class ShutdownHookTest {
    private static final String NOTICE = "[scavenger] shutting down...";

    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    private ByteArrayOutputStream out;
    private ByteArrayOutputStream err;
    private Scheduler scheduler;

    @BeforeEach
    void setUp() {
        out = new ByteArrayOutputStream();
        err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
        scheduler = mock(Scheduler.class);
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    @DisplayName("writes the normal shutdown notice to stdout, not stderr")
    void shutdownNoticeGoesToStdout() {
        new ShutdownHook(scheduler).run();

        assertThat(out.toString(StandardCharsets.UTF_8)).contains(NOTICE);
        assertThat(err.toString(StandardCharsets.UTF_8)).doesNotContain(NOTICE);
        verify(scheduler).shutdown();
    }

    @Test
    @DisplayName("keeps uncaught exception details on stderr")
    void uncaughtExceptionStaysOnStderr() {
        Thread hook = new ShutdownHook(scheduler);

        hook.getUncaughtExceptionHandler().uncaughtException(hook, new IllegalStateException("boom"));

        assertThat(err.toString(StandardCharsets.UTF_8))
            .contains("[scavenger] uncaught exception in " + hook.getName())
            .contains("IllegalStateException: boom");
        assertThat(out.toString(StandardCharsets.UTF_8)).isEmpty();
    }
}
