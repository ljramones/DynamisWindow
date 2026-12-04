package org.dynamisengine.window.glfw;

import java.util.Optional;
import java.util.Set;
import org.dynamisengine.core.lifecycle.DynamisInitException;
import org.dynamisengine.core.lifecycle.DynamisShutdownException;
import org.dynamisengine.core.lifecycle.DynamisSubsystem;
import org.dynamisengine.core.lifecycle.DynamisTickException;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.core.lifecycle.SubsystemHealth;
import org.dynamisengine.core.lifecycle.TickContext;
import org.dynamisengine.window.api.*;

/**
 * DynamisSubsystem adapter for GLFW window lifecycle.
 *
 * <p>Bridges the DynamisWindow GLFW backend into the WorldEngine
 * subsystem lifecycle: creates the window on init, polls events each
 * tick, and shuts down on engine stop.
 */
public final class GlfwWindowSubsystem implements DynamisSubsystem {

    private GlfwWindowSystem windowSystem;
    private Window window;
    private volatile WindowEvents lastEvents = WindowEvents.empty();
    private volatile boolean closeRequested = false;
    private volatile boolean initialized = false;

    private final String title;
    private final int width;
    private final int height;
    private final BackendHint backendHint;

    public GlfwWindowSubsystem(String title, int width, int height) {
        this(title, width, height, BackendHint.OPENGL);
    }

    public GlfwWindowSubsystem(String title, int width, int height, BackendHint backendHint) {
        this.title = title;
        this.width = width;
        this.height = height;
        this.backendHint = backendHint;
    }

    @Override public String subsystemName() { return "Window"; }
    @Override public Set<String> dependencies() { return Set.of(); }

    @Override
    public void initialize(InitContext context) throws DynamisInitException {
        windowSystem = new GlfwWindowSystem();
        window = windowSystem.create(new WindowConfig(title, width, height, false, true, backendHint));
        initialized = true;
    }

    @Override public void start() {}

    @Override
    public void tick(TickContext context) throws DynamisTickException {
        if (window != null) {
            lastEvents = window.pollEvents();
            if (window.shouldClose()) closeRequested = true;
        }
    }

    @Override public void stop() {}

    @Override
    public void shutdown() throws DynamisShutdownException {
        if (window != null) { window.close(); window = null; }
        if (windowSystem != null) { windowSystem.shutdown(); windowSystem = null; }
        initialized = false;
    }

    @Override
    public SubsystemHealth health() {
        if (!initialized) return SubsystemHealth.absent(subsystemName());
        return SubsystemHealth.healthy(subsystemName(), 0);
    }

    @Override
    public Optional<Object> captureTelemetry() { return Optional.empty(); }

    public WindowEvents lastEvents() { return lastEvents; }
    public boolean isCloseRequested() { return closeRequested; }
    public Window window() { return window; }
}
