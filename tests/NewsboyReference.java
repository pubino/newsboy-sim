package newsboy;

import java.awt.Graphics;
import java.lang.reflect.Field;
import java.util.Random;
import java.util.Set;
import java.util.StringJoiner;

/** Captures the actual Java sampler and rolling histogram with seeded Math.random. */
public final class NewsboyReference extends NewsBoyCanvas {
    private static final Set<Integer> CHECKPOINTS = Set.of(1, 2, 50, 499, 500, 501, 2000, 100000);
    private int period;

    @Override public void paint(Graphics graphics) {
        period++;
        if (!CHECKPOINTS.contains(period)) return;
        StringJoiner row = new StringJoiner(",");
        row.add(Integer.toString(period)).add(Integer.toString(x))
            .add(Integer.toString(nless)).add(Integer.toString(nmore))
            .add(Integer.toString(history[(h + histSize - 1) % histSize]));
        for (int value : count) row.add(Integer.toString(value));
        System.out.println(row);
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        Field source = Class.forName("java.lang.Math$RandomNumberGeneratorHolder")
            .getDeclaredField("randomNumberGenerator");
        source.setAccessible(true);
        ((Random) source.get(null)).setSeed(Long.parseLong(args[3]));
        new NewsboyReference().simulate(Double.parseDouble(args[0]),
            Double.parseDouble(args[1]), Double.parseDouble(args[2]));
    }
}
