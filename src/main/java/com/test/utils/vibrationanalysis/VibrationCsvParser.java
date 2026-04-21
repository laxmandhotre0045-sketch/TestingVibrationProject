package com.test.utils.vibrationanalysis;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses vibration CSV: <b>first column is always timestamp</b>, then exactly {@code channelCount}
 * acceleration columns (g).
 */
public final class VibrationCsvParser {

    public record ParsedCsv(double[] timeSeconds, List<double[]> channels) {}

    private static final DateTimeFormatter[] DATE_TIME_FORMATTERS = {
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
    };

    private VibrationCsvParser() {}

    /**
     * @param channelCount number of acceleration columns after the timestamp column
     */
    public static ParsedCsv parse(InputStream in, int channelCount) throws IOException {
        if (channelCount < 1) {
            throw new IllegalArgumentException("channelCount must be >= 1");
        }
        final int expectedCols = channelCount + 1;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            List<Double> timeList = new ArrayList<>();
            List<double[]> channelRows = new ArrayList<>();

            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != expectedCols) {
                    // Skip likely header row (wrong column count or text in first cell)
                    if (timeList.isEmpty()) {
                        continue;
                    }
                    throw new IOException("Line " + lineNumber + ": expected " + expectedCols
                            + " columns (timestamp + " + channelCount + " channels), got " + parts.length);
                }

                double t;
                try {
                    t = parseTimestampToEpochSeconds(parts[0].trim());
                } catch (DateTimeParseException | NumberFormatException e) {
                    if (timeList.isEmpty()) {
                        continue;
                    }
                    throw new IOException("Line " + lineNumber + ": invalid timestamp in first column: " + parts[0], e);
                }

                double[] acc = new double[channelCount];
                for (int c = 0; c < channelCount; c++) {
                    try {
                        acc[c] = Double.parseDouble(parts[c + 1].trim());
                    } catch (NumberFormatException e) {
                        throw new IOException("Line " + lineNumber + ": non-numeric value in channel column " + (c + 1)
                                + ": " + parts[c + 1], e);
                    }
                }

                timeList.add(t);
                channelRows.add(acc);
            }

            if (timeList.isEmpty()) {
                throw new IOException("No data rows found. Expected format: timestamp,"
                        + " then " + channelCount + " numeric channel columns (g) per row.");
            }

            int n = timeList.size();
            double[] timeSeconds = new double[n];
            for (int i = 0; i < n; i++) {
                timeSeconds[i] = timeList.get(i);
            }

            List<double[]> channels = new ArrayList<>();
            for (int ch = 0; ch < channelCount; ch++) {
                double[] col = new double[n];
                for (int i = 0; i < n; i++) {
                    col[i] = channelRows.get(i)[ch];
                }
                channels.add(col);
            }

            return new ParsedCsv(timeSeconds, channels);
        }
    }

    /**
     * Returns time in seconds suitable for sample-rate estimation (monotonic or epoch).
     */
    static double parseTimestampToEpochSeconds(String s) {
        if (s.isEmpty()) {
            throw new NumberFormatException("empty timestamp");
        }
        // Plain number: relative seconds, epoch seconds, or epoch milliseconds
        try {
            double v = Double.parseDouble(s);
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                throw new NumberFormatException("invalid numeric timestamp");
            }
            if (v > 1e12) {
                return v / 1000.0;
            }
            if (v > 1e11 && v <= 1e12) {
                return v / 1000.0;
            }
            return v;
        } catch (NumberFormatException ignored) {
            // fall through to textual dates
        }

        try {
            Instant inst = Instant.parse(s);
            return inst.getEpochSecond() + inst.getNano() / 1_000_000_000.0;
        } catch (DateTimeParseException ignored) {
            // try next
        }

        try {
            OffsetDateTime odt = OffsetDateTime.parse(s);
            return odt.toInstant().getEpochSecond() + odt.getNano() / 1_000_000_000.0;
        } catch (DateTimeParseException ignored) {
            // try next
        }

        for (DateTimeFormatter fmt : DATE_TIME_FORMATTERS) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, fmt);
                Instant inst = ldt.atZone(ZoneId.systemDefault()).toInstant();
                return inst.getEpochSecond() + inst.getNano() / 1_000_000_000.0;
            } catch (DateTimeParseException ignored) {
                // next
            }
        }

        throw new DateTimeParseException("Unrecognized timestamp format", s, 0);
    }
}
