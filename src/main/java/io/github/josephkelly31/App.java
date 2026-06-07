package io.github.josephkelly31;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.ConsoleHandler;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.io.BufferedReader;
import java.util.logging.Level;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import java.time.LocalDate;

public class App {

    private static final Logger logger = Logger.getLogger(App.class.getName());

    static {
        try {
            ConsoleHandler handler = new ConsoleHandler();
            handler.setFormatter(new Formatter() {
                private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                @Override
                public String format(LogRecord record) {
                    return dtf.format(LocalDateTime.now()) + " [" + record.getLevel() + "] " + record.getMessage()
                            + "\n";
                }
            });

            logger.setUseParentHandlers(false); // disables the default handler
            logger.addHandler(handler);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {

        App.greeting();

        Map<String, String> kwargs = new HashMap<>();
        String flagName;
        boolean debug = false;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].startsWith("--")) {
                flagName = args[i].substring(2);
                if (flagName.equals("debug")) {
                    debug = true;
                } else {
                    kwargs.put(flagName, args[i + 1]);
                }
            }
        }

        if (debug) {
            logger.setLevel(Level.FINE);
            logger.getHandlers()[0].setLevel(Level.FINE);
            logger.fine("Debug mode: ON");
        }

        if (!kwargs.containsKey("path")) {
            logger.severe("No `--path` argument given. One is required.");
            System.exit(1);
        }

        Path p = Path.of(kwargs.get("path"));
        App.processPath(p);

        App.printFarewell();
    }

    private static final void greeting() {
        logger.info("-----------------------------");
        logger.info("-£-£-£-£-£-BIG NET-£-£-£-£-£-");
        logger.info("-----------------------------");
    }

    private static void processPath(Path p) {
        if (Files.isDirectory(p)) {
            App.processDirectory(p);
        } else if (Files.isRegularFile(p)) {
            App.processFile(p);
        } else {
            logger.severe("File path provided corresponds to neither a directory or file.");
        }
    }

    private static final void processDirectory(Path p) {
        try (Stream<Path> entries = Files.list(p)) {
            entries.forEach(App::processPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static final void processFile(Path p) {
        logger.fine("Processing total of: " + p.toString());

        try {
            String dateRange = dateRange(p);
            float sum = calcSum(p);
            logger.info(String.format("%s £%.2f", dateRange, sum));
        } catch (BigNetException e) {
            logger.severe(e.getMessage());
            e.printStackTrace();
        } finally {
            logger.fine("Processed: " + p.toString());
        }
    }

    private static final String dateRange(Path p) throws BigNetException {
        try (BufferedReader file = Files.newBufferedReader(p)) {

            String header = file.readLine();
            String[] headers = header.split(",");
            int timeIndex = -1;
            for (int i = 0; i < headers.length; i++) {
                if (headers[i].equals("Time")) {
                    timeIndex = i;
                    break;
                }
            }

            if (timeIndex == -1) {
                throw new BigNetException("Unable to find 'Time' in provided csv file keys. Provided keys: "
                        + Arrays.toString(headers));
            }

            String line;
            LocalDate maxDate = null, minDate = null;
            while ((line = file.readLine()) != null) {
                LocalDate tsDate = LocalDate.parse(line.split(",")[timeIndex].substring(0, 10));
                if ((maxDate == null) || (minDate == null)) {
                    maxDate = minDate = tsDate;
                } else {
                    maxDate = (tsDate.isAfter(maxDate)) ? tsDate : maxDate;
                    minDate = (tsDate.isBefore(minDate)) ? tsDate : minDate;

                }
            }
            file.close();

            if ((minDate.getMonth() == maxDate.getMonth()) && (minDate.getYear() == maxDate.getYear())) {
                return String.format("[%s-%s]", minDate.getMonth().toString(), String.valueOf(minDate.getYear()));
            }
            return String.format("[%s]->[%s]", minDate.toString(), maxDate.toString());
        } catch (Exception e) {
            throw new BigNetException("Failed to find date range of CSV with path: " + p.toString(), e);

        }
    }

    private static final float calcSum(Path p) throws BigNetException {
        try (BufferedReader file = Files.newBufferedReader(p)) {

            String header = file.readLine();
            String[] headers = header.split(",");
            int totalIndex = -1;
            for (int i = 0; i < headers.length; i++) {
                if (headers[i].equals("Total")) {
                    totalIndex = i;
                    break;
                }
            }

            if (totalIndex == -1) {
                throw new BigNetException("Unable to find 'Total' in provided csv file keys. Provided keys: "
                        + Arrays.toString(headers));
            }

            String line;
            float sum = 0f;
            while ((line = file.readLine()) != null) {
                sum += Float.parseFloat(line.split(",")[totalIndex]);
            }
            file.close();
            return sum;
        } catch (Exception e) {
            throw new BigNetException("Failed to collect sum of CSV with path: " + p.toString(), e);

        }
    }

    public static void printFarewell() {
        // Print farewell message
        logger.info("-----------------------------");
        logger.info("-£-£-£-£-£-£-£-£-£-£-£-£-£-£-");
        logger.info("-----------------------------");
    }

}
