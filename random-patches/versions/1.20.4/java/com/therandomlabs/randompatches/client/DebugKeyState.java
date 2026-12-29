package com.therandomlabs.randompatches.client;


/** Implemented by the keyboard handler. */
public interface DebugKeyState {
	/** Returns whether F3 was used together with another key, and forgets it. */
	boolean randompatches$resetHandledDebugKey();
}
