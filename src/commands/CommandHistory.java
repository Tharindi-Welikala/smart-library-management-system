package commands;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandHistory {
    private final Deque<Command> stack = new ArrayDeque<>();

    public void push(Command c) { stack.push(c); }
    public Command pop() { return stack.isEmpty() ? null : stack.pop(); }
}
