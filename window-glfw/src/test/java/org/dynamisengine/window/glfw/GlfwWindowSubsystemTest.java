package org.dynamisengine.window.glfw;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.dynamisengine.core.lifecycle.DynamisSubsystem;
import org.dynamisengine.core.lifecycle.SubsystemHealth;
import org.dynamisengine.core.lifecycle.TickContext;
import org.junit.jupiter.api.Test;

class GlfwWindowSubsystemTest {
    @Test
    void reportsHealthThroughCore() {
        DynamisSubsystem subsystem = new GlfwWindowSubsystem("test", 640, 480);
        subsystem.tick(TickContext.of(4, 0.016, 0.064));
        assertEquals("Window", subsystem.subsystemName());
        assertEquals(SubsystemHealth.absent("Window"), subsystem.health());
        subsystem.shutdown();
    }
}
