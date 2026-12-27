import com.github.guillesup.fnacsp.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Stream;

/** args: seq|par positions. Prints: firstRunMs warmedMedianMs */
public class Bench {
    static double sink;

    public static void main(String[] args) {
        boolean parallel = args[0].equals("par");
        int n = Integer.parseInt(args[1]);
        Site site = new Site(0.21787, 0.73117, 1.0, 20.0);
        ChronoUnit step = n == 24 ? ChronoUnit.HOURS : ChronoUnit.MINUTES;
        ZonedDateTime start = ZonedDateTime.of(2027, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        ZonedDateTime end = start.plus(n, step);
        int passes = Math.max(300, 3_000_000 / n);
        double[] ms = new double[passes];
        for (int i = 0; i < passes; i++) {
            long t0 = System.nanoTime();
            List<SunPosition> positions = parallel
                    ? SunEphemeris.compute(Algorithm.FIVE, step, start, end, site).positions()
                    : sequential(step, start, end, site);
            ms[i] = (System.nanoTime() - t0) / 1e6;
            if (positions.size() != n) throw new AssertionError(positions.size());
            sink += positions.get(n - 1).zenith();
        }
        double[] second = Arrays.copyOfRange(ms, passes / 2, passes);
        Arrays.sort(second);
        System.out.println(ms[0] + " " + median(second));
        if (sink == 0) System.out.println();
    }

    static double median(double[] a) {
        return (a[(a.length - 1) / 2] + a[a.length / 2]) / 2;
    }

    // SunEphemeris.compute with stream() in place of parallelStream()
    static List<SunPosition> sequential(ChronoUnit step, ZonedDateTime start, ZonedDateTime end, Site site) {
        SunPosition first = Algorithm.FIVE.compute(start, site);
        List<ZonedDateTime> remaining = Stream.iterate(start.plus(1, step), i -> i.isBefore(end),
                i -> i.plus(1, step)).toList();
        return Stream.concat(Stream.of(first),
                remaining.stream().map(i -> Algorithm.FIVE.compute(i, site))).toList();
    }
}
