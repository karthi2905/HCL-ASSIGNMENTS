package com.hcl.assignment5;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Assignment 5 SQL Runner: executes sql/assignment5_sql_database.sql in a test H2 database
 * and prints formatted query outputs, aggregations, and COMMIT / ROLLBACK transaction results.
 */
public class SqlLabRunner {

    private static final List<String> QUERY_HEADERS = List.of(
            "3a. SELECT with WHERE + IN ('CSE', 'IT')",
            "3b. SELECT with WHERE + BETWEEN (gpa 8.00 AND 9.20)",
            "3c. SELECT with WHERE + LIKE (full_name LIKE 'A%' OR '%an%')",
            "4a. INNER JOIN (Student + Enrollment + Course)",
            "4b. LEFT JOIN (All Students including Unenrolled)",
            "5.  Course-wise Report (GROUP BY, HAVING, COUNT, AVG)",
            "6a. After COMMIT (Student 111 enrolled in CS410 & GPA updated to 7.35)",
            "6b. After ROLLBACK (Student 101 GPA=9.15 & Enrollment 1 intact)"
    );

    public static void main(String[] args) throws Exception {
        String script = Files.readString(Path.of("sql", "assignment5_sql_database.sql"), StandardCharsets.UTF_8);
        String[] rawStatements = script.split(";");

        String jdbcUrl = "jdbc:h2:mem:assignment5_test_db;DB_CLOSE_DELAY=-1";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement()) {

            System.out.println("====================================================================================");
            System.out.println("  ASSIGNMENT 5: SQL AND DATABASE (H2 Test Database Execution)");
            System.out.println("====================================================================================");

            int selectIndex = 0;
            for (String raw : rawStatements) {
                String sql = stripLineComments(raw).trim();
                if (sql.isEmpty()) {
                    continue;
                }

                String upper = sql.toUpperCase();
                if (upper.startsWith("START TRANSACTION")) {
                    conn.setAutoCommit(false);
                    continue;
                }
                if (upper.equals("COMMIT")) {
                    conn.commit();
                    conn.setAutoCommit(true);
                    continue;
                }
                if (upper.equals("ROLLBACK")) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                    continue;
                }

                boolean hasResultSet = stmt.execute(sql);
                if (hasResultSet) {
                    String header = selectIndex < QUERY_HEADERS.size()
                            ? QUERY_HEADERS.get(selectIndex)
                            : "Query #" + (selectIndex + 1);
                    selectIndex++;
                    System.out.println("\n--- " + header + " ---");
                    try (ResultSet rs = stmt.getResultSet()) {
                        printResultSet(rs);
                    }
                }
            }
        }
    }

    private static String stripLineComments(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String line : raw.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static void printResultSet(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colCount = meta.getColumnCount();
        int[] widths = new int[colCount];
        String[] headers = new String[colCount];

        for (int c = 0; c < colCount; c++) {
            headers[c] = meta.getColumnLabel(c + 1);
            widths[c] = headers[c].length();
        }

        List<String[]> rows = new ArrayList<>();
        while (rs.next()) {
            String[] row = new String[colCount];
            for (int c = 0; c < colCount; c++) {
                String val = rs.getString(c + 1);
                row[c] = val == null ? "NULL" : val;
                widths[c] = Math.max(widths[c], row[c].length());
            }
            rows.add(row);
        }

        printRow(headers, widths);
        printSeparator(widths);
        for (String[] row : rows) {
            printRow(row, widths);
        }
        System.out.println("(" + rows.size() + " row(s))");
    }

    private static void printRow(String[] cols, int[] widths) {
        StringBuilder sb = new StringBuilder("  ");
        for (int c = 0; c < cols.length; c++) {
            sb.append(String.format("%-" + widths[c] + "s", cols[c]));
            if (c < cols.length - 1) {
                sb.append(" | ");
            }
        }
        System.out.println(sb);
    }

    private static void printSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("  ");
        for (int c = 0; c < widths.length; c++) {
            sb.append("-".repeat(widths[c]));
            if (c < widths.length - 1) {
                sb.append("-+-");
            }
        }
        System.out.println(sb);
    }
}
