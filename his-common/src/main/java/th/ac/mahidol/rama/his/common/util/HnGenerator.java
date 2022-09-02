package th.ac.mahidol.rama.his.common.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Generates unique Hospital Numbers (HN) for Ramathibodi Hospital.
 * Format: YYSSSSSS  (2-digit year + 6-digit sequential number)
 * Example: 2200012345  (padded to 10 chars)
 *
 * <p>In production, this is replaced by a distributed sequence from the
 * Patient Service database (PostgreSQL sequence) to ensure uniqueness
 * across clustered instances.
 */
public final class HnGenerator {

    private static final DateTimeFormatter YEAR_FMT = DateTimeFormatter.ofPattern("yy");
    private static final AtomicLong SEQUENCE = new AtomicLong(1L);

    private HnGenerator() {}

    /**
     * Generates a new HN based on current year and atomic sequence.
     * Thread-safe for local use; cluster deployments must use DB sequence.
     */
    public static String generate() {
        String year = LocalDate.now().format(YEAR_FMT);
        long seq = SEQUENCE.getAndIncrement();
        return year + String.format("%08d", seq);
    }

    /**
     * Validates HN format.
     */
    public static boolean isValidFormat(String hn) {
        return hn != null && hn.matches("\\d{10}");
    }
}
